package com.binarywang.wxjava.store.bean.message.vip;

import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 用户静默关联小店会员通知消息（channels_ec_vip_user_auto_add）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_vip_user_auto_add.html">用户静默关联小店会员通知</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class VipUserAutoAddMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 静默关联信息
   */
  @JsonProperty("info")
  @JacksonXmlProperty(localName = "info")
  private VipAutoAddInfo info;

  @Override
  public String toString() {
    return "VipUserAutoAddMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }

  /**
   * 静默关联会员详情
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class VipAutoAddInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 小程序定义的用户会员身份
     */
    @JsonProperty("identity")
    @JacksonXmlProperty(localName = "identity")
    private String identity;

    /**
     * 小程序定义的用户会员 ID
     */
    @JsonProperty("outer_userid")
    @JacksonXmlProperty(localName = "outer_userid")
    private String outerUserid;

    /**
     * 小店 AppID
     */
    @JsonProperty("shop_appid")
    @JacksonXmlProperty(localName = "shop_appid")
    private String shopAppid;

    /**
     * 关联成功时间戳（秒）
     */
    @JsonProperty("add_time")
    @JacksonXmlProperty(localName = "add_time")
    private Long addTime;
  }
}
