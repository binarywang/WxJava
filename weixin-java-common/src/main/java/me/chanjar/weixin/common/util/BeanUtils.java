package me.chanjar.weixin.common.util;

import me.chanjar.weixin.common.annotation.Required;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 * bean操作的一些工具类
 * Created by Binary Wang on 2016-10-21.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">binarywang(Binary Wang)</a>
 */
public class BeanUtils {
  private static Logger log = LoggerFactory.getLogger(BeanUtils.class);

  // 仅缓存字段元数据，随业务类卸载释放。保持当前类在前、直接父类在后的校验顺序。
  private static final ClassValue<List<Field>> REQUIRED_FIELDS = new ClassValue<List<Field>>() {
    @Override
    protected List<Field> computeValue(Class<?> type) {
      List<Field> fields = new ArrayList<>();
      collectRequiredFields(type, fields);
      if (type.getSuperclass() != null) {
        collectRequiredFields(type.getSuperclass(), fields);
      }
      return fields;
    }
  };

  private static void collectRequiredFields(Class<?> type, List<Field> fields) {
    for (Field field : type.getDeclaredFields()) {
      if (field.isAnnotationPresent(Required.class)) {
        fields.add(field);
      }
    }
  }

  /**
   * 检查bean里标记为@Required的field是否为空，为空则抛异常
   *
   * @param bean 要检查的bean对象
   */
  public static void checkRequiredFields(Object bean) throws WxErrorException {
    List<String> requiredFields = new ArrayList<>();
    for (Field field : REQUIRED_FIELDS.get(bean.getClass())) {
      try {
        if (!field.isAccessible() || System.getSecurityManager() != null) {
          field.setAccessible(true);
        }
        Object value = field.get(bean);
        if (value == null || (value instanceof String && StringUtils.isBlank((String) value))) {
          requiredFields.add(field.getName());
        }
      } catch (SecurityException | IllegalArgumentException | IllegalAccessException e) {
        log.error(e.getMessage(), e);
      }
    }

    if (!requiredFields.isEmpty()) {
      String msg = String.format("必填字段【%s】必须提供值！", requiredFields);
      log.debug(msg);
      throw new WxErrorException(msg);
    }
  }

}
