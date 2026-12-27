package com.github.binarywang.wxpay.bean.result;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlMapper;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Document;

/**
 * @author chenliang
 * created on  2021-08-02 4:59 下午
 * <pre>
 *   微信签约/解约 回调结果
 * </pre>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@WxXmlAlias("xml")
public class WxSignStatusNotifyResult extends BaseWxPayResult {

  private static final long serialVersionUID = 1L;

  /**
   * 签约协议号
   */
  @WxXmlAlias("contract_code")
  private String contractCode;

  /**
   * 模板ID
   */
  @WxXmlAlias("plan_id")
  private String planId;

  /**
   * 用户表示
   */
  @WxXmlAlias("openid")
  private String openId;

  /**
   * 变更类型， ADD：签约，DELETE：解约
   */
  @WxXmlAlias("change_type")
  private String changeType;

  /**
   * 操作时间
   */
  @WxXmlAlias("operate_time")
  private String operateTime;

  /**
   * 委托代扣协议ID
   */
  @WxXmlAlias("contract_id")
  private String contractId;

  /**
   * 协议到期时间，ADD会有，长期有效，忽略
   * 非必传
   */
  @WxXmlAlias("contract_expired_time")
  private String contractExpiredTime;

  /**
   * DELETE时返回，0: 未解约，1：有效期过期自动解约，2：用户主动解约，3：商户api解约，4：商户平台解约，5：用户账号注销
   * 非必传
   */
  @WxXmlAlias("contract_termination_mode")
  private Integer contractTerminationMode;

  /**
   * 请求序列号
   */
  @WxXmlAlias("request_serial")
  private Long requestSerial;

  /**
   * 校验返回结果签名.
   * 签约/解约异步通知必须携带非空签名，防止去掉 sign 并置空 return_code 时绕过验签.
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
   * From xml wx sign notify result.
   *
   * @param xmlString the xml string
   * @return the wx sign result
   */
  public static WxSignStatusNotifyResult fromXML(String xmlString) {
    WxSignStatusNotifyResult result = WxXmlMapper.fromXml(WxSignStatusNotifyResult.class, xmlString);
    result.setXmlString(xmlString);
    return result;
  }

  @Override
  protected void loadXml(Document d) {
    contractCode = readXmlString(d, "contract_code");
    planId = readXmlString(d, "plan_id");
    openId = readXmlString(d, "openid");
    changeType = readXmlString(d, "change_type");
    operateTime = readXmlString(d, "operate_time");
    contractId = readXmlString(d, "contract_id");
    contractExpiredTime = readXmlString(d, "contract_expired_time");
    contractTerminationMode = readXmlInteger(d, "contract_termination_mode");
    requestSerial = readXmlLong(d, "request_serial");
  }

  @Override
  public String toString() {
    return WxGsonBuilder.create().toJson(this);
  }
}
