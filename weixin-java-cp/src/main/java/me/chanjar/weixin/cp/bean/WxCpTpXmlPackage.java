package me.chanjar.weixin.cp.bean;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import lombok.Data;
import me.chanjar.weixin.common.util.XmlUtils;
import me.chanjar.weixin.cp.util.xml.XStreamTransformer;

import java.io.Serializable;
import java.util.Map;

/**
 * 回调消息包.
 * https://work.weixin.qq.com/api/doc#90001/90143/91116
 *
 * @author zhenjun cai
 */
@WxXmlAlias("xml")
@Data
public class WxCpTpXmlPackage implements Serializable {
  private static final long serialVersionUID = 6031833682211475786L;

  /**
   * 使用dom4j解析的存放所有xml属性和值的map.
   */
  private Map<String, Object> allFieldsMap;

  /**
   * The To user name.
   */
  @WxXmlAlias("ToUserName")
  @WxXmlCData
  protected String toUserName;

  /**
   * The Agent id.
   */
  @WxXmlAlias("AgentID")
  @WxXmlCData
  protected String agentId;

  /**
   * The Msg encrypt.
   */
  @WxXmlAlias("Encrypt")
  @WxXmlCData
  protected String msgEncrypt;

  /**
   * From xml wx cp tp xml package.
   *
   * @param xml the xml
   * @return the wx cp tp xml package
   */
  public static WxCpTpXmlPackage fromXml(String xml) {
    //修改微信变态的消息内容格式，方便解析
    //xml = xml.replace("</PicList><PicList>", "");
    final WxCpTpXmlPackage xmlPackage = XStreamTransformer.fromXml(WxCpTpXmlPackage.class, xml);
    xmlPackage.setAllFieldsMap(XmlUtils.xml2Map(xml));
    return xmlPackage;
  }
}
