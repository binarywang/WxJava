package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.common.api.WxConsts;

/**
 * The type Wx cp xml out event message.
 *
 * @author eYoung
 * created at 2021/12/3 16:36
 */
@WxXmlAlias("xml")
@Data
@EqualsAndHashCode(callSuper = false)
public class WxCpXmlOutEventMessage extends WxCpXmlOutMessage {
  private static final long serialVersionUID = -692538307520295832L;

  @WxXmlAlias("Event")
  @WxXmlCData
  private String event;

  @WxXmlAlias("ChatId")
  @WxXmlCData
  private String chatId;

  @WxXmlAlias("ChangeType")
  @WxXmlCData
  private String changeType;

  @WxXmlAlias("UpdateDetail")
  @WxXmlCData
  private String updateDetail;

  @WxXmlAlias("JoinScene")
  private String joinScene;

  @WxXmlAlias("QuitScene")
  private String quitScene;

  @WxXmlAlias("MemChangeCnt")
  private String memChangeCnt;

  @WxXmlAlias("TagType")
  @WxXmlCData
  private String tagType;

  @WxXmlAlias("StrategyId")
  private String strategyId;

  @WxXmlAlias("UserID")
  @WxXmlCData
  private String userID;

  @WxXmlAlias("ExternalUserID")
  @WxXmlCData
  private String externalUserID;

  @WxXmlAlias("State")
  @WxXmlCData
  private String state;

  @WxXmlAlias("WelcomeCode")
  @WxXmlCData
  private String welcomeCode;

  @WxXmlAlias("Source")
  @WxXmlCData
  private String source;

  @WxXmlAlias("FailReason")
  @WxXmlCData
  private String failReason;

  @WxXmlAlias("Id")
  @WxXmlCData
  private String id;

  /**
   * Instantiates a new Wx cp xml out event message.
   */
  public WxCpXmlOutEventMessage() {
    this.msgType = WxConsts.XmlMsgType.EVENT;
  }
}
