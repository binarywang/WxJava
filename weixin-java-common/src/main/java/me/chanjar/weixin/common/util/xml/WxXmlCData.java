package me.chanjar.weixin.common.util.xml;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 输出 CDATA，可指定子节点或读取多项文本。 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface WxXmlCData {
  /** @return 包裹文本的子元素名，默认无包装 */
  String child() default "";

  /** @return 是否将重复子元素的内容按逗号连接 */
  boolean joinItems() default false;
}
