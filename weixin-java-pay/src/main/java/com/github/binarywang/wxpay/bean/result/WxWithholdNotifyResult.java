package com.github.binarywang.wxpay.bean.result;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlMapper;
import com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyCoupon;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author chenliang
 * created on  2021-08-02 5:09 下午
 *
 * <pre>
 *   微信代扣扣款回调结果
 *   文档地址：<a href="https://pay.weixin.qq.com/doc/v2/merchant/4011987465">扣款结果通知</a>
 * </pre>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"openId", "subOpenId", "bankType"})
@NoArgsConstructor
@WxXmlAlias("xml")
public class WxWithholdNotifyResult extends BaseWxPayResult {

  private static final long serialVersionUID = 1L;

  /**
   * 设备号
   * 非必传
   */
  @WxXmlAlias("device_info")
  private String deviceInfo;

  /**
   * 用户标识
   */
  @WxXmlAlias("openid")
  private String openId;

  /**
   * 用户子标识
   * 非必传
   */
  @WxXmlAlias("sub_openid")
  private String subOpenId;

  /**
   * 是否关注公众号
   * 非必传
   */
  @WxXmlAlias("is_subscribe")
  private String isSubscribe;

  /**
   * 是否关注子商户关联的公众号
   * 非必传
   */
  @WxXmlAlias("sub_is_subscribe")
  private String subIsSubscribe;

  /**
   * 付款银行
   */
  @WxXmlAlias("bank_type")
  private String bankType;

  /**
   * 总金额
   */
  @WxXmlAlias("total_fee")
  private Integer totalFee;

  /**
   * 货币类型
   * 非必传
   */
  @WxXmlAlias("fee_type")
  private String feeType;

  /**
   * 现金支付金额
   */
  @WxXmlAlias("cash_fee")
  private Integer cashFee;

  /**
   * 现金支付货币类型
   * 非必传
   */
  @WxXmlAlias("cash_fee_type")
  private String cashFeeType;

  /**
   * 交易状态
   * SUCCESS ： 支付成功，REFUND：转入退款，NOTPAY：未支付，CLOSED：已关闭，ACCEPT：已接收，PAY_FAIL:支付失败
   */
  @WxXmlAlias("trade_state")
  private String tradeState;

  /**
   * 代金券或立减优惠金额
   * 非必传
   */
  @WxXmlAlias("coupon_fee")
  private Integer couponFee;

  /**
   * 代金券或立减优惠使用数量
   */
  @WxXmlAlias("coupon_count")
  private Integer couponCount;

  private List<WxPayOrderNotifyCoupon> couponList;


  /**
   * 微信支付单号
   */
  @WxXmlAlias("transaction_id")
  private String transactionId;

  /**
   * 商户订单号
   */
  @WxXmlAlias("out_trade_no")
  private String outTradeNo;

  /**
   * 商家数据包
   */
  @WxXmlAlias("attach")
  private String attach;

  /**
   * 支付完成时间
   */
  @WxXmlAlias("time_end")
  private String timeEnd;

  /**
   * 委托代扣协议ID
   */
  @WxXmlAlias("contract_id")
  private String contractId;



  /**
   * 校验返回结果签名.
   * 代扣扣款异步通知必须携带非空签名，防止去掉 sign 并置空 return_code 时绕过验签.
   *
   * @param wxPayService 微信支付服务
   * @param signType     签名类型
   * @param checkSuccess 是否同时检查结果是否成功
   * @throws WxPayException 签名缺失、签名校验失败或业务结果异常时抛出
   */
  @Override
  public void checkResult(WxPayService wxPayService, String signType, boolean checkSuccess) throws WxPayException {
    // 防止伪造通知：异步通知必须包含签名，避免去掉 sign 且置空 return_code 时跳过验签
    if (StringUtils.isBlank(getSign())) {
      throw new WxPayException("伪造的通知！");
    }

    super.checkResult(wxPayService, signType, checkSuccess);
  }

  /**
   * From xml wx withhold notify result.
   *
   * @param xmlString the xml string
   * @return the wx withhold result
   */
  public static WxWithholdNotifyResult fromXML(String xmlString) {
    WxWithholdNotifyResult result = WxXmlMapper.fromXml(WxWithholdNotifyResult.class, xmlString);
    result.setXmlString(xmlString);
    result.composeCoupons();
    return result;
  }

  @Override
  public Map<String, String> toMap() {
    Map<String, String> resultMap = StringUtils.isNotBlank(this.getXmlString())
      ? super.toMap()
      : SignUtils.xmlBean2Map(this);
    if (this.getCouponCount() != null && this.getCouponCount() > 0 && couponList != null) {
      int limit = Math.min(this.getCouponCount(), couponList.size());
      for (int i = 0; i < limit; i++) {
        WxPayOrderNotifyCoupon coupon = couponList.get(i);
        if (coupon != null) {
          resultMap.putAll(coupon.toMap(i));
        }
      }
    }
    return resultMap;
  }

  @Override
  protected void loadXml(Document d) {
    deviceInfo = readXmlString(d, "device_info");
    openId = readXmlString(d, "openid");
    isSubscribe = readXmlString(d, "is_subscribe");
    subIsSubscribe = readXmlString(d, "sub_is_subscribe");
    subOpenId = readXmlString(d, "sub_openid");
    bankType = readXmlString(d, "bank_type");
    totalFee = readXmlInteger(d, "total_fee");
    feeType = readXmlString(d, "fee_type");
    cashFee = readXmlInteger(d, "cash_fee");
    cashFeeType = readXmlString(d, "cash_fee_type");
    couponFee = readXmlInteger(d, "coupon_fee");
    couponCount = readXmlInteger(d, "coupon_count");
    transactionId = readXmlString(d, "transaction_id");
    outTradeNo = readXmlString(d, "out_trade_no");
    attach = readXmlString(d, "attach");
    timeEnd = readXmlString(d, "time_end");
    tradeState = readXmlString(d, "trade_state");
    contractId = readXmlString(d, "contract_id");

    composeCoupons();
  }

  /**
   * 通过xml组装couponList属性内容.
   */
  protected void composeCoupons() {
    if (this.couponCount == null || this.couponCount == 0) {
      return;
    }
    IndexedFields fields = indexedFields();
    fields.reserve(couponCount);
    this.couponList = new ArrayList<>(couponCount);
    for (int i = 0; i < this.couponCount; i++) {
      WxPayOrderNotifyCoupon coupon = new WxPayOrderNotifyCoupon();
      coupon.setCouponId(fields.text("coupon_id_" + i));
      coupon.setCouponType(fields.text("coupon_type_" + i));
      coupon.setCouponFee(fields.number("coupon_fee_" + i));
      couponList.add(coupon);
    }
  }

}
