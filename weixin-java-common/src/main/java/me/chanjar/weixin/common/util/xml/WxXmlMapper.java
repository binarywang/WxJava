package me.chanjar.weixin.common.util.xml;

import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.InputStream;
import java.io.StringWriter;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

import static me.chanjar.weixin.common.util.xml.WxXmlReader.check;

/** 微信报文映射。类型仅来自调用方和字段声明，不解析对象引用。 */
public final class WxXmlMapper {
  private static final ClassValue<Mapping> MAPPINGS = new ClassValue<Mapping>() {
    @Override
    protected Mapping computeValue(Class<?> type) {
      return new Mapping(type);
    }
  };

  private WxXmlMapper() {
  }

  /** @param type 需要预加载字段映射的消息类型 */
  public static void prepare(Class<?> type) {
    MAPPINGS.get(type);
  }

  /**
   * @param type 目标消息类
   * @param xml XML 字符串
   * @return 解析后的消息
   * @throws IllegalArgumentException 超出限制、格式错误或类型不匹配
   */
  public static <T> T fromXml(Class<T> type, String xml) {
    return bind(type, WxXmlReader.read(xml).getDocumentElement());
  }

  /**
   * @param type 目标消息类
   * @param input 由调用方关闭的 XML 输入流，最多 4 MiB
   * @return 解析后的消息
   * @throws IllegalArgumentException 超出限制、格式错误或类型不匹配
   */
  public static <T> T fromXml(Class<T> type, InputStream input) {
    return bind(type, WxXmlReader.read(input).getDocumentElement());
  }

  private static <T> T bind(Class<T> type, Element root) {
    check(rootName(type).equals(root.getTagName()));
    try {
      return type.cast(readBean(type, root));
    } catch (ReflectiveOperationException e) {
      throw new IllegalArgumentException("Cannot map " + type.getName(), e);
    }
  }

  private static String rootName(Class<?> type) {
    WxXmlAlias alias = type.getAnnotation(WxXmlAlias.class);
    return alias == null ? "xml" : alias.value();
  }

  private static final class Mapping {
    final List<Field> fields = new ArrayList<>();
    final Map<String, Field> byName = new HashMap<>();

    Mapping(Class<?> type) {
      collect(type);
      for (Field field : fields) {
        WxXmlAlias alias = field.getAnnotation(WxXmlAlias.class);
        if (alias != null && !alias.alternate().isEmpty()) {
          byName.put(alias.alternate(), field);
        }
      }
    }

    void collect(Class<?> type) {
      if (type == null || type == Object.class) {
        return;
      }
      collect(type.getSuperclass());
      for (Field field : type.getDeclaredFields()) {
        int flags = field.getModifiers();
        if (Modifier.isStatic(flags) || Modifier.isTransient(flags) || field.isSynthetic()
            || field.isAnnotationPresent(WxXmlOmitField.class)) {
          continue;
        }
        if (!field.isAnnotationPresent(WxXmlAlias.class) && !field.isAnnotationPresent(WxXmlImplicit.class)
            && !scalar(field.getType())) {
          continue;
        }
        field.setAccessible(true);
        fields.add(field);
        byName.put(name(field), field);
      }
    }
  }

  private static String name(Field field) {
    WxXmlImplicit implicit = field.getAnnotation(WxXmlImplicit.class);
    if (implicit != null && !implicit.itemFieldName().isEmpty()) {
      return implicit.itemFieldName();
    }
    WxXmlAlias alias = field.getAnnotation(WxXmlAlias.class);
    return alias == null ? field.getName() : alias.value();
  }

  private static boolean scalar(Class<?> type) {
    return type == String.class || type.isPrimitive() || type == Boolean.class || Number.class.isAssignableFrom(type);
  }

  private static Object readBean(Class<?> type, Element node) throws ReflectiveOperationException {
    Mapping mapping = MAPPINGS.get(type);
    Constructor<?> constructor = type.getDeclaredConstructor();
    constructor.setAccessible(true);
    Object bean = constructor.newInstance();
    Set<Field> seen = new HashSet<>();
    for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
      if (!(child instanceof Element)) {
        continue;
      }
      Field field = mapping.byName.get(child.getNodeName());
      if (field == null) {
        continue;
      }
      boolean implicit = field.isAnnotationPresent(WxXmlImplicit.class);
      check(implicit || seen.add(field));
      Element element = (Element) child;
      if (field.getType() == List.class) {
        readList(bean, field, element, implicit);
      } else {
        WxXmlCData data = field.getAnnotation(WxXmlCData.class);
        Object value = data != null && data.joinItems() ? joined(element) : readValue(field.getType(), element);
        if (value != null || !field.getType().isPrimitive()) {
          field.set(bean, value);
        }
      }
    }
    return bean;
  }

  private static String joined(Element element) {
    StringJoiner result = new StringJoiner(",");
    int count = 0;
    for (Node n = element.getFirstChild(); n != null; n = n.getNextSibling()) {
      if (n instanceof Element) {
        check(++count <= WxXmlReader.MAX_ITEMS);
        String value = n.getTextContent();
        if (!value.isEmpty()) {
          result.add(value);
        }
      }
    }
    String text = count == 0 ? element.getTextContent() : result.toString();
    return text.isEmpty() ? null : text;
  }

  @SuppressWarnings("unchecked")
  private static void readList(Object bean, Field field, Element element, boolean implicit)
      throws ReflectiveOperationException {
    Class<?> item = (Class<?>) ((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0];
    List<Object> values = (List<Object>) field.get(bean);
    if (values == null) {
      values = new ArrayList<>();
      field.set(bean, values);
    }
    if (implicit) {
      check(values.size() < WxXmlReader.MAX_ITEMS);
      values.add(readValue(item, element));
      return;
    }
    for (Node n = element.getFirstChild(); n != null; n = n.getNextSibling()) {
      if (n instanceof Element && itemName(field, item).equals(n.getNodeName())) {
        check(values.size() < WxXmlReader.MAX_ITEMS);
        values.add(readValue(item, (Element) n));
      }
    }
  }

  private static String itemName(Field field, Class<?> item) {
    WxXmlAlias wrapper = field.getAnnotation(WxXmlAlias.class);
    if (wrapper != null && !wrapper.item().isEmpty()) {
      return wrapper.item();
    }
    WxXmlAlias alias = item.getAnnotation(WxXmlAlias.class);
    return alias == null ? "item" : alias.value();
  }

  private static Object readValue(Class<?> type, Element element) throws ReflectiveOperationException {
    if (type.isArray()) {
      String text = element.getTextContent();
      if (text.isEmpty()) {
        return null;
      }
      String[] parts = text.split(",", WxXmlReader.MAX_ITEMS + 1);
      check(parts.length <= WxXmlReader.MAX_ITEMS);
      Object values = Array.newInstance(type.getComponentType(), parts.length);
      for (int i = 0; i < parts.length; i++) {
        Array.set(values, i, convert(type.getComponentType(), parts[i]));
      }
      return values;
    }
    return scalar(type) ? convert(type, element.getTextContent()) : readBean(type, element);
  }

  private static Object convert(Class<?> type, String text) {
    if (type == String.class) {
      return text;
    }
    String value = text.trim();
    if (value.isEmpty()) {
      return null;
    }
    check(value.length() <= 64);
    try {
      if (type == Integer.class || type == int.class) {
        return Integer.valueOf(value);
      }
      if (type == Long.class || type == long.class) {
        return Long.valueOf(value);
      }
      if (type == Double.class || type == double.class) {
        return Double.valueOf(value);
      }
      if (type == Float.class || type == float.class) {
        return Float.valueOf(value);
      }
      if (type == Boolean.class || type == boolean.class) {
        return Boolean.valueOf(value);
      }
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Invalid XML number");
    }
    throw new IllegalArgumentException("Unsupported XML type " + type.getName());
  }

  /**
   * @param bean 微信消息对象
   * @return 无 XML 声明的报文
   * @throws IllegalArgumentException 映射失败或嵌套过深
   */
  public static String toXml(Object bean) {
    StringWriter buffer = new StringWriter();
    try {
      XMLStreamWriter writer = XMLOutputFactory.newFactory().createXMLStreamWriter(buffer);
      try {
        new Output(writer).write(rootName(bean.getClass()), bean, null, 1);
      } finally {
        writer.close();
      }
      return buffer.toString();
    } catch (IllegalAccessException | XMLStreamException e) {
      throw new IllegalArgumentException("Cannot write WeChat XML", e);
    }
  }

  private static final class Output {
    private final XMLStreamWriter out;
    private int elements;

    Output(XMLStreamWriter out) {
      this.out = out;
    }

    private void write(String tag, Object value, WxXmlCData data, int depth)
        throws XMLStreamException, IllegalAccessException {
      check(depth <= WxXmlReader.MAX_DEPTH && ++elements <= WxXmlReader.MAX_ELEMENTS);
      out.writeStartElement(tag);
      if (data != null) {
        if (!data.child().isEmpty()) {
          out.writeStartElement(data.child());
        }
        String text = value.getClass().isArray() ? String.join(",", Arrays.stream((Object[]) value)
          .map(String::valueOf).toArray(String[]::new)) : value.toString();
        int start = 0;
        int end;
        while ((end = text.indexOf("]]>", start)) >= 0) {
          out.writeCData(text.substring(start, end + 2));
          start = end + 2;
        }
        out.writeCData(text.substring(start));
        if (!data.child().isEmpty()) {
          out.writeEndElement();
        }
      } else if (scalar(value.getClass())) {
        out.writeCharacters(value.toString());
      } else {
        for (Field field : MAPPINGS.get(value.getClass()).fields) {
          Object child = field.get(value);
          if (child instanceof List) {
            check(((List<?>) child).size() <= WxXmlReader.MAX_ITEMS);
            boolean implicit = field.isAnnotationPresent(WxXmlImplicit.class);
            if (!implicit) {
              out.writeStartElement(name(field));
            }
            for (Object item : (List<?>) child) {
              write(implicit ? name(field) : itemName(field, item.getClass()), item, null, depth + 1);
            }
            if (!implicit) {
              out.writeEndElement();
            }
          } else if (child != null) {
            write(name(field), child, field.getAnnotation(WxXmlCData.class), depth + 1);
          }
        }
      }
      out.writeEndElement();
    }
  }
}
