package com.github.binarywang.wxpay.bean.result;

import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import org.w3c.dom.Document;

import java.io.Serializable;

/**
 * @author chenliang
 * created on  2021-08-02 5:38 下午
 *
 * <pre>
 *   支付中签约返回结果
 * </pre>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@XStreamAlias("xml")
public class WxPayEntrustResult extends BaseWxPayResult implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 预签约结果
   */
  @XStreamAlias("contract_result_code")
  private String contractResultCode;

  /**
   * 预约签约错误码
   */
  @XStreamAlias("contract_err_code")
  private String contractErrCode;

  /**
   * 预签约错误描述
   */
  @XStreamAlias("contract_err_code_des")
  private String contractErrCodeDes;

  /**
   * 预支付ID
   */
  @XStreamAlias("prepay_id")
  private String prepayId;

  /**
   * 交易类型
   */
  @XStreamAlias("trade_type")
  private String tradeType;

  /**
   * 二维码链接
   * 非必传
   */
  @XStreamAlias("code_url")
  private String codeUrl;

  /**
   * 模板ID
   * 非必传
   */
  @XStreamAlias("plan_id")
  private Integer planId;

  /**
   * 请求序列号
   * 非必传
   */
  @XStreamAlias("request_serial")
  private Long requestSerial;

  /**
   * 签约协议号
   * 非必传
   */
  @XStreamAlias("contract_code")
  private String contractCode;

  /**
   * 用户账户展示名称
   * 非必传
   */
  @XStreamAlias("contract_display_account")
  private String contractDisplayAccount;

  /**
   * 支付跳转链接
   * 非必传
   */
  @XStreamAlias("mweb_url")
  private String mwebUrl;

  /**
   * 商户订单号
   */
  @XStreamAlias("out_trade_no")
  private String outTradeNo;


  @Override
  protected void loadXml(Document d) {
    contractResultCode = readXmlString(d, "contract_result_code");
    contractErrCode = readXmlString(d, "contract_err_code");
    contractErrCodeDes = readXmlString(d, "contract_err_code_des");
    prepayId = readXmlString(d, "prepay_id");
    tradeType = readXmlString(d, "trade_type");
    codeUrl = readXmlString(d, "code_url");
    planId = readXmlInteger(d, "plan_id");
    requestSerial = readXmlLong(d, "request_serial");
    contractCode = readXmlString(d, "contract_code");
    contractDisplayAccount = readXmlString(d, "contract_display_account");
    mwebUrl = readXmlString(d, "mweb_url");
    outTradeNo = readXmlString(d, "out_trade_no");
  }

  /**
   * 校验返回结果签名.
   *
   * @param wxPayService the wx pay service
   * @param signType     签名类型
   * @param checkSuccess 是否同时检查结果是否成功
   * @throws WxPayException the wx pay exception
   */

  @Override
  public void checkResult(WxPayService wxPayService, String signType, boolean checkSuccess) throws WxPayException {
    super.checkResult(wxPayService, signType, checkSuccess);
  }

  @Override
  void logBusinessFailure() {
    getLogger().warn("支付签约失败，返回码 {}，结果码 {}，错误码 {}，预签约错误码 {}，预签约结果 {}",
      getReturnCode(), getResultCode(), getErrCode(), getContractErrCode(), getContractResultCode());
  }

  @Override
  public String toString() {
    return WxGsonBuilder.create().toJson(this);
  }
}
