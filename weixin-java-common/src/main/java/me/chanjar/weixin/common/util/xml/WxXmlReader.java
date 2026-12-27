package me.chanjar.weixin.common.util.xml;

import com.google.common.io.ByteStreams;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;

/** 微信元素型 XML。StAX 逐事件校验后构建有界 DOM，供消息映射与支付 XPath 共用。 */
public final class WxXmlReader {
  static final int MAX_INPUT = 4 * 1024 * 1024;
  static final int MAX_DEPTH = 48;
  static final int MAX_ELEMENTS = 20000;
  static final int MAX_TEXT = 1024 * 1024;
  static final int MAX_ITEMS = 4096;

  private WxXmlReader() {
  }

  /**
   * @param xml 微信 XML 字符串，最多 4M 个 UTF-16 代码单元
   * @return 只含元素和文本的文档
   * @throws IllegalArgumentException 输入非法或超出限制
   */
  public static Document read(String xml) {
    check(xml != null && xml.length() <= MAX_INPUT);
    try {
      return parse(factory().createXMLStreamReader(new StringReader(xml)));
    } catch (XMLStreamException | ParserConfigurationException e) {
      throw new IllegalArgumentException("Invalid WeChat XML", e);
    }
  }

  static Document read(InputStream input) {
    try {
      byte[] bytes = ByteStreams.toByteArray(ByteStreams.limit(input, MAX_INPUT + 1L));
      check(bytes.length <= MAX_INPUT);
      return parse(factory().createXMLStreamReader(new ByteArrayInputStream(bytes)));
    } catch (IOException | XMLStreamException | ParserConfigurationException e) {
      throw new IllegalArgumentException("Invalid WeChat XML stream", e);
    }
  }

  private static XMLInputFactory factory() {
    XMLInputFactory factory = XMLInputFactory.newFactory();
    factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
    factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
    factory.setXMLResolver((publicId, systemId, base, namespace) -> {
      throw new XMLStreamException("External resources disabled");
    });
    return factory;
  }

  private static Document parse(XMLStreamReader reader) throws XMLStreamException, ParserConfigurationException {
    try {
      Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
      Element current = null;
      StringBuilder text = new StringBuilder();
      int depth = 0;
      int elements = 0;
      int events = 0;
      int[] lengths = new int[MAX_DEPTH + 1];
      while (reader.hasNext()) {
        check(++events <= 100000);
        switch (reader.next()) {
          case XMLStreamConstants.START_ELEMENT:
            check(++depth <= MAX_DEPTH && ++elements <= MAX_ELEMENTS);
            check(reader.getLocalName().length() <= 128 && reader.getAttributeCount() == 0
              && (reader.getNamespaceURI() == null || reader.getNamespaceURI().isEmpty()));
            lengths[depth] = 0;
            flush(document, current, text);
            Element next = document.createElement(reader.getLocalName());
            (current == null ? document : current).appendChild(next);
            current = next;
            break;
          case XMLStreamConstants.END_ELEMENT:
            flush(document, current, text);
            current = --depth == 0 ? null : (Element) current.getParentNode();
            break;
          case XMLStreamConstants.CHARACTERS:
          case XMLStreamConstants.CDATA:
          case XMLStreamConstants.SPACE:
            if (current != null) {
              lengths[depth] += reader.getTextLength();
              check(lengths[depth] <= MAX_TEXT);
              text.append(reader.getText());
            }
            break;
          case XMLStreamConstants.DTD:
          case XMLStreamConstants.ENTITY_REFERENCE:
            throw new IllegalArgumentException("Unsupported XML declaration");
          default:
            break;
        }
      }
      check(depth == 0 && document.getDocumentElement() != null);
      return document;
    } finally {
      reader.close();
    }
  }

  // StAX 可将同一字段拆成多次文本事件。合并后再交给读取首个文本节点的支付代码。
  private static void flush(Document document, Element current, StringBuilder text) {
    if (text.length() > 0) {
      current.appendChild(document.createTextNode(text.toString()));
      text.setLength(0);
    }
  }

  static void check(boolean valid) {
    if (!valid) {
      throw new IllegalArgumentException("Unsupported WeChat XML or XML limit exceeded");
    }
  }
}
