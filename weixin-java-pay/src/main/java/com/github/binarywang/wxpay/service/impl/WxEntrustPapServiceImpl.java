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
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

/**
 * @author chenliang
 * created on  2021-08-02 4:53 下午
 */
@Slf4j
@RequiredArgsConstructor
public class WxEntrustPapServiceImpl implements WxEntrustPapService {

  private final WxPayService payService;


  @Override
  public String mpSign(WxMpEntrustRequest wxMpEntrustRequest) throws WxPayException {
    Map<String, String> params = directParams(wxMpEntrustRequest);
    if (!Integer.valueOf(1).equals(wxMpEntrustRequest.getReturnWeb())) {
      params.remove("return_web");
    }
    signParams(wxMpEntrustRequest, params, WxPayConstants.SignType.MD5);
    return payService.getPayBaseUrl() + "/papay/entrustweb" + queryString(params);
  }

  @Override
  public String maSign(WxMaEntrustRequest wxMaEntrustRequest) throws WxPayException {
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

  @SneakyThrows
  @Override
  public WxH5EntrustResult h5Sign(WxH5EntrustRequest wxH5EntrustRequest) throws WxPayException {
    wxH5EntrustRequest.checkAndSign(payService.getConfig());
    // 微信最新接口signType不能参与签名，否则报错：签约参数签名校验错误
    wxH5EntrustRequest.setSignType(null);

    String sign = SignUtils.createSign(wxH5EntrustRequest, WxPayConstants.SignType.HMAC_SHA256, payService.getConfig().getMchKey(), null);
    /**
     * https://api.mch.weixin.qq.com/papay/h5entrustweb?appid=wxxxxx&contract_code=001
     * &contract_display_account=name1&mch_id=1223816102&notify_url=www.qq.com%2Ftest%2Fpapay&plan_id=106
     * &request_serial=123&return_appid= wxcbda96de0b165542&clientip=12.1.1.12&timestamp=1414488825
     * &version=1.0&sign= 130C7B07DD3B8074F7BF8BEF5C9A86487A1C57478F8C55587876B9C782F72036
     */
    String url = payService.getPayBaseUrl() + "/papay/h5entrustweb";

    StringBuilder strBuilder = new StringBuilder(url);
    strBuilder.append("?appid=").append(wxH5EntrustRequest.getAppid());
    strBuilder.append("&contract_code=").append(wxH5EntrustRequest.getContractCode());
    strBuilder.append("&contract_display_account=").append(URLEncoder.encode(wxH5EntrustRequest.getContractDisplayAccount(), StandardCharsets.UTF_8.name()));
    strBuilder.append("&mch_id=").append(wxH5EntrustRequest.getMchId()).append("&notify_url=").append(URLEncoder.encode(wxH5EntrustRequest.getNotifyUrl(), StandardCharsets.UTF_8.name()));
    strBuilder.append("&plan_id=").append(wxH5EntrustRequest.getPlanId());
    if (StringUtils.isNotEmpty(wxH5EntrustRequest.getOuterId())) {
      strBuilder.append("&outerid=").append(URLEncoder.encode(wxH5EntrustRequest.getOuterId(), StandardCharsets.UTF_8.name()));
    }
    if (StringUtils.isNotEmpty(wxH5EntrustRequest.getReturnAppid())) {
      strBuilder.append("&return_appid=").append(wxH5EntrustRequest.getReturnAppid());
    }
    strBuilder.append("&clientip=").append(wxH5EntrustRequest.getClientIp());
    strBuilder.append("&request_serial=").append(wxH5EntrustRequest.getRequestSerial()).append("&timestamp=").append(wxH5EntrustRequest.getTimestamp());
    strBuilder.append("&version=").append(wxH5EntrustRequest.getVersion()).append("&sign=").append(sign);

    log.debug("h5纯签约请求URL：{}", strBuilder.toString());

    String responseContent = payService.getV3(strBuilder.toString());
    WxH5EntrustResult result = BaseWxPayResult.fromXML(responseContent, WxH5EntrustResult.class);
    result.checkResult(payService, wxH5EntrustRequest.getSignType(), true);
    return result;
  }

  @Override
  public WxPayEntrustResult paySign(WxPayEntrustRequest wxPayEntrustRequest) throws WxPayException {
    wxPayEntrustRequest.checkAndSign(payService.getConfig());

    String url = payService.getPayBaseUrl() + "/pay/contractorder";
    String responseContent = payService.post(url, wxPayEntrustRequest.toXML(), false);
    WxPayEntrustResult result = BaseWxPayResult.fromXML(responseContent, WxPayEntrustResult.class);
    result.checkResult(payService, wxPayEntrustRequest.getSignType(), true);

    return result;
  }

  @Override
  public WxWithholdResult withhold(WxWithholdRequest wxWithholdRequest) throws WxPayException {
    wxWithholdRequest.checkAndSign(payService.getConfig());
    String url = payService.getPayBaseUrl() + "/pay/pappayapply";
    String responseContent = payService.post(url, wxWithholdRequest.toXML(), false);
    WxWithholdResult result = BaseWxPayResult.fromXML(responseContent, WxWithholdResult.class);
    result.checkResult(payService, wxWithholdRequest.getSignType(), true);
    return result;
  }

  @Override
  public WxPayCommonResult withholdPartner(WxWithholdRequest wxWithholdRequest) throws WxPayException {
    wxWithholdRequest.checkAndSign(payService.getConfig());
    String url = payService.getPayBaseUrl() + "/pay/partner/pappayapply";
    String responseContent = payService.post(url, wxWithholdRequest.toXML(), false);
    WxPayCommonResult result = BaseWxPayResult.fromXML(responseContent, WxPayCommonResult.class);
    result.checkResult(payService, wxWithholdRequest.getSignType(), true);
    return result;
  }

  @Override
  public String preWithhold(WxPreWithholdRequest wxPreWithholdRequest) throws WxPayException {
    String requestParam = WxGsonBuilder.create().toJson(wxPreWithholdRequest);
    String url = payService.getPayBaseUrl() + "/v3/papay/contracts/%s/notify";  // %s为{contract_id}
    String httpResponse = payService.postV3(String.format(url, wxPreWithholdRequest.getContractId()), requestParam);
    return httpResponse;
  }

  @Override
  public WxSignQueryResult querySign(WxSignQueryRequest wxSignQueryRequest) throws WxPayException {
    wxSignQueryRequest.checkAndSign(payService.getConfig());
    String url = payService.getPayBaseUrl() + "/papay/querycontract";
    String responseContent = payService.post(url, wxSignQueryRequest.toXML(), false);
    WxSignQueryResult result = BaseWxPayResult.fromXML(responseContent, WxSignQueryResult.class);
    result.checkResult(payService, wxSignQueryRequest.getSignType(), true);
    return result;
  }

  @Override
  public WxTerminationContractResult terminationContract(WxTerminatedContractRequest wxTerminatedContractRequest) throws WxPayException {
    wxTerminatedContractRequest.checkAndSign(payService.getConfig());
    String url = payService.getPayBaseUrl() + "/papay/deletecontract";
    String responseContent = payService.post(url, wxTerminatedContractRequest.toXML(), false);
    WxTerminationContractResult terminationContractResult = BaseWxPayResult.fromXML(responseContent, WxTerminationContractResult.class);
    terminationContractResult.checkResult(payService, wxTerminatedContractRequest.getSignType(), true);
    return terminationContractResult;
  }

  @Override
  public WxWithholdOrderQueryResult papOrderQuery(WxWithholdOrderQueryRequest wxWithholdOrderQueryRequest) throws WxPayException {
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
  public WxAppEntrustResult appSign(WxAppEntrustRequest request) throws WxPayException {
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
