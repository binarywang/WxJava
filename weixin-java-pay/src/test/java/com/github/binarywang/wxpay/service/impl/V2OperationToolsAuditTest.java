package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.entpay.EntPayBankQueryResult;
import com.github.binarywang.wxpay.bean.entpay.EntPayBankRequest;
import com.github.binarywang.wxpay.bean.entpay.EntPayBankResult;
import com.github.binarywang.wxpay.bean.request.WxH5EntrustRequest;
import com.github.binarywang.wxpay.bean.request.WxMpEntrustRequest;
import com.github.binarywang.wxpay.bean.request.WxPayEntrustRequest;
import com.github.binarywang.wxpay.bean.request.WxPayRedpackQueryRequest;
import com.github.binarywang.wxpay.bean.request.WxPaySendMiniProgramRedpackRequest;
import com.github.binarywang.wxpay.bean.request.WxPaySendRedpackRequest;
import com.github.binarywang.wxpay.bean.request.WxPreWithholdRequest;
import com.github.binarywang.wxpay.bean.request.WxSignQueryRequest;
import com.github.binarywang.wxpay.bean.request.WxTerminatedContractRequest;
import com.github.binarywang.wxpay.bean.request.WxWithholdOrderQueryRequest;
import com.github.binarywang.wxpay.bean.request.WxWithholdRequest;
import com.github.binarywang.wxpay.bean.result.WxH5EntrustResult;
import com.github.binarywang.wxpay.bean.result.WxPayCommonResult;
import com.github.binarywang.wxpay.bean.result.WxPayEntrustResult;
import com.github.binarywang.wxpay.bean.result.WxPayRedpackQueryResult;
import com.github.binarywang.wxpay.bean.result.WxPaySendMiniProgramRedpackResult;
import com.github.binarywang.wxpay.bean.result.WxPaySendRedpackResult;
import com.github.binarywang.wxpay.bean.result.WxSignQueryResult;
import com.github.binarywang.wxpay.bean.result.WxTerminationContractResult;
import com.github.binarywang.wxpay.bean.result.WxWithholdOrderQueryResult;
import com.github.binarywang.wxpay.bean.result.WxWithholdResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.EntPayService;
import com.github.binarywang.wxpay.service.RedpackService;
import com.github.binarywang.wxpay.service.WxEntrustPapService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.testng.annotations.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * V2 运营工具（#74~#88：付款到银行卡、委托代扣、现金/小程序红包）离线审计单测.
 */
public class V2OperationToolsAuditTest {
  private static final String MCH_KEY = "0123456789abcdef0123456789abcdef";

  @Test
  public void shouldHandleEntPayBankWithCopyEncryptionAndMasking() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair keyPair = generator.generateKeyPair();
    String pem = "-----BEGIN PUBLIC KEY-----\n"
      + Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII))
        .encodeToString(keyPair.getPublic().getEncoded())
      + "\n-----END PUBLIC KEY-----\n";

    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> reqBodyRef = new AtomicReference<>();
    AtomicReference<String> respBodyRef = new AtomicReference<>();
    WxPayService service = createStubService(uriRef, reqBodyRef, respBodyRef, pem);
    EntPayService entPayService = service.getEntPayService();

    // #74 付款到银行卡：副本加密不篡改调用方原请求与敏感字段脱敏
    EntPayBankRequest bankReq = EntPayBankRequest.builder()
      .partnerTradeNo("BANK_ORD_01")
      .encBankNo("6222021001123456789")
      .encTrueName("张三丰")
      .bankCode("1001")
      .amount(100)
      .description("测试代付")
      .build();
    assertFalse(bankReq.toString().contains("6222021001123456789"));
    assertFalse(bankReq.toString().contains("张三丰"));

    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS",
      "partner_trade_no", "BANK_ORD_01", "payment_no", "1000018301", "amount", "100", "cmms_amt", "100"));
    EntPayBankResult bankRes = entPayService.payBank(bankReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/mmpaysptrans/pay_bank");
    assertEquals(bankRes.getPaymentNo(), "1000018301");
    assertEquals(bankReq.getEncBankNo(), "6222021001123456789");
    assertEquals(bankReq.getEncTrueName(), "张三丰");
    assertNull(bankReq.getMchId());
    assertNull(bankReq.getSign());
    assertFalse(reqBodyRef.get().contains("6222021001123456789"));
    assertFalse(reqBodyRef.get().contains("张三丰"));

    // #75 查询付款银行卡 + 脱敏
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS",
      "partner_trade_no", "BANK_ORD_01", "payment_no", "1000018301",
      "bank_no_md5", "secret_bank_md5", "true_name_md5", "secret_name_md5",
      "amount", "100", "status", "SUCCESS", "cmms_amt", "100"));
    EntPayBankQueryResult queryRes = entPayService.queryPayBank("BANK_ORD_01");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/mmpaysptrans/query_bank");
    assertEquals(queryRes.getBankNoMd5(), "secret_bank_md5");
    assertFalse(queryRes.toString().contains("secret_bank_md5"));
    assertFalse(queryRes.toString().contains("secret_name_md5"));

    // 空参拒斥
    try {
      entPayService.payBank(null);
      fail("payBank null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      entPayService.queryPayBank(" ");
      fail("queryPayBank 空白单号应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
  }

  @Test
  public void shouldHandleEntrustPapApisPathSafetyAndRedpackMasking() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> reqBodyRef = new AtomicReference<>();
    AtomicReference<String> respBodyRef = new AtomicReference<>();
    WxPayService service = createStubService(uriRef, reqBodyRef, respBodyRef, null);
    WxEntrustPapService papService = service.getWxEntrustPapService();
    RedpackService redpackService = service.getRedpackService();

    // #81 预扣费通知：deduct_duration 新字段 + 四参兼容构造 + 路径编码防穿越
    WxPreWithholdRequest.EstimateAmount estimate = new WxPreWithholdRequest.EstimateAmount();
    estimate.setAmount(100);
    estimate.setCurrency("CNY");
    WxPreWithholdRequest.DeductDuration duration = new WxPreWithholdRequest.DeductDuration();
    duration.setCount(2);
    duration.setUnit("DAY");
    WxPreWithholdRequest preReq = WxPreWithholdRequest.newBuilder()
      .contractId("C 123")
      .mchId("1900000109")
      .appId("wx_v2_test_app")
      .estimateAmount(estimate)
      .deductDuration(duration)
      .build();
    respBodyRef.set("{}");
    papService.preWithhold(preReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/papay/contracts/C%20123/notify");
    assertTrue(reqBodyRef.get().contains("\"deduct_duration\""));
    assertTrue(reqBodyRef.get().contains("\"count\":2"));
    assertFalse(reqBodyRef.get().contains("contract_id"));

    WxPreWithholdRequest compatPreReq = new WxPreWithholdRequest("C_COMPAT", "1900000109", "wx_v2_test_app", estimate);
    assertEquals(compatPreReq.getContractId(), "C_COMPAT");
    assertNull(compatPreReq.getDeductDuration());

    for (String badContractId : new String[]{null, " ", ".", "..", "../etc", "a/b"}) {
      try {
        papService.preWithhold(WxPreWithholdRequest.newBuilder().contractId(badContractId).build());
        fail("非法 contractId 应被拦截: " + badContractId);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("contractId"));
      }
    }

    // #82 支付中签约 + 脱敏
    WxPayEntrustRequest paySignReq = WxPayEntrustRequest.newBuilder()
      .contractMchId("1900000109").contractAppId("wx_v2_test_app").outTradeNo("PSIGN_1")
      .body("会员续费").notifyUrl("https://example.com/paycb").totalFee(100)
      .spbillCreateIp("10.2.3.4").tradeType("JSAPI").openId("secret_entrust_openid")
      .planId("12535").contractCode("CC_01").requestSerial(1001L)
      .contractDisplayAccount("张*三(13800000000)").contractNotifyUrl("https://example.com/signcb")
      .contractOuterId("outer_secret_1").build();
    assertFalse(paySignReq.toString().contains("secret_entrust_openid"));
    assertFalse(paySignReq.toString().contains("张*三(13800000000)"));
    assertFalse(paySignReq.toString().contains("10.2.3.4"));
    assertFalse(paySignReq.toString().contains("outer_secret_1"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS",
      "contract_result_code", "SUCCESS", "prepay_id", "prepay_entrust_1",
      "contract_display_account", "张*三(13800000000)"));
    WxPayEntrustResult paySignRes = papService.paySign(paySignReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/contractorder");
    assertFalse(paySignRes.toString().contains("张*三(13800000000)"));

    // #80 申请扣款 & 服务商扣款 + 脱敏
    WxWithholdRequest withholdReq = WxWithholdRequest.newBuilder()
      .body("自动扣款").outTradeNo("WH_01").totalFee(100).spbillCreateIp("10.9.9.9")
      .notifyUrl("https://example.com/whcb").tradeType("PAP").contractId("C123").build();
    assertFalse(withholdReq.toString().contains("10.9.9.9"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS"));
    WxWithholdResult whRes = papService.withhold(withholdReq);
    assertNotNull(whRes);
    assertFalse(whRes.toString().contains("WxWithholdResult(super="));
    assertFalse(whRes.toString().startsWith("{"));
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/pappayapply");
    WxPayCommonResult whPartnerRes = papService.withholdPartner(withholdReq);
    assertNotNull(whPartnerRes);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/partner/pappayapply");

    // #83 查询签约关系 + 脱敏
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS",
      "contract_id", "C123", "openid", "secret_sign_query_openid",
      "contract_display_account", "李*四(18800000000)"));
    WxSignQueryResult signQueryRes = papService.querySign(
      WxSignQueryRequest.newBuilder().contractId("C123").version("1.0").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/papay/querycontract");
    assertFalse(signQueryRes.toString().contains("secret_sign_query_openid"));
    assertFalse(signQueryRes.toString().contains("李*四(18800000000)"));

    // #79 申请解约
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS", "contract_id", "C123"));
    WxTerminationContractResult termRes = papService.terminationContract(
      WxTerminatedContractRequest.newBuilder().contractId("C123")
        .contractTerminationRemark("用户解约").version("1.0").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/papay/deletecontract");
    assertEquals(termRes.getContractId(), "C123");

    // #85 查询代扣订单 + 脱敏
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS",
      "openid", "secret_wh_query_openid", "bank_type", "CCB_SECRET_BANK", "trade_state", "SUCCESS"));
    WxWithholdOrderQueryResult whQueryRes = papService.papOrderQuery(
      WxWithholdOrderQueryRequest.newBuilder().outTradeNo("WH_01").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/paporderquery");
    assertFalse(whQueryRes.toString().contains("secret_wh_query_openid"));
    assertFalse(whQueryRes.toString().contains("CCB_SECRET_BANK"));

    // 公众号/H5 纯签约 Bean 脱敏
    WxMpEntrustRequest mpReq = WxMpEntrustRequest.newBuilder()
      .planId("1").contractCode("C1").requestSerial(1L).contractDisplayAccount("王*五(13900000000)")
      .notifyUrl("https://example.com/cb").version("1.0").timestamp("1700000000")
      .outerId("mp_outer_secret").build();
    assertFalse(mpReq.toString().contains("王*五(13900000000)"));
    assertFalse(mpReq.toString().contains("mp_outer_secret"));

    WxH5EntrustRequest h5Req = WxH5EntrustRequest.newBuilder()
      .planId("1").contractCode("C1").requestSerial(1L).contractDisplayAccount("赵*六(13600000000)")
      .notifyUrl("https://example.com/cb").version("1.0").timestamp("1700000000")
      .clientIp("10.8.8.8").outerId("h5_outer_secret").build();
    assertFalse(h5Req.toString().contains("赵*六(13600000000)"));
    assertFalse(h5Req.toString().contains("10.8.8.8"));
    assertFalse(h5Req.toString().contains("h5_outer_secret"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.HMAC_SHA256,
      "return_code", "SUCCESS", "result_code", "SUCCESS", "redirect_url", "https://wx.tenpay.com/h5"));
    WxH5EntrustResult h5Res = papService.h5Sign(h5Req);
    assertEquals(h5Res.getRedirectUrl(), "https://wx.tenpay.com/h5");

    // #86 小程序红包 + 脱敏
    WxPaySendMiniProgramRedpackRequest miniHbReq = WxPaySendMiniProgramRedpackRequest.builder()
      .mchBillNo("HB_MINI_01").sendName("商户").reOpenid("secret_mini_hb_openid")
      .totalAmount(100).totalNum(1).wishing("恭喜发财").actName("活动").remark("备注").build();
    assertFalse(miniHbReq.toString().contains("secret_mini_hb_openid"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS",
      "mch_billno", "HB_MINI_01", "re_openid", "secret_mini_hb_openid", "total_amount", "100"));
    WxPaySendMiniProgramRedpackResult miniHbRes = redpackService.sendMiniProgramRedpack(miniHbReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/mmpaymkttransfers/sendminiprogramhb");
    assertFalse(miniHbRes.toString().contains("secret_mini_hb_openid"));

    // #88 现金红包 + 脱敏
    WxPaySendRedpackRequest hbReq = WxPaySendRedpackRequest.newBuilder()
      .mchBillNo("HB_01").sendName("商户").reOpenid("secret_hb_openid")
      .totalAmount(100).totalNum(1).wishing("祝好").clientIp("10.7.7.7")
      .actName("春节").remark("备注").riskInfo("mobile=13800001111").build();
    assertFalse(hbReq.toString().contains("secret_hb_openid"));
    assertFalse(hbReq.toString().contains("10.7.7.7"));
    assertFalse(hbReq.toString().contains("13800001111"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS",
      "mch_billno", "HB_01", "re_openid", "secret_hb_openid", "send_listid", "HB_LIST_1"));
    WxPaySendRedpackResult hbRes = redpackService.sendRedpack(hbReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/mmpaymkttransfers/sendredpack");
    assertFalse(hbRes.toString().contains("secret_hb_openid"));

    // #87 查询红包记录 + 脱敏
    respBodyRef.set("<xml><return_code>SUCCESS</return_code><result_code>SUCCESS</result_code>"
      + "<mch_billno>HB_01</mch_billno><hblist><hbinfo><openid>secret_hb_receiver_openid</openid>"
      + "<amount>100</amount><rcv_time>2026-12-30 12:00:00</rcv_time></hbinfo></hblist></xml>");
    WxPayRedpackQueryResult hbQueryRes = redpackService.queryRedpack("HB_01");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/mmpaymkttransfers/gethbinfo");
    assertFalse(hbQueryRes.toString().contains("secret_hb_receiver_openid"));
    assertFalse(hbQueryRes.getRedpackList().get(0).toString().contains("secret_hb_receiver_openid"));

    // 空参拒斥 & 日志敏感路径覆盖检查
    try {
      papService.preWithhold(null);
      fail("preWithhold null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      redpackService.sendRedpack(null);
      fail("sendRedpack null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      redpackService.queryRedpack(" ");
      fail("queryRedpack 空白单号应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }

    // P2-2: EntPayServiceImpl 其余入参空指针前置校验
    EntPayServiceImpl directEntPay = new EntPayServiceImpl(service);
    try {
      directEntPay.queryEntPay((com.github.binarywang.wxpay.bean.entpay.EntPayQueryRequest) null);
      fail("queryEntPay(request=null) 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      directEntPay.sendEnterpriseRedpack(null);
      fail("sendEnterpriseRedpack(null) 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      directEntPay.queryEnterpriseRedpack(null);
      fail("queryEnterpriseRedpack(null) 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      directEntPay.toEmpPay(null);
      fail("toEmpPay(null) 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }

    // P1: 验证通过真实 Apache/HttpComponents/Jodd 3 参 post 调用运营工具敏感接口在 ifSaveApiData=true 时不保存 wxApiData
    com.sun.net.httpserver.HttpServer opServer = com.sun.net.httpserver.HttpServer.create(
      new java.net.InetSocketAddress("127.0.0.1", 0), 0);
    String opOkXml = signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS",
      "mch_billno", "HB_01", "re_openid", "secret_hb_3arg_openid", "send_listid", "HB_LIST_3ARG");
    opServer.createContext("/", exchange -> {
      byte[] bytes = opOkXml.getBytes(StandardCharsets.UTF_8);
      exchange.sendResponseHeaders(200, bytes.length);
      try (java.io.OutputStream os = exchange.getResponseBody()) {
        os.write(bytes);
      }
    });
    opServer.start();
    try {
      String opBaseUrl = "http://127.0.0.1:" + opServer.getAddress().getPort();
      WxPayServiceApacheHttpImpl realApache = new WxPayServiceApacheHttpImpl();
      WxPayConfig opConfig = new WxPayConfig();
      opConfig.setAppId("wx_v2_test_app");
      opConfig.setMchId("1900000109");
      opConfig.setMchKey(MCH_KEY);
      opConfig.setIfSaveApiData(true);
      realApache.setConfig(opConfig);
      realApache.wxApiData.set(new com.github.binarywang.wxpay.bean.WxPayApiData("old", "old", "old", null));
      realApache.post(opBaseUrl + "/mmpaymkttransfers/sendredpack", "<xml><re_openid>secret</re_openid></xml>", false);
      assertNull(realApache.getWxApiData());
    } finally {
      opServer.stop(0);
    }

    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/mmpaysptrans/pay_bank"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/mmpaysptrans/query_bank"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/mmpaymkttransfers/sendredpack"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/mmpaymkttransfers/sendminiprogramhb"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/mmpaymkttransfers/gethbinfo"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/papay/deletecontract"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/papay/querycontract"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/pay/contractorder"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/pay/pappayapply"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/pay/paporderquery"));

    Method isSensitiveV3 = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("isSensitiveV3Url", String.class);
    isSensitiveV3.setAccessible(true);
    assertTrue((Boolean) isSensitiveV3.invoke(null, "https://api.mch.weixin.qq.com/v3/papay/contracts/C1/notify"));
  }

  private static String signedXml(String signType, String... kv) {
    Map<String, String> params = new LinkedHashMap<>();
    for (int i = 0; i < kv.length; i += 2) {
      params.put(kv[i], kv[i + 1]);
    }
    params.put("sign", SignUtils.createSign(params, signType, MCH_KEY, new String[0]));
    StringBuilder sb = new StringBuilder("<xml>");
    for (Map.Entry<String, String> entry : params.entrySet()) {
      sb.append('<').append(entry.getKey()).append("><![CDATA[")
        .append(entry.getValue()).append("]]></").append(entry.getKey()).append('>');
    }
    sb.append("</xml>");
    return sb.toString();
  }

  private static WxPayService createStubService(final AtomicReference<String> uriRef,
                                            final AtomicReference<String> reqBodyRef,
                                            final AtomicReference<String> respBodyRef,
                                            final String publicKeyPem) {
    WxPayConfig config = new WxPayConfig();
    config.setAppId("wx_v2_test_app");
    config.setMchId("1900000109");
    config.setMchKey(MCH_KEY);

    final CloseableHttpClient v3Client = new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost target, HttpRequest request, HttpContext context) throws IOException {
        uriRef.set(request.getRequestLine().getUri());
        if (request instanceof HttpEntityEnclosingRequest && ((HttpEntityEnclosingRequest) request).getEntity() != null) {
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          ((HttpEntityEnclosingRequest) request).getEntity().writeTo(baos);
          reqBodyRef.set(new String(baos.toByteArray(), StandardCharsets.UTF_8));
        } else {
          reqBodyRef.set(null);
        }
        BasicHttpResponse response = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
        response.setEntity(new StringEntity(respBodyRef.get(), ContentType.APPLICATION_JSON));
        return new MockCloseableHttpResponse(response);
      }

      @Override
      public void close() {
      }

      @Override
      @SuppressWarnings("deprecation")
      public org.apache.http.conn.ClientConnectionManager getConnectionManager() {
        return null;
      }

      @Override
      @SuppressWarnings("deprecation")
      public org.apache.http.params.HttpParams getParams() {
        return null;
      }
    };

    WxPayServiceApacheHttpImpl service = new WxPayServiceApacheHttpImpl() {
      @Override
      protected CloseableHttpClient createApiV3HttpClient() {
        return v3Client;
      }

      @Override
      public String post(String url, String requestStr, boolean useKey) throws WxPayException {
        if ("https://fraud.mch.weixin.qq.com/risk/getpublickey".equals(url)) {
          return "<xml><return_code>SUCCESS</return_code><result_code>SUCCESS</result_code>"
            + "<pub_key><![CDATA[" + publicKeyPem + "]]></pub_key></xml>";
        }
        uriRef.set(url);
        reqBodyRef.set(requestStr);
        return respBodyRef.get();
      }

      @Override
      public String getV2(String url) {
        uriRef.set(url);
        reqBodyRef.set(null);
        return respBodyRef.get();
      }
    };
    service.setConfig(config);
    return service;
  }

  private static final class MockCloseableHttpResponse extends BasicHttpResponse implements CloseableHttpResponse {
    MockCloseableHttpResponse(BasicHttpResponse delegate) {
      super(delegate.getStatusLine());
      setEntity(delegate.getEntity());
    }

    @Override
    public void close() {
    }
  }
}
