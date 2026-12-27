package com.github.binarywang.wxpay.bean.request;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <pre>
 * 境外微信支付统一下单请求参数对象.
 * 参考文档：https://pay.weixin.qq.com/doc/global/v3/zh/4013014223
 * </pre>
 *
 * @author Binary Wang
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class WxPayUnifiedOrderV3GlobalRequest extends WxPayUnifiedOrderV3Request implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * <pre>
   * 字段名：交易类型
   * 变量名：trade_type
   * 是否必填：是
   * 类型：string[1,16]
   * 描述：
   *  交易类型，取值如下：
   *  JSAPI--JSAPI支付
   *  NATIVE--Native支付
   *  APP--APP支付
   *  MWEB--H5支付
   *  示例值：JSAPI
   * </pre>
   */
  @SerializedName(value = "trade_type")
  private String tradeType;

  /**
   * <pre>
   * 字段名：商户类目
   * 变量名：merchant_category_code
   * 是否必填：是
   * 类型：string[1,16]
   * 描述：
   *  商户类目，境外商户必填
   *  示例值：5812
   * </pre>
   */
  @SerializedName(value = "merchant_category_code")
  private String merchantCategoryCode;

  /** 机构模式必填的子商户号。填写时按机构模式下单。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** 机构模式下的机构商户号，默认取配置中的商户号。 */
  @SerializedName("sp_mchid")
  private String spMchId;

  /** 机构模式下的机构应用 ID，默认取配置中的应用 ID。 */
  @SerializedName("sp_appid")
  private String spAppid;

  /** 机构模式下的子商户应用 ID，使用 sub_openid 时必填。 */
  @SerializedName("sub_appid")
  private String subAppid;

  /** 交易起始时间，RFC 3339 格式。 */
  @SerializedName("time_start")
  private String timeStart;

  /** 机构模式下通过 setPayer 传入，机构和子商户的用户标识二选一。 */
  @Getter
  @Setter
  public static class GlobalPayer extends Payer {
    private static final long serialVersionUID = 1L;

    @SerializedName("sp_openid")
    private String spOpenid;

    @SerializedName("sub_openid")
    private String subOpenid;
  }

  /** 境外交易场景，通过 setSceneInfo 传入。H5 下单必须填写 payerClientIp。 */
  @Getter
  @Setter
  public static class GlobalSceneInfo extends SceneInfo {
    private static final long serialVersionUID = 1L;

    @SerializedName("device_ip")
    private String deviceIp;

    @SerializedName("operator_id")
    private String operatorId;
  }

  /**
   * 境外商品明细。沿用原有 merchantGoodsId、wechatpayGoodsId、unitPrice 属性，
   * 境外下单时分别映射成 goods_id、wxpay_goods_id、price。
   */
  @Getter
  @Setter
  public static class GlobalGoodsDetail extends GoodsDetail {
    private static final long serialVersionUID = 1L;

    @SerializedName("category")
    private String category;
  }
}
