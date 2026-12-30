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
 * 用户下单使用会员权益同步响应（channels_ec_order_use_vip_discount）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_order_use_vip_discount.html">用户下单使用会员权益</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@JacksonXmlRootElement(localName = "xml")
public class VipOrderUseDiscountReply implements Serializable {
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
   * 下单确认结果（1：允许下单，2：不允许下单；为空或其它值时拦截下单）
   */
  @JsonProperty("result")
  @JacksonXmlProperty(localName = "result")
  private Integer result;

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
    return "VipOrderUseDiscountReply(errcode=" + errcode + ", errmsg=" + errmsg + ", result=" + result + ")";
  }
}
