package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.common.api.WxConsts;

/**
 * The type Wx cp xml out task card message.
 */
@WxXmlAlias("xml")
@Data
@EqualsAndHashCode(callSuper = false)
public class WxCpXmlOutTaskCardMessage extends WxCpXmlOutMessage {
  private static final long serialVersionUID = 7028014900972827324L;

  @WxXmlAlias("TaskCard")
  @WxXmlCData(child = "ReplaceName")
  private String replaceName;

  /**
   * Instantiates a new Wx cp xml out task card message.
   */
  public WxCpXmlOutTaskCardMessage() {
    this.msgType = WxConsts.XmlMsgType.UPDATE_TASKCARD;
  }

}
