package cn.binarywang.wx.miniapp.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.util.crypt.WxMaCryptUtils;
import cn.binarywang.wx.miniapp.util.xml.XStreamTransformer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信小程序输出给微信服务器的消息.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on  2019-06-22
 */
@Data
@WxXmlAlias("xml")
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WxMaXmlOutMessage implements WxMaOutMessage {
  private static final long serialVersionUID = 4241135225946919153L;

  @WxXmlAlias("ToUserName")
  @WxXmlCData
  protected String toUserName;

  @WxXmlAlias("FromUserName")
  @WxXmlCData
  protected String fromUserName;

  @WxXmlAlias("CreateTime")
  protected Long createTime;

  @WxXmlAlias("MsgType")
  @WxXmlCData
  protected String msgType;

  @SuppressWarnings("unchecked")
  @Override
  public String toXml() {
    return XStreamTransformer.toXml((Class<WxMaXmlOutMessage>) this.getClass(), this);
  }

  /**
   * 转换成JSON格式（对于XML消息类型，返回XML格式）.
   */
  @Override
  public String toJson() {
    // XML消息类型默认返回XML格式
    return toXml();
  }

  /**
   * 转换成加密的xml格式.
   */
  @Override
  public String toEncryptedXml(WxMaConfig config) {
    String plainXml = toXml();
    WxMaCryptUtils pc = new WxMaCryptUtils(config);
    return pc.encrypt(plainXml);
  }

  /**
   * 转换成加密的JSON格式（对于XML消息类型，返回加密的XML格式）.
   */
  @Override
  public String toEncryptedJson(WxMaConfig config) {
    // XML消息类型默认返回加密的XML格式
    return toEncryptedXml(config);
  }
}
