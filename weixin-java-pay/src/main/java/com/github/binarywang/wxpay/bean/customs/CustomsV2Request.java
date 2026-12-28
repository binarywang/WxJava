package com.github.binarywang.wxpay.bean.customs;

import com.github.binarywang.wxpay.bean.request.BaseWxPayRequest;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.util.SignUtils;
import org.apache.commons.lang3.StringUtils;

/** 报关 XML 使用 MD5，不传随机串、子商户或企业微信签名字段。 */
public abstract class CustomsV2Request extends BaseWxPayRequest {
  private static final long serialVersionUID = 1L;

  @Override
  public void checkAndSign(WxPayConfig config) throws WxPayException {
    checkConstraints();
    setAppid(StringUtils.defaultIfBlank(getAppid(), config.getAppId()));
    setMchId(StringUtils.defaultIfBlank(getMchId(), config.getMchId()));
    if (StringUtils.isAnyBlank(getAppid(), getMchId(), config.getMchKey())) {
      throw new WxPayException("V2 报关须提供应用 ID、商户号和商户密钥");
    }
    setSubAppId(null);
    setSubMchId(null);
    setNonceStr(null);
    setWorkWxSign(null);
    setSignType(null);
    setSign(SignUtils.createSign(getSignParams(), WxPayConstants.SignType.MD5, config.getMchKey(), new String[0]));
  }

  @Override
  public String toString() {
    return getClass().getSimpleName();
  }
}
