package cn.binarywang.wx.miniapp.util.xml;

import java.io.InputStream;
import me.chanjar.weixin.common.util.xml.WxXmlMapper;

/** 微信消息 XML 转换入口，保留原类名以兼容业务调用。 */
public class XStreamTransformer {

  /** 按 clazz 声明的字段解析 xml，格式或资源限制不符合要求时抛出 IllegalArgumentException。 */
  public static <T> T fromXml(Class<T> clazz, String xml) {
    return WxXmlMapper.fromXml(clazz, xml);
  }

  /** 按 clazz 解析输入流 is，流由调用方关闭，非法输入抛出 IllegalArgumentException。 */
  public static <T> T fromXml(Class<T> clazz, InputStream is) {
    return WxXmlMapper.fromXml(clazz, is);
  }

  /** 按 clazz 检查 object 类型并返回微信 XML，映射失败抛出 IllegalArgumentException。 */
  public static <T> String toXml(Class<T> clazz, T object) {
    return WxXmlMapper.toXml(clazz.cast(object));
  }

  /** 预加载扩展消息 clz 的映射。内部类型在读取时按字段声明解析。 */
  public static void registerExtendClass(Class<?> clz) {
    WxXmlMapper.prepare(clz);
  }
}
