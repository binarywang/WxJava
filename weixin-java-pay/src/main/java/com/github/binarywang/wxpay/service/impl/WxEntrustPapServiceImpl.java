package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.request.*;
import com.github.binarywang.wxpay.bean.result.*;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxEntrustPapService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import com.google.common.net.UrlEscapers;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.TreeMap;

/**
 * @author chenliang
 * created on  2021-08-02 4:53 下午
 */
@RequiredArgsConstructor
public class WxEntrustPapServiceImpl implements WxEntrustPapService {

  private final WxPayService payService;


  @Override
  public String mpSign(WxMpEntrustRequest wxMpEntrustRequest) throws WxPayException {
    if (wxMpEntrustRequest == null) {
      throw new WxPayException("公众号纯签约请求参数不能为空");
    }
    Map<String, String> params = directParams(wxMpEntrustRequest);
    if (!Integer.valueOf(1).equals(wxMpEntrustRequest.getReturnWeb())) {
      params.remove("return_web");
    }
    signParams(wxMpEntrustRequest, params, WxPayConstants.SignType.MD5);
    return payService.getPayBaseUrl() + "/papay/entrustweb" + queryString(params);
  }

  @Override
  public String maSign(WxMaEntrustRequest wxMaEntrustRequest) throws WxPayException {
    if (wxMaEntrustRequest == null) {
      throw new WxPayException("小程序纯签约请求参数不能为空");
    }
    Map<String, String> params = directParams(wxMaEntrustRequest);
    signParams(wxMaEntrustRequest, params, WxPayConstants.SignType.MD5);
    JsonObject extraData = new JsonObject();
    params.forEach(extraData::addProperty);
    extraData.addProperty("request_serial", wxMaEntrustRequest.getRequestSerial());
    try {
      extraData.addProperty("timestamp", Long.parseLong(wxMaEntrustRequest.getTimestamp()));
    } catch (NumberFormatException e) {
      throw new WxPayException("小程序纯签约时间戳应为秒级整数", e);
    }
    extraData.addProperty("notify_url", UrlEscapers.urlFormParameterEscaper().escape(wxMaEntrustRequest.getNotifyUrl()));
    return extraData.toString();
  }

  @Override
  public WxH5EntrustResult h5Sign(WxH5EntrustRequest wxH5EntrustRequest) throws WxPayException {
    if (wxH5EntrustRequest == null) {
      throw new WxPayException("H5 纯签约请求参数不能为空");
    }
    Map<String, String> params = directParams(wxH5EntrustRequest);
    String type = StringUtils.defaultIfBlank(wxH5EntrustRequest.getSignType(), WxPayConstants.SignType.HMAC_SHA256);
    if (WxPayConstants.SignType.MD5.equals(type)) {
      params.put("sign_type", type);
    }
    signParams(wxH5EntrustRequest, params, type);
    String url = payService.getPayBaseUrl() + "/papay/h5entrustweb" + queryString(params);
    WxH5EntrustResult result = BaseWxPayResult.fromXML(payService.getV2(url), WxH5EntrustResult.class);
    result.checkResult(payService, type, true);
    if (!"SUCCESS".equals(result.getReturnCode()) || !"SUCCESS".equals(result.getResultCode())) {
      throw new WxPayException("H5 纯签约应答缺少成功状态");
    }
    return result;
  }

  @Override
  public WxPayEntrustResult paySign(WxPayEntrustRequest wxPayEntrustRequest) throws WxPayException {
    if (wxPayEntrustRequest == null) {
      throw new WxPayException("支付中签约请求参数不能为空");
    }
    wxPayEntrustRequest.checkAndSign(payService.getConfig());

    String url = payService.getPayBaseUrl() + "/pay/contractorder";
    String responseContent = payService.post(url, wxPayEntrustRequest.toXML(), false);
    WxPayEntrustResult result = BaseWxPayResult.fromXML(responseContent, WxPayEntrustResult.class);
    result.checkResult(payService, wxPayEntrustRequest.getSignType(), true);

    return result;
  }

  @Override
  public WxWithholdResult withhold(WxWithholdRequest wxWithholdRequest) throws WxPayException {
    if (wxWithholdRequest == null) {
      throw new WxPayException("委托代扣申请扣款请求参数不能为空");
    }
    wxWithholdRequest.checkAndSign(payService.getConfig());
    String url = payService.getPayBaseUrl() + "/pay/pappayapply";
    String responseContent = payService.post(url, wxWithholdRequest.toXML(), false);
    WxWithholdResult result = BaseWxPayResult.fromXML(responseContent, WxWithholdResult.class);
    result.checkResult(payService, wxWithholdRequest.getSignType(), true);
    return result;
  }

  @Override
  public WxPayCommonResult withholdPartner(WxWithholdRequest wxWithholdRequest) throws WxPayException {
    if (wxWithholdRequest == null) {
      throw new WxPayException("服务商委托代扣申请扣款请求参数不能为空");
    }
    wxWithholdRequest.checkAndSign(payService.getConfig());
    String url = payService.getPayBaseUrl() + "/pay/partner/pappayapply";
    String responseContent = payService.post(url, wxWithholdRequest.toXML(), false);
    WxPayCommonResult result = BaseWxPayResult.fromXML(responseContent, WxPayCommonResult.class);
    result.checkResult(payService, wxWithholdRequest.getSignType(), true);
    return result;
  }

  @Override
  public String preWithhold(WxPreWithholdRequest wxPreWithholdRequest) throws WxPayException {
    if (wxPreWithholdRequest == null) {
      throw new WxPayException("预扣费通知请求参数不能为空");
    }
    String contractId = wxPreWithholdRequest.getContractId();
    if (StringUtils.isBlank(contractId) || ".".equals(contractId) || "..".equals(contractId)
      || contractId.contains("/")) {
      throw new WxPayException("contractId不能为空或包含非法路径字符");
    }
    String requestParam = WxGsonBuilder.create().toJson(wxPreWithholdRequest);
    String url = payService.getPayBaseUrl() + "/v3/papay/contracts/%s/notify";
    String encodedContractId = UrlEscapers.urlPathSegmentEscaper().escape(contractId.trim());
    return payService.postV3(String.format(url, encodedContractId), requestParam);
  }

  @Override
  public WxSignQueryResult querySign(WxSignQueryRequest wxSignQueryRequest) throws WxPayException {
    if (wxSignQueryRequest == null) {
      throw new WxPayException("查询签约关系请求参数不能为空");
    }
    wxSignQueryRequest.checkAndSign(payService.getConfig());
    String url = payService.getPayBaseUrl() + "/papay/querycontract";
    String responseContent = payService.post(url, wxSignQueryRequest.toXML(), false);
    WxSignQueryResult result = BaseWxPayResult.fromXML(responseContent, WxSignQueryResult.class);
    result.checkResult(payService, wxSignQueryRequest.getSignType(), true);
    return result;
  }

  @Override
  public WxTerminationContractResult terminationContract(WxTerminatedContractRequest wxTerminatedContractRequest) throws WxPayException {
    if (wxTerminatedContractRequest == null) {
      throw new WxPayException("申请解约请求参数不能为空");
    }
    wxTerminatedContractRequest.checkAndSign(payService.getConfig());
    String url = payService.getPayBaseUrl() + "/papay/deletecontract";
    String responseContent = payService.post(url, wxTerminatedContractRequest.toXML(), false);
    WxTerminationContractResult terminationContractResult = BaseWxPayResult.fromXML(responseContent, WxTerminationContractResult.class);
    terminationContractResult.checkResult(payService, wxTerminatedContractRequest.getSignType(), true);
    return terminationContractResult;
  }

  @Override
  public WxWithholdOrderQueryResult papOrderQuery(WxWithholdOrderQueryRequest wxWithholdOrderQueryRequest) throws WxPayException {
    if (wxWithholdOrderQueryRequest == null) {
      throw new WxPayException("查询代扣订单请求参数不能为空");
    }
    wxWithholdOrderQueryRequest.checkAndSign(payService.getConfig());
    String url = payService.getPayBaseUrl() + "/pay/paporderquery";
    String responseContent = payService.post(url, wxWithholdOrderQueryRequest.toXML(), false);
    WxWithholdOrderQueryResult wxWithholdOrderQueryResult = BaseWxPayResult.fromXML(responseContent, WxWithholdOrderQueryResult.class);
    wxWithholdOrderQueryResult.checkResult(payService, wxWithholdOrderQueryRequest.getSignType(), true);
    return wxWithholdOrderQueryResult;
  }

  /**
   * 解析签约回调通知并强制校验签名.
   *
   * @param xmlData 回调通知 XML 报文
   * @return 解析并验签后的签约结果
   * @throws WxPayException 签名缺失、签名校验失败或业务结果异常时抛出
   */
  @Override
  public WxSignQueryResult parseSignNotifyResult(String xmlData) throws WxPayException {
    WxSignQueryResult result = BaseWxPayResult.fromXML(xmlData, WxSignQueryResult.class);
    if (StringUtils.isBlank(result.getSign())) {
      throw new WxPayException("伪造的通知！");
    }
    result.checkResult(payService, WxPayConstants.SignType.MD5, true);
    return result;
  }

  @Override
  public WxWithholdNotifyResult parseWithholdNotifyResult(String xmlData) throws WxPayException {
    return parseWithholdNotifyResult(xmlData, null);
  }

  @Override
  public WxWithholdNotifyResult parseWithholdNotifyResult(String xmlData, String signType) throws WxPayException {
    if (StringUtils.isBlank(xmlData)) {
      throw new WxPayException("扣款结果通知报文不能为空");
    }
    WxWithholdNotifyResult result = WxWithholdNotifyResult.fromXML(xmlData);
    String resolvedSignType = StringUtils.isNotBlank(signType)
      ? signType
      : StringUtils.defaultIfBlank(payService.getConfig().getSignType(), WxPayConstants.SignType.MD5);
    result.checkResult(payService, resolvedSignType, false);
    return result;
  }

  @Override
  public WxAppEntrustResult appSign(WxAppEntrustRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("APP 纯签约请求参数不能为空");
    }
    request.checkAndSign(payService.getConfig());
    String url = payService.getPayBaseUrl() + "/papay/preentrustweb";
    String response = payService.post(url, request.toXML(), false, "text/xml");
    WxAppEntrustResult result = BaseWxPayResult.fromXML(response, WxAppEntrustResult.class);
    result.checkResult(payService, request.getSignType(), true);
    if (!"SUCCESS".equals(result.getReturnCode()) || !"SUCCESS".equals(result.getResultCode())
      || StringUtils.isAnyBlank(result.getSign(), result.getNonceStr(), result.getPreEntrustWebId())) {
      throw new WxPayException("APP 预签约成功应答缺少状态、签名、随机串或预签约 ID");
    }
    if (!request.getAppid().equals(result.getAppid()) || !request.getMchId().equals(result.getMchId())) {
      throw new WxPayException("APP 预签约应答的应用或商户与请求不一致");
    }
    return result;
  }

  private Map<String, String> directParams(BaseWxPayRequest request) throws WxPayException {
    if (StringUtils.isBlank(payService.getConfig().getMchKey())) {
      throw new WxPayException("纯签约须提供商户密钥");
    }
    request.checkAndSign(payService.getConfig());
    if (StringUtils.isAnyBlank(request.getAppid(), request.getMchId())) {
      throw new WxPayException("纯签约须提供应用 ID 和商户号");
    }
    Map<String, String> params = new TreeMap<>(request.getSignParams());
    params.remove("sub_appid");
    params.remove("sub_mch_id");
    params.remove("workwx_sign");
    params.remove("nonce_str");
    params.remove("sign_type");
    params.values().removeIf(StringUtils::isEmpty);
    return params;
  }

  private void signParams(BaseWxPayRequest request, Map<String, String> params, String type) {
    String sign = SignUtils.createSign(params, type, payService.getConfig().getMchKey(), new String[0]);
    request.setSign(sign);
    params.put("sign", sign);
  }

  private String queryString(Map<String, String> params) {
    StringBuilder query = new StringBuilder();
    params.forEach((key, value) -> query.append(query.length() == 0 ? '?' : '&').append(key)
      .append('=').append(UrlEscapers.urlFormParameterEscaper().escape(value)));
    return query.toString();
  }
}
