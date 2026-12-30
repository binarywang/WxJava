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
 * 静默关联时获取小程序会员信息回调消息（channels_ec_vip_user_info_get）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_vip_user_info_get.html">静默关联时获取小程序会员信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class VipUserInfoGetMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 店铺信息主体
   */
  @JsonProperty("info")
  @JacksonXmlProperty(localName = "info")
  private VipShopInfo info;

  @Override
  public String toString() {
    return "VipUserInfoGetMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }

  /**
   * 店铺信息
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class VipShopInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 店铺 AppID
     */
    @JsonProperty("shop_appid")
    @JacksonXmlProperty(localName = "shop_appid")
    private String shopAppid;
  }
}
