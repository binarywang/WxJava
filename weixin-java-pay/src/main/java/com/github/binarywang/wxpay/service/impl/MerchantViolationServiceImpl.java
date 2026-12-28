package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.merchantviolation.MerchantViolationNotifyUrl;
import com.github.binarywang.wxpay.bean.notify.MerchantViolationNotifyResult;
import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MerchantViolationService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/** 管理存量商户平台处置通知。 */
@RequiredArgsConstructor
public class MerchantViolationServiceImpl implements MerchantViolationService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  @Override
  public MerchantViolationNotifyUrl getNotifyUrl() throws WxPayException {
    String url = payService.getPayBaseUrl() + "/v3/merchant-risk-manage/violation-notifications";
    return GSON.fromJson(payService.getV3(url), MerchantViolationNotifyUrl.class);
  }

  @Override
  public void deleteNotifyUrl() throws WxPayException {
    String url = payService.getPayBaseUrl() + "/v3/merchant-risk-manage/violation-notifications";
    payService.deleteV3(url);
  }

  @Override
  public MerchantViolationNotifyResult parseNotification(
    String notifyData, SignatureHeader header) throws WxPayException {
    if (header == null || StringUtils.isAnyBlank(header.getSerial(), header.getSignature(), header.getNonce(),
      header.getTimeStamp(), notifyData)) {
      throw new WxPayException("处置通知正文和签名头不能为空");
    }
    MerchantViolationNotifyResult notice = payService.baseParseOrderNotifyV3Result(
      notifyData, header, MerchantViolationNotifyResult.class, MerchantViolationNotifyResult.DecryptNotifyResult.class);
    OriginNotifyResponse raw = notice.getRawData();
    MerchantViolationNotifyResult.DecryptNotifyResult event = notice.getResult();
    // 官方示例的资源类型为 violation，字段说明为 complaint，均须匹配处置事件类型。
    if (!StringUtils.equalsAny(raw.getEventType(), "VIOLATION.PUNISH", "VIOLATION.INTERCEPT", "VIOLATION.APPEAL")
      || !"encrypt-resource".equals(raw.getResourceType())
      || !StringUtils.equalsAny(raw.getResource().getOriginalType(), "violation", "complaint")
      || !"AEAD_AES_256_GCM".equals(raw.getResource().getAlgorithm()) || event == null
      || StringUtils.isAnyBlank(raw.getId(), event.getSubMchId(), event.getRecordId())) {
      throw new WxPayException("商户处置事件类型或记录不符合预期");
    }
    return notice;
  }
}
