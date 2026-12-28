package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.customs.CustomsV2DeclarationRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2DeclarationResult;
import com.github.binarywang.wxpay.bean.customs.CustomsV2QueryRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2QueryResult;
import com.github.binarywang.wxpay.bean.customs.CustomsV2RedeclareRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2RedeclareResult;
import com.github.binarywang.wxpay.bean.customs.CustomsV2Request;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.CustomDeclarationV2Service;
import com.github.binarywang.wxpay.service.WxPayService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/** 微信支付 V2 报关。 */
@RequiredArgsConstructor
public class CustomDeclarationV2ServiceImpl implements CustomDeclarationV2Service {
  private final WxPayService payService;

  private <T extends BaseWxPayResult> T execute(String path, CustomsV2Request request, Class<T> type)
    throws WxPayException {
    request.checkAndSign(payService.getConfig());
    String xml = payService.post(payService.getPayBaseUrl() + path, request.toXML(), false, "text/xml");
    T result = BaseWxPayResult.fromXML(xml, type);
    result.checkResult(payService, WxPayConstants.SignType.MD5, true);
    if (!"SUCCESS".equals(result.getReturnCode()) || !"SUCCESS".equals(result.getResultCode())
      || StringUtils.isBlank(result.getSign())) {
      throw new WxPayException("V2 报关响应缺少成功状态或签名");
    }
    if (!request.getMchId().equals(result.getMchId()) || !request.getAppid().equals(result.getAppid())) {
      throw new WxPayException("V2 报关响应的商户或应用与请求不一致");
    }
    return result;
  }

  @Override
  public CustomsV2DeclarationResult declare(CustomsV2DeclarationRequest request) throws WxPayException {
    return execute("/cgi-bin/mch/customs/customdeclareorder", request, CustomsV2DeclarationResult.class);
  }

  @Override
  public CustomsV2QueryResult query(CustomsV2QueryRequest request) throws WxPayException {
    return execute("/cgi-bin/mch/customs/customdeclarequery", request, CustomsV2QueryResult.class);
  }

  @Override
  public CustomsV2RedeclareResult redeclare(CustomsV2RedeclareRequest request) throws WxPayException {
    return execute("/cgi-bin/mch/newcustoms/customdeclareredeclare", request, CustomsV2RedeclareResult.class);
  }
}
