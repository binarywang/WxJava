package me.chanjar.weixin.common.util.xml;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 将集合项直接映射到父节点下。 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface WxXmlImplicit {
  /** @return 直接重复的子元素名，缺省使用字段别名 */
  String itemFieldName() default "";
}
