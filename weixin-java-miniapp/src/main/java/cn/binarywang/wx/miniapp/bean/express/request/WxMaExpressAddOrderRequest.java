package cn.binarywang.wx.miniapp.bean.express.request;


import cn.binarywang.wx.miniapp.bean.express.*;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <pre>
 * 生成运单请求对象.
 * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-business/api_addorder.html">生成运单</a>
 * </pre>
 * @author <a href="https://github.com/mr-xiaoyu">xiaoyu</a>
 * @since 2019-11-26
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"openid", "orderId", "sender", "receiver", "customRemark"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressAddOrderRequest implements Serializable {

  private static final long serialVersionUID = -7538739003766268386L;


  /**
   * 订单来源
   * <pre>
   * 是否必填： 是
   * 描述： 0为小程序订单，2为App或H5订单，填2则不发送物流服务通知
   * </pre>
   */
  @SerializedName("add_source")
  private Integer addSource;

  /**
   * App或H5的appid
   * <pre>
   * 是否必填： 否
   * 描述： add_source=2时必填，需和开通了物流助手的小程序绑定同一open帐号
   * </pre>
   */
  @SerializedName("wx_appid")
  private String wxAppid;

  /**
   * 订单ID
   * <pre>
   * 是否必填： 是
   * 描述： 须保证全局唯一，不超过512字节
   * </pre>
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 用户openid
   * <pre>
   * 是否必填： 否
   * 描述： 当add_source=2时无需填写（不发送物流服务通知）
   * </pre>
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 快递公司ID
   * <pre>
   * 是否必填： 是
   * 描述： 可通过getAllDelivery查询
   * </pre>
   */
  @SerializedName("delivery_id")
  private String deliveryId;

  /**
   * 快递客户编码或者现付编码
   * <pre>
   * 是否必填： 是
   * </pre>
   */
  @SerializedName("biz_id")
  private String bizId;

  /**
   * 快递备注信息
   * <pre>
   * 是否必填： 否
   * 描述： 比如"易碎物品"，不超过1024字节
   * </pre>
   */
  @SerializedName("custom_remark")
  private String customRemark;

  /**
   * 订单标签id
   * <pre>
   * 是否必填： 否
   * 描述： 用于平台型小程序区分平台上的入驻方，tagid须与入驻方账号一一对应，非平台型小程序无需填写该字段
   * </pre>
   */
  @SerializedName("tagid")
  private Integer tagid;

  /**
   * 预期的上门揽件时间
   * <pre>
   * 是否必填： 否
   * 描述： 顺丰必须传,0表示已事先约定取件时间；否则请传预期揽件时间戳，需大于当前时间，收件员会在预期时间附近上门。例如expect_time为“1557989929”，表示希望收件员将在2019年05月16日14:58:49-15:58:49内上门取货。说明：若选择 了预期揽件时间，请不要自己打单，由上门揽件的时候打印。
   * </pre>
   */
  @SerializedName("expect_time")
  private Long expectTime;

  /**
   * 分单策略：0-线下网点签约（默认），1-总部签约结算（目前支持圆通）.
   * <pre>
   * 是否必填： 否
   * </pre>
   */
  @SerializedName("take_mode")
  private Integer takeMode;

  /**
   * 发件人信息
   * <pre>
   * 是否必填： 是
   * </pre>
   */
  private WxMaExpressOrderPerson sender;

  /**
   * 收件人信息
   * <pre>
   * 是否必填： 是
   * </pre>
   */
  private WxMaExpressOrderPerson receiver;

  /**
   * 包裹信息
   * <pre>
   * 是否必填： 是
   * 描述： 将传递给快递公司
   * </pre>
   */
  private WxMaExpressOrderCargo cargo;

  /**
   * 商品信息
   * <pre>
   * 是否必填： 否
   * 描述： 会展示到物流服务通知和电子面单中
   * </pre>
   */
  private WxMaExpressOrderShop shop;

  /**
   * 保价信息
   * <pre>
   * 是否必填： 是
   * </pre>
   */
  private WxMaExpressOrderInsured insured;

  /**
   * 服务类型
   * <pre>
   * 是否必填： 是
   * </pre>
   */
  private WxMaExpressDelivery.ServiceType service;

  /**
   * 保留15参数构造器以确保向后兼容.
   */
  public WxMaExpressAddOrderRequest(Integer addSource, String wxAppid, String orderId, String openid,
      String deliveryId, String bizId, String customRemark, Integer tagid, Long expectTime,
      WxMaExpressOrderPerson sender, WxMaExpressOrderPerson receiver, WxMaExpressOrderCargo cargo,
      WxMaExpressOrderShop shop, WxMaExpressOrderInsured insured, WxMaExpressDelivery.ServiceType service) {
    this(addSource, wxAppid, orderId, openid, deliveryId, bizId, customRemark, tagid, expectTime,
      null, sender, receiver, cargo, shop, insured, service);
  }

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
