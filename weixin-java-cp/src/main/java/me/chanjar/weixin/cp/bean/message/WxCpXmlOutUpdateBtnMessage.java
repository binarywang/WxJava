package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.common.api.WxConsts;

/**
 * The type Wx cp xml out update btn message.
 *
 * @author nickname263  created on  2021-09-23
 */
@WxXmlAlias("xml")
@Data
@EqualsAndHashCode(callSuper = false)
public class WxCpXmlOutUpdateBtnMessage extends WxCpXmlOutMessage {
  private static final long serialVersionUID = 976182367423048138L;
  @WxXmlAlias("Button")
  @WxXmlCData(child = "ReplaceName")
  private String replaceName;

  /**
   * Instantiates a new Wx cp xml out update btn message.
   */
  public WxCpXmlOutUpdateBtnMessage() {
    this.msgType = WxConsts.XmlMsgType.UPDATE_BUTTON;
  }


}
