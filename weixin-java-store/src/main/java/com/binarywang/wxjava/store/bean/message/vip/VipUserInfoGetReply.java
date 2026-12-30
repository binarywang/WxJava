package com.binarywang.wxjava.store.bean.message.vip;

import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.XmlUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 静默关联时获取小程序会员信息同步响应（channels_ec_vip_user_info_get）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_vip_user_info_get.html">静默关联时获取小程序会员信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@JacksonXmlRootElement(localName = "xml")
public class VipUserInfoGetReply implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 错误码（0 表示成功）
   */
  @JsonProperty("errcode")
  @JacksonXmlProperty(localName = "errcode")
  private Integer errcode;

  /**
   * 错误信息
   */
  @JsonProperty("errmsg")
  @JacksonXmlProperty(localName = "errmsg")
  private String errmsg;

  /**
   * 小程序会员状态信息
   */
  @JsonProperty("info")
  @JacksonXmlProperty(localName = "info")
  private ReplyInfo info;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return JsonUtils.encode(this);
  }

  /**
   * 序列化为 XML 字符串.
   *
   * @return XML 字符串
   */
  public String toXml() {
    return XmlUtils.encode(this);
  }

  @Override
  public String toString() {
    return "VipUserInfoGetReply(errcode=" + errcode + ", errmsg=" + errmsg + ")";
  }

  /**
   * 小程序会员详情
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class ReplyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 是否为会员，true 为是，false 为否
     */
    @JsonProperty("is_vip")
    @JacksonXmlProperty(localName = "is_vip")
    private Boolean isVip;

    /**
     * is_vip 为 true 时填写的小程序定义用户会员身份
     */
    @JsonProperty("identity")
    @JacksonXmlProperty(localName = "identity")
    private String identity;

    /**
     * is_vip 为 true 时填写的小程序定义用户会员 ID
     */
    @JsonProperty("outer_userid")
    @JacksonXmlProperty(localName = "outer_userid")
    private String outerUserid;
  }
}
