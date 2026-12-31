package me.chanjar.weixin.aispeech.bean.kefu;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import me.chanjar.weixin.common.util.xml.WxXmlReader;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * 微信智能对话接收客服消息回调实体（解密后报文）.
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/thirdkefu/recivemsg.html">接收客服消息</a></p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(onlyExplicitlyIncluded = true)
public class KefuReceiveMessage implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 用户的唯一 ID（通常为微信 OpenID，toString 脱敏排除）. */
  @SerializedName("userid")
  private String userId;

  /** 应用的 AppID. */
  @SerializedName("appid")
  private String appId;

  /** 对话内容原始结构或字符串（toString 脱敏排除）. */
  private transient JsonElement content;

  /** 对话文本/富文本消息体（content.msg，toString 脱敏排除）. */
  private String contentMsg;

  /** 用户触发事件：userEnter / userQuit / customerStuffEnter / customerStuffQuit. */
  @ToString.Include
  private String event;

  /** 对话来源：0-用户发出，1-机器人回复，2-人工客服回复. */
  @ToString.Include
  private Integer from;

  /** 客服接入状态：0-待接入，1-人工已接入，2-对话关闭，3-待转人工. */
  @ToString.Include
  @SerializedName("kfstate")
  private Integer kfState;

  /** 渠道 ID：0-扫码绑定公众号/小程序，2-开放接口，6-小程序插件，7-网页 H5. */
  @ToString.Include
  private Integer channel;

  /** 客户评价：0-非评价，1-很满意，2-满意，3-一般，4-不满，5-很不满. */
  @ToString.Include
  private Integer assessment;

  /** Unix 时间戳. */
  @ToString.Include
  @SerializedName("createtime")
  private Long createTime;

  /** 客服人员信息（仅 customerStuffEnter / customerStuffQuit 时返回，toString 脱敏排除）. */
  private CustomerInfo customerInfo;

  /**
   * 从解密后的 XML 文本解析回调消息.
   *
   * @param xml 解密后的 XML 字符串
   * @return 客服消息对象
   * @throws WxErrorException XML 格式非法
   */
  public static KefuReceiveMessage fromXml(String xml) throws WxErrorException {
    if (StringUtils.isBlank(xml)) {
      throw new WxErrorException("接收客服消息 XML 内容为空");
    }
    try {
      Document doc = WxXmlReader.read(xml);
      Element root = doc.getDocumentElement();
      if (root == null) {
        throw new WxErrorException("接收客服消息 XML 根节点缺失");
      }
      KefuReceiveMessage message = new KefuReceiveMessage();
      message.setUserId(childText(root, "userid"));
      message.setAppId(childText(root, "appid"));
      message.setEvent(childText(root, "event"));
      message.setFrom(parseInteger(childText(root, "from")));
      message.setKfState(parseInteger(childText(root, "kfstate")));
      message.setChannel(parseInteger(childText(root, "channel")));
      message.setAssessment(parseInteger(childText(root, "assessment")));
      message.setCreateTime(parseLong(childText(root, "createtime")));

      Element contentEl = firstChildElement(root, "content");
      if (contentEl != null) {
        String msgText = childText(contentEl, "msg");
        if (msgText == null) {
          msgText = StringUtils.trimToNull(contentEl.getTextContent());
        }
        message.setContentMsg(msgText);
        if (msgText != null) {
          JsonObject contentObj = new JsonObject();
          contentObj.addProperty("msg", msgText);
          message.setContent(contentObj);
        }
      }

      Element customerEl = firstChildElement(root, "customerInfo");
      if (customerEl != null) {
        CustomerInfo info = new CustomerInfo();
        info.setName(childText(customerEl, "name"));
        info.setAvatar(childText(customerEl, "avatar"));
        info.setOpenid(childText(customerEl, "openid"));
        message.setCustomerInfo(info);
      }
      return message;
    } catch (WxErrorException e) {
      throw e;
    } catch (RuntimeException e) {
      throw new WxErrorException("接收客服消息 XML 解析失败");
    }
  }

  /**
   * 从解密后的 JSON 文本解析回调消息.
   *
   * @param json 解密后的 JSON 字符串
   * @return 客服消息对象
   * @throws WxErrorException JSON 格式非法
   */
  public static KefuReceiveMessage fromJson(String json) throws WxErrorException {
    if (StringUtils.isBlank(json)) {
      throw new WxErrorException("接收客服消息 JSON 内容为空");
    }
    try {
      KefuReceiveMessage message = WxGsonBuilder.create().fromJson(json, KefuReceiveMessage.class);
      if (message == null) {
        throw new WxErrorException("接收客服消息 JSON 解析结果为空");
      }
      JsonObject root = WxGsonBuilder.create().fromJson(json, JsonObject.class);
      if (root != null && root.has("content") && !root.get("content").isJsonNull()) {
        JsonElement contentEl = root.get("content");
        message.setContent(contentEl);
        if (contentEl.isJsonObject() && contentEl.getAsJsonObject().has("msg")) {
          JsonElement msgEl = contentEl.getAsJsonObject().get("msg");
          if (msgEl != null && !msgEl.isJsonNull()) {
            message.setContentMsg(msgEl.getAsString());
          }
        } else if (contentEl.isJsonPrimitive()) {
          message.setContentMsg(contentEl.getAsString());
        }
      }
      return message;
    } catch (WxErrorException e) {
      throw e;
    } catch (RuntimeException e) {
      throw new WxErrorException("接收客服消息 JSON 解析失败");
    }
  }

  private static Element firstChildElement(Element parent, String tagName) {
    NodeList list = parent.getChildNodes();
    for (int i = 0; i < list.getLength(); i++) {
      Node node = list.item(i);
      if (node.getNodeType() == Node.ELEMENT_NODE && tagName.equals(node.getNodeName())) {
        return (Element) node;
      }
    }
    return null;
  }

  private static String childText(Element parent, String tagName) {
    Element child = firstChildElement(parent, tagName);
    return child == null ? null : StringUtils.trimToNull(child.getTextContent());
  }

  private static Integer parseInteger(String value) {
    return value == null ? null : Integer.valueOf(value);
  }

  private static Long parseLong(String value) {
    return value == null ? null : Long.valueOf(value);
  }

  /** 客服人员信息（toString 脱敏排除）. */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(onlyExplicitlyIncluded = true)
  public static class CustomerInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 客服人员的微信昵称. */
    private String name;
    /** 客服人员的头像. */
    private String avatar;
    /** 客服人员的微信 OpenID. */
    private String openid;
  }
}
