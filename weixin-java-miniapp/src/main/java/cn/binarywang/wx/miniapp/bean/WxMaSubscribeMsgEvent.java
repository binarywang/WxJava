package cn.binarywang.wx.miniapp.bean;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import me.chanjar.weixin.common.util.xml.WxXmlImplicit;
import lombok.Data;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

/**
 * WxMaSubscribeMsgEvent class
 *  客户端订阅，服务端收到的通知
 * @author dany
 * created on  2021/12/31
 */
public class WxMaSubscribeMsgEvent {
  /**
   * https://developers.weixin.qq.com/miniprogram/dev/framework/open-ability/subscribe-message.html
   */
  @Data
  @WxXmlAlias("SubscribeMsgPopupEvent")
  public static class SubscribeMsgPopupEvent implements Serializable {
    private static final long serialVersionUID = 6319723189257161326L;
    @WxXmlImplicit(itemFieldName = "List")
    private List<PopupEvent> list = new LinkedList<>();
  }

  @Data
  @WxXmlAlias("SubscribeMsgChangeEvent")
  public static class SubscribeMsgChangeEvent implements Serializable {
    private static final long serialVersionUID = 7705686111539437751L;
    @WxXmlImplicit(itemFieldName = "List")
    private List<ChangeEvent> list = new LinkedList<>();
  }

  @Data
  @WxXmlAlias("SubscribeMsgSentEvent")
  public static class SubscribeMsgSentEvent implements Serializable {
    private static final long serialVersionUID = 7705686111539437751L;
    @WxXmlAlias("List")
    private SentEvent list;
  }


  @Data
  public static class PopupEvent implements Serializable {
    private static final long serialVersionUID = 4934029303241387226L;
    /**
     * 模板id
     */
    @WxXmlAlias("TemplateId")
    @WxXmlCData
    private String templateId;
    /**
     * 订阅结果（accept接收；reject拒收）
     */
    @WxXmlAlias("SubscribeStatusString")
    @WxXmlCData
    private String subscribeStatusString;
    /**
     * 弹框场景，0代表在小程序页面内
     */
    @WxXmlAlias("PopupScene")
    private String popupScene;
  }

  @Data
  public static class ChangeEvent implements Serializable {
    private static final long serialVersionUID = 1523634146232757624L;
    /**
     * 模板id
     */
    @WxXmlAlias("TemplateId")
    @WxXmlCData
    private String templateId;
    /**
     * 订阅结果（accept接收；reject拒收）
     */
    @WxXmlAlias("SubscribeStatusString")
    @WxXmlCData
    private String subscribeStatusString;
  }

  @Data
  public static class SentEvent implements Serializable {
    private static final long serialVersionUID = -8734478345463177940L;
    /**
     * 模板id
     */
    @WxXmlAlias("TemplateId")
    @WxXmlCData
    private String templateId;

    @WxXmlAlias("MsgID")
    private String msgId;

    @WxXmlAlias("ErrorCode")
    private String errorCode;

    @WxXmlAlias("ErrorStatus")
    @WxXmlCData
    private String errorStatus;
  }

  @Data
  public static class WxMaSubscribeMsgEventJson implements Serializable {
    private static final long serialVersionUID = -4820758280837190275L;

    private SubscribeMsgPopupEvent popupEvents;

    private SubscribeMsgChangeEvent changeEvents;

    private SubscribeMsgSentEvent sentEvent;
  }
}
