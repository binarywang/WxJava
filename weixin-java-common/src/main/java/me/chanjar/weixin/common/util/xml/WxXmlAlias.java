package me.chanjar.weixin.common.util.xml;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 映射根元素或字段名，alternate 仅用于读取。 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE})
public @interface WxXmlAlias {
  /** @return 报文中的元素名 */
  String value();

  /** @return 读取时同时接受的名称 */
  String alternate() default "";

  /** @return 包装列表中的元素名，默认从元素类型推断 */
  String item() default "";
}
