package me.chanjar.weixin.mp.bean.nontax;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 微信非税缴费-缴费支付下单请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxunifiedorder.html">缴费支付下单</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class WxMpNontaxUnifiedOrderRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众号 appid；未传时尝试从配置自动填充
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 服务 id（选填）
   */
  @SerializedName("service_id")
  private Long serviceId;

  /**
   * 银行 id（由微信非税平台分配的全局唯一 id），不指定时在已配置的银行列表中随机选择（选填）
   */
  @SerializedName("bank_id")
  private String bankId;

  /**
   * 清分银行账号，不使用清分机制的不用填（选填，敏感信息）
   */
  @SerializedName("bank_account")
  private String bankAccount;

  /**
   * 指定资金结算到的 mch_id（选填）
   */
  @SerializedName("mch_id")
  private String mchId;

  /**
   * 用户标识；当 trade_type 为 MWEB 时不需要填，其它情况必填（敏感信息）
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 描述（服务名称）（必填）
   */
  @SerializedName("desc")
  private String desc;

  /**
   * 总金额，单位为分（必填）
   */
  @SerializedName("fee")
  private Long fee;

  /**
   * 支付中间页支付完成后跳转的页面，小程序下单非必填，其他必填
   */
  @SerializedName("return_url")
  private String returnUrl;

  /**
   * 用户端 ip（必填）
   */
  @SerializedName("ip")
  private String ip;

  /**
   * 订单号（缴费通知书编号和订单号必须二选一）
   */
  @SerializedName("order_no")
  private String orderNo;

  /**
   * 缴费通知书编号（缴费通知书编号和订单号必须二选一）
   */
  @SerializedName("payment_notice_no")
  private String paymentNoticeNo;

  /**
   * 执收单位编码（必填）
   */
  @SerializedName("department_code")
  private String departmentCode;

  /**
   * 执收单位名称（必填）
   */
  @SerializedName("department_name")
  private String departmentName;

  /**
   * 通知书类型（选填）
   */
  @SerializedName("payment_notice_type")
  private Integer paymentNoticeType;

  /**
   * 行政区划代码（必填）
   */
  @SerializedName("region_code")
  private String regionCode;

  /**
   * 用户姓名（选填，敏感信息）
   */
  @SerializedName("user_name")
  private String userName;

  /**
   * 缴费子项目详情（必填）
   */
  @SerializedName("items")
  private List<WxMpNontaxFeeItem> items;

  /**
   * 缴款通知书创建时间（时间戳，单位为秒）（必填）
   */
  @SerializedName("payment_notice_create_time")
  private Long paymentNoticeCreateTime;

  /**
   * 限缴日期，格式 YYYYMMDD（选填）
   */
  @SerializedName("payment_expire_date")
  private String paymentExpireDate;

  /**
   * 场景（必填）："biz" 微信公众号、"ctiyservice" 城市服务（微信文档原拼写）、"miniprogram" 小程序
   */
  @SerializedName("scene")
  private String scene;

  /**
   * app 的 appid，app 下单时必填（选填）
   */
  @SerializedName("app_appid")
  private String appAppid;

  /**
   * 交易类型，默认是 JSAPI，非微信浏览器的 H5 下单请填 MWEB（选填）
   */
  @SerializedName("trade_type")
  private String tradeType;

  /**
   * 支付中间页/小程序是否自动调起支付（选填）
   */
  @SerializedName("auto_call_pay")
  private Boolean autoCallPay;

  @Override
  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
