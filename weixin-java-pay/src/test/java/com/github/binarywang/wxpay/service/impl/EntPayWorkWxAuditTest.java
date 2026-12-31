package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.entpay.EntPayRedpackRequest;
import com.github.binarywang.wxpay.bean.entpay.EntPayRedpackResult;
import com.github.binarywang.wxpay.bean.entpay.EntPayResult;
import com.github.binarywang.wxpay.bean.entwxpay.EntWxEmpPayRequest;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import org.testng.annotations.Test;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * 企业微信支付（发放企业红包 90275 / 向员工付款 90278）脱敏与空值修复单元测试.
 */
public class EntPayWorkWxAuditTest {

  @Test
  public void shouldHandleOptionalNullFieldsInToEmpPayAndMaskSensitiveFields() throws Exception {
    WxPayConfig config = new WxPayConfig();
    config.setAppId("ww_corp_001");
    config.setMchId("1900000109");
    config.setMchKey("12345678901234567890123456789012");
    config.setEntPayKey("ent_secret_key_123456");

    AtomicReference<String> urlRef = new AtomicReference<>();
    AtomicReference<String> xmlRef = new AtomicReference<>();
    AtomicReference<String> respXmlRef = new AtomicReference<>();

    WxPayService proxyService = (WxPayService) Proxy.newProxyInstance(
      WxPayService.class.getClassLoader(),
      new Class[]{WxPayService.class},
      (proxy, method, args) -> {
        switch (method.getName()) {
          case "getConfig":
            return config;
          case "getPayBaseUrl":
            return "https://api.mch.weixin.qq.com";
          case "post":
            urlRef.set((String) args[0]);
            xmlRef.set((String) args[1]);
            return respXmlRef.get();
          default:
            throw new UnsupportedOperationException("Unexpected method: " + method.getName());
        }
      });

    EntPayServiceImpl entPayService = new EntPayServiceImpl(proxyService);

    // 1. 向员工付款（90278）：普通消息不传 approvalType/approvalNumber/agentId/reUserName，不应抛 NPE
    EntWxEmpPayRequest empReq = EntWxEmpPayRequest.newBuilder()
      .partnerTradeNo("100000982017072019616")
      .openid("secret_emp_openid_01")
      .checkName("NO_CHECK")
      .reUserName("敏感员工姓名")
      .amount(10099)
      .description("六月出差报销费用")
      .spbillCreateIp("192.168.10.22")
      .wwMsgType("NORMAL_MSG")
      .actName("产品部门报销")
      .approvalType(null)
      .agentId(null)
      .build();

    respXmlRef.set(buildSignedXml(config.getMchKey(),
      "<return_code><![CDATA[SUCCESS]]></return_code>"
        + "<result_code><![CDATA[SUCCESS]]></result_code>"
        + "<mchid><![CDATA[1900000109]]></mchid>"
        + "<mch_appid><![CDATA[ww_corp_001]]></mch_appid>"
        + "<partner_trade_no><![CDATA[100000982017072019616]]></partner_trade_no>"
        + "<payment_no><![CDATA[1000018301201505190181489473]]></payment_no>"
        + "<payment_time><![CDATA[2025-05-20 12:00:00]]></payment_time>"));

    EntPayResult empRes = entPayService.toEmpPay(empReq);
    assertEquals(urlRef.get(), "https://api.mch.weixin.qq.com/mmpaymkttransfers/promotion/paywwsptrans2pocket");
    assertTrue(xmlRef.get().contains("<workwx_sign>"));
    assertTrue(xmlRef.get().contains("<sign>"));
    assertEquals(empRes.getPaymentNo(), "1000018301201505190181489473");

    String empReqText = empReq.toString();
    assertFalse(empReqText.contains("secret_emp_openid_01"));
    assertFalse(empReqText.contains("敏感员工姓名"));
    assertFalse(empReqText.contains("192.168.10.22"));
    assertFalse(empReqText.contains(empReq.getWorkWxSign()));

    // 2. 发放企业红包（90275）
    EntPayRedpackRequest hbReq = EntPayRedpackRequest.newBuilder()
      .mchBillNo("1900000109202612310000000001")
      .wxAppId("ww_corp_001")
      .agentId("1000002")
      .reOpenid("secret_hb_openid_02")
      .totalAmount(1000)
      .wishing("新年快乐")
      .actName("年终奖")
      .remark("备注")
      .build();

    respXmlRef.set(buildSignedXml(config.getMchKey(),
      "<return_code><![CDATA[SUCCESS]]></return_code>"
        + "<result_code><![CDATA[SUCCESS]]></result_code>"
        + "<mch_billno><![CDATA[1900000109202612310000000001]]></mch_billno>"
        + "<mch_id><![CDATA[1900000109]]></mch_id>"
        + "<wxappid><![CDATA[ww_corp_001]]></wxappid>"
        + "<re_openid><![CDATA[secret_hb_openid_02]]></re_openid>"
        + "<total_amount><![CDATA[1000]]></total_amount>"
        + "<send_listid><![CDATA[235785324578098]]></send_listid>"
        + "<sender_name><![CDATA[XX活动]]></sender_name>"));

    EntPayRedpackResult hbRes = entPayService.sendEnterpriseRedpack(hbReq);
    assertEquals(urlRef.get(), "https://api.mch.weixin.qq.com/mmpaymkttransfers/sendworkwxredpack");
    assertNotNull(hbReq.getWorkWxSign());
    assertEquals(hbRes.getSendListId(), "235785324578098");
    assertFalse(hbReq.toString().contains("secret_hb_openid_02"));
    assertFalse(hbReq.toString().contains(hbReq.getWorkWxSign()));
    assertFalse(hbRes.toString().contains("secret_hb_openid_02"));
  }

  private static String buildSignedXml(String mchKey, String innerXml) {
    String rawXml = "<xml>" + innerXml + "</xml>";
    BaseWxPayResult parsed = BaseWxPayResult.fromXML(rawXml, EntPayResult.class);
    String sign = SignUtils.createSign(parsed.toMap(), WxPayConstants.SignType.MD5, mchKey, null);
    return "<xml>" + innerXml + "<sign><![CDATA[" + sign + "]]></sign></xml>";
  }
}
