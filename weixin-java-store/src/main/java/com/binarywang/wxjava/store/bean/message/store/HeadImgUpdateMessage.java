package com.binarywang.wxjava.store.bean.message.store;

import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 小店修改头像事件消息（set_shop_headimg）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/storebasics_callback/set_headimg.html">小店修改头像事件</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class HeadImgUpdateMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 小店 AppID
   */
  @JsonProperty("appid")
  @JacksonXmlProperty(localName = "appid")
  private String appid;

  /**
   * 小店旧头像 URL
   */
  @JsonProperty("old_head_img_url")
  @JacksonXmlProperty(localName = "old_head_img_url")
  private String oldHeadImgUrl;

  /**
   * 小店新头像 URL
   */
  @JsonProperty("new_head_img_url")
  @JacksonXmlProperty(localName = "new_head_img_url")
  private String newHeadImgUrl;

  @Override
  public String toString() {
    return "HeadImgUpdateMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }
}
