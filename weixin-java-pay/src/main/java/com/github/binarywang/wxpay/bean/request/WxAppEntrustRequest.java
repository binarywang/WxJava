package com.github.binarywang.wxpay.bean.request;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import org.apache.commons.lang3.StringUtils;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.Map;

/** 直连商户 APP 预签约，默认使用配置的签名方式，未配置时使用 MD5。 */
@Getter
@Setter
@Accessors(chain = true)
@WxXmlAlias("xml")
public class WxAppEntrustRequest extends BaseWxPayRequest {
  private static final long serialVersionUID = 1L;

  /** 委托代扣模板 ID。 */
  @WxXmlAlias("plan_id")
  private String planId;

  /** 商户侧唯一签约协议号，只能使用大小写字母和数字。 */
  @WxXmlAlias("contract_code")
  private String contractCode;

  /** 正整数，请求签约时唯一。 */
  @WxXmlAlias("request_serial")
  private Long requestSerial;

  /** 签约页面展示的账号名称，不支持四字节 UTF-8 字符。 */
  @WxXmlAlias("contract_display_account")
  private String contractDisplayAccount;

  /** 不含查询参数的外网 HTTP 或 HTTPS 回调地址。 */
  @WxXmlAlias("notify_url")
  private String notifyUrl;

  @WxXmlAlias("version")
  private String version = "1.0";

  /** 10 位秒级时间戳，未指定时在签名时填写。 */
  @WxXmlAlias("timestamp")
  private String timestamp;

  /** 传 Y 表示完成后返回原 APP，不传则停留在微信。 */
  @WxXmlAlias("return_app")
  private String returnApp;

  @Override
  public void checkAndSign(WxPayConfig config) throws WxPayException {
    if (StringUtils.isBlank(config.getMchKey()) || StringUtils.isAllBlank(getAppid(), config.getAppId())
      || StringUtils.isAllBlank(getMchId(), config.getMchId())) {
      throw new WxPayException("APP 预签约须提供应用 ID、商户号和商户密钥");
    }
    if (timestamp == null) {
      timestamp = String.valueOf(Instant.now().getEpochSecond());
    }
    super.checkAndSign(config);
  }

  @Override
  protected void checkConstraints() throws WxPayException {
    if (StringUtils.isAnyBlank(planId, contractCode, contractDisplayAccount, notifyUrl)
      || planId.length() > 28 || !contractCode.matches("[a-zA-Z0-9]{1,128}")
      || requestSerial == null || requestSerial <= 0 || contractDisplayAccount.length() > 128
      || contractDisplayAccount.chars().anyMatch(c -> Character.isSurrogate((char) c))
      || !"1.0".equals(version) || !timestamp.matches("[0-9]{10}")
      || (returnApp != null && !"Y".equals(returnApp))) {
      throw new WxPayException("APP 预签约的模板、协议、序列号、账号、版本、时间戳或返回参数无效");
    }
    if (getSubAppId() != null || getSubMchId() != null || getNonceStr() != null || getWorkWxSign() != null) {
      throw new WxPayException("APP 预签约不接受子商户、随机串或企业微信签名");
    }
    try {
      URI uri = new URI(notifyUrl);
      if (notifyUrl.length() > 256 || uri.getHost() == null || uri.getRawQuery() != null || uri.getFragment() != null
        || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) {
        throw new WxPayException("APP 预签约回调须使用不含参数或片段的 HTTP 或 HTTPS 地址");
      }
    } catch (URISyntaxException e) {
      throw new WxPayException("APP 预签约回调地址格式错误");
    }
  }

  @Override
  protected boolean needNonceStr() {
    return false;
  }

  @Override
  protected boolean ignoreSubAppId() {
    return true;
  }

  @Override
  protected boolean ignoreSubMchId() {
    return true;
  }

  @Override
  protected void storeMap(Map<String, String> map) {
    map.put("plan_id", planId);
    map.put("contract_code", contractCode);
    map.put("request_serial", requestSerial == null ? null : requestSerial.toString());
    map.put("contract_display_account", contractDisplayAccount);
    map.put("notify_url", notifyUrl);
    map.put("version", version);
    map.put("timestamp", timestamp);
    map.put("return_app", returnApp);
  }

  @Override
  public String toString() {
    return "WxAppEntrustRequest";
  }
}
