package cn.binarywang.wx.miniapp.bean.express;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

/**
 * 物流助手下单及运力事件发件人/收件人信息（add_waybill / add_single_waybill / query_single_waybill_fee / query_single_waybill）.
 *
 * <p>文档：
 * <ul>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/Request_an_order_event.html">请求下单事件</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/query_waybill.html">查询运单</a></li>
 * </ul>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaExpressEventContact implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 姓名. */
  @SerializedName("Name")
  @WxXmlAlias("Name")
  @WxXmlCData
  private String name;

  /** 座机号码. */
  @SerializedName("Tel")
  @WxXmlAlias("Tel")
  @WxXmlCData
  private String tel;

  /** 手机号码. */
  @SerializedName("Mobile")
  @WxXmlAlias("Mobile")
  @WxXmlCData
  private String mobile;

  /** 公司名. */
  @SerializedName("Company")
  @WxXmlAlias("Company")
  @WxXmlCData
  private String company;

  /** 邮编. */
  @SerializedName("PostCode")
  @WxXmlAlias("PostCode")
  @WxXmlCData
  private String postCode;

  /** 所在国家，默认为中国. */
  @SerializedName("Country")
  @WxXmlAlias("Country")
  @WxXmlCData
  private String country;

  /** 省份. */
  @SerializedName("Province")
  @WxXmlAlias("Province")
  @WxXmlCData
  private String province;

  /** 地区/市. */
  @SerializedName("City")
  @WxXmlAlias("City")
  @WxXmlCData
  private String city;

  /** 区/县. */
  @SerializedName("Area")
  @WxXmlAlias("Area")
  @WxXmlCData
  private String area;

  /** 街道（add_single_waybill / query_single_waybill_fee / query_single_waybill）. */
  @SerializedName("Street")
  @WxXmlAlias("Street")
  @WxXmlCData
  private String street;

  /** 详细地址. */
  @SerializedName("Address")
  @WxXmlAlias("Address")
  @WxXmlCData
  private String address;

  /** 地址 ID（add_single_waybill）. */
  @SerializedName("Id")
  @WxXmlAlias("Id")
  @WxXmlCData
  private String id;
}
