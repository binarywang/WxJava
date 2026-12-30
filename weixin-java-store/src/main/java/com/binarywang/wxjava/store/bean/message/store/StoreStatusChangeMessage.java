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
 * 小店状态变更回调事件消息（channels_ec_change_status）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/storebasics_callback/channels_ec_basic_change_status.html">小店状态变更回调事件</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class StoreStatusChangeMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 小店 AppID
   */
  @JsonProperty("appid")
  @JacksonXmlProperty(localName = "appid")
  private String appid;

  /**
   * 变更 Unix 时间戳（秒）
   */
  @JsonProperty("change_timestamp")
  @JacksonXmlProperty(localName = "change_timestamp")
  private Long changeTimestamp;

  /**
   * 扭转前的店铺状态
   */
  @JsonProperty("old_status")
  @JacksonXmlProperty(localName = "old_status")
  private String oldStatus;

  /**
   * 扭转后的店铺状态
   */
  @JsonProperty("new_status")
  @JacksonXmlProperty(localName = "new_status")
  private String newStatus;

  @Override
  public String toString() {
    return "StoreStatusChangeMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }
}
