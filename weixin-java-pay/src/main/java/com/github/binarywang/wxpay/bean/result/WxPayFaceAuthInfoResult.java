package com.github.binarywang.wxpay.bean.result;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.w3c.dom.Document;

import java.io.Serializable;

/**
 * <pre>
 * 获取微信刷脸调用凭证返回结果.
 * 详见文档：https://pay.weixin.qq.com/wiki/doc/wxfacepay/develop/sdk-android.html#获取数据-getwxpayfacerawdata
 * </pre>
 *
 * @author Jmdhappy
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@WxXmlAlias("xml")
public class WxPayFaceAuthInfoResult extends BaseWxPayResult implements Serializable {
  private static final long serialVersionUID = -65138145275211272L;

  /**
   * SDK调用凭证.
   */
  @WxXmlAlias("authinfo")
  private String authinfo;

  /**
   * authinfo的有效时间, 单位秒.
   */
  @WxXmlAlias("expires_in")
  private String expiresIn;

  /**
   * 从XML结构中加载额外的熟悉
   *
   * @param d Document
   */
  @Override
  protected void loadXml(Document d) {
    authinfo = readXmlString(d, "authinfo");
    expiresIn = readXmlString(d, "expires_in");
  }

}
