package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.ecommerce.FinishOrderRequest;
import com.github.binarywang.wxpay.bean.ecommerce.FundBillRequest;
import com.github.binarywang.wxpay.bean.ecommerce.FundBillResult;
import com.github.binarywang.wxpay.bean.ecommerce.ProfitSharingResult;
import com.github.binarywang.wxpay.bean.ecommerce.SubsidiesCancelRequest;
import com.github.binarywang.wxpay.bean.ecommerce.SubsidiesCancelResult;
import com.github.binarywang.wxpay.bean.ecommerce.enums.FundBillTypeEnum;
import com.github.binarywang.wxpay.bean.mipay.MedInsOrdersRequest;
import com.github.binarywang.wxpay.bean.mipay.MedInsOrdersResult;
import com.github.binarywang.wxpay.bean.mipay.MedInsRefundNotifyRequest;
import com.github.binarywang.wxpay.bean.request.CombineCloseRequest;
import com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest;
import com.github.binarywang.wxpay.bean.request.WxPayOrderCloseV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayPartnerOrderCloseV3Request;
import com.github.binarywang.wxpay.bean.result.CombineTransactionsResult;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.EcommerceService;
import com.github.binarywang.wxpay.service.MiPayService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import org.apache.http.Header;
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
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 收付通补差分账/二级商户账单（#21~#23）、合单H5/Native及关单（#24~#28）与医保支付（#29~#32）离线审计单测.
 */
public class EcommercePayCombineAndMiPayV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_SUBC_001";

  @Test
  public void shouldHandleEcommerceBillCombineCloseAndMiPaySafely() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();

    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> serialRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    WxPayService service = createStubService(wechatPayPair, uriRef, serialRef, bodyRef, respJsonRef);

    // #21/#22 收付通分账解冻与取消补差
    EcommerceService ecService = service.getEcommerceService();
    respJsonRef.set("{\"order_id\":\"EC_FIN_1\"}");
    ProfitSharingResult finRes = ecService.finishOrder(FinishOrderRequest.builder()
      .subMchid("1900000109").transactionId("42000001").outOrderNo("EC_FIN_1").description("解冻剩余资金").build());
    assertEquals(finRes.getOrderId(), "EC_FIN_1");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/finish-order");

    respJsonRef.set("{\"result\":\"SUCCESS\"}");
    SubsidiesCancelResult cancelRes = ecService.subsidiesCancel(new SubsidiesCancelRequest());
    assertEquals(cancelRes.getResult(), "SUCCESS");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/subsidies/cancel");

    // #23 二级商户资金账单：tar_type 为空不拼 =null，值经 URL 编码
    FundBillRequest billReq = FundBillRequest.builder()
      .billDate("2026-12-30")
      .accountType("BASIC")
      .algorithm("AEAD_AES_256_GCM")
      .build();
    respJsonRef.set("{\"download_bill_count\":1}");
    FundBillResult billRes = ecService.applyFundBill(FundBillTypeEnum.SUB_FUND_FLOW_BILL, billReq);
    assertEquals(billRes.getDownloadBillCount(), Integer.valueOf(1));
    assertTrue(uriRef.get().startsWith("https://api.mch.weixin.qq.com/v3/ecommerce/bill/fundflowbill?"));
    assertFalse(uriRef.get().contains("tar_type"));
    assertTrue(uriRef.get().contains("bill_date=2026-12-30"));

    // #24~#28 H5/Native 合单与三类关单：副本补全默认商户号/应用ID，不篡改原始请求
    CombineTransactionsRequest combineReq = new CombineTransactionsRequest();
    combineReq.setCombineOutTradeNo("COMB_H5_001");
    respJsonRef.set("{\"h5_url\":\"https://wx.tenpay.com/h5\"}");
    CombineTransactionsResult h5Res = service.combine(TradeTypeEnum.H5, combineReq);
    assertEquals(h5Res.getH5Url(), "https://wx.tenpay.com/h5");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/combine-transactions/h5");
    assertNull(combineReq.getCombineAppid());
    assertNull(combineReq.getCombineMchid());

    respJsonRef.set("{\"code_url\":\"weixin://wxpay/combine\"}");
    CombineTransactionsResult nativeRes = service.combine(TradeTypeEnum.NATIVE, combineReq);
    assertEquals(nativeRes.getCodeUrl(), "weixin://wxpay/combine");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/combine-transactions/native");

    respJsonRef.set("{}");
    WxPayOrderCloseV3Request directCloseReq = new WxPayOrderCloseV3Request();
    directCloseReq.setOutTradeNo("ORD 001");
    service.closeOrderV3(directCloseReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/pay/transactions/out-trade-no/ORD%20001/close");
    assertNull(directCloseReq.getMchid());

    WxPayPartnerOrderCloseV3Request partnerCloseReq = new WxPayPartnerOrderCloseV3Request();
    partnerCloseReq.setOutTradeNo("PORD 001");
    service.closePartnerOrderV3(partnerCloseReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/pay/partner/transactions/out-trade-no/PORD%20001/close");
    assertNull(partnerCloseReq.getSpMchId());
    assertNull(partnerCloseReq.getSubMchId());

    CombineCloseRequest combineCloseReq = new CombineCloseRequest();
    combineCloseReq.setCombineOutTradeNo("COMB 001");
    service.closeCombine(combineCloseReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/combine-transactions/out-trade-no/COMB%20001/close");

    // #29~#32 医保支付：副本加密不篡改原请求、直连不拼 sub_mchid=null、路径防穿越、全面脱敏
    MiPayService miPayService = service.getMiPayService();
    MedInsOrdersRequest.PersonIdentification payer = MedInsOrdersRequest.PersonIdentification.builder()
      .name("周医保患者")
      .idDigest("digest_payer_secret")
      .build();
    MedInsOrdersRequest.PersonIdentification relative = MedInsOrdersRequest.PersonIdentification.builder()
      .name("周医保亲属")
      .idDigest("digest_relative_secret")
      .build();
    MedInsOrdersRequest medReq = MedInsOrdersRequest.newBuilder()
      .openid("secret_med_openid")
      .subOpenid("secret_med_sub_openid")
      .geoLocation("113.93,22.53")
      .payer(payer)
      .relative(relative)
      .payForRelatives(true)
      .outTradeNo("MED_OUT_001")
      .build();

    respJsonRef.set("{\"mix_trade_no\":\"MIX_001\",\"openid\":\"secret_med_openid\","
      + "\"sub_openid\":\"secret_med_sub_openid\",\"geo_location\":\"113.93,22.53\"}");
    MedInsOrdersResult medRes = miPayService.medInsOrders(medReq);
    assertEquals(medRes.getMixTradeNo(), "MIX_001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/med-ins/orders");
    assertEquals(serialRef.get(), PUBLIC_KEY_ID);

    JsonObject sentMed = GSON.fromJson(bodyRef.get(), JsonObject.class);
    assertEquals(RsaCryptoUtil.decryptOAEP(
      sentMed.getAsJsonObject("payer").get("name").getAsString(), wechatPayPair.getPrivate()), "周医保患者");
    assertEquals(RsaCryptoUtil.decryptOAEP(
      sentMed.getAsJsonObject("relative").get("id_digest").getAsString(), wechatPayPair.getPrivate()), "digest_relative_secret");
    // 原请求未被修改
    assertEquals(medReq.getPayer().getName(), "周医保患者");
    assertEquals(medReq.getRelative().getIdDigest(), "digest_relative_secret");
    // 请求与结果 Bean 脱敏
    String medReqStr = medReq.toString();
    assertFalse(medReqStr.contains("周医保患者"));
    assertFalse(medReqStr.contains("digest_payer_secret"));
    assertFalse(medReqStr.contains("周医保亲属"));
    assertFalse(medReqStr.contains("secret_med_openid"));
    assertFalse(medReqStr.contains("secret_med_sub_openid"));
    assertFalse(medReqStr.contains("113.93,22.53"));
    assertFalse(payer.toString().contains("周医保患者"));
    assertFalse(medRes.toString().contains("secret_med_openid"));
    assertFalse(medRes.toString().contains("secret_med_sub_openid"));
    assertFalse(medRes.toString().contains("113.93,22.53"));

    // 直连模式 subMchid=null 不拼接 ?sub_mchid=null；服务商模式编码拼接
    miPayService.getMedInsOrderByMixTradeNo("MIX 001", null);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/med-ins/orders/mix-trade-no/MIX%20001");
    miPayService.getMedInsOrderByOutTradeNo("OUT 001", "1900000109");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/med-ins/orders/out-trade-no/OUT%20001?sub_mchid=1900000109");

    miPayService.medInsRefundNotify(new MedInsRefundNotifyRequest(), "MIX+001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/med-ins/refunds/notify?mix_trade_no=MIX%2B001");

    // 路径穿越与空参拦截
    for (String bad : new String[]{null, "", "  ", ".", "..", "a/b"}) {
      try {
        miPayService.getMedInsOrderByMixTradeNo(bad, null);
        fail("非法 mixTradeNo 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("mixTradeNo"));
      }
      try {
        miPayService.getMedInsOrderByOutTradeNo(bad, null);
        fail("非法 outTradeNo 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("outTradeNo"));
      }
    }
    try {
      ecService.finishOrder(null);
      fail("finishOrder null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      ecService.subsidiesCancel(null);
      fail("subsidiesCancel null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }

    // 日志 URL 脱敏校验
    java.lang.reflect.Method isSensitiveV3Url = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("isSensitiveV3Url", String.class);
    isSensitiveV3Url.setAccessible(true);
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/med-ins/orders"));
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/ecommerce/bill/fundflowbill?bill_date=2026-12-30"));
    java.lang.reflect.Method logUrl = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("logUrl", String.class);
    logUrl.setAccessible(true);
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/med-ins/orders"), "[med-ins]");
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/ecommerce/bill/fundflowbill?bill_date=2026-12-30"), "[ecommerce-fundflowbill]");

    // P2-4: 医保下单请求（含内部类）与响应可 Java 序列化往返
    assertTrue(medReq instanceof java.io.Serializable);
    assertTrue(medReq.getPayer() instanceof java.io.Serializable);
    medReq.setCashAddDetail(java.util.Collections.singletonList(new MedInsOrdersRequest.CashAddEntity()));
    medReq.setCashReduceDetail(java.util.Collections.singletonList(new MedInsOrdersRequest.CashReduceEntity()));
    assertTrue(medReq.getCashAddDetail().get(0) instanceof java.io.Serializable);
    assertTrue(medReq.getCashReduceDetail().get(0) instanceof java.io.Serializable);
    assertTrue(medRes instanceof java.io.Serializable);
    ByteArrayOutputStream serOut = new ByteArrayOutputStream();
    try (java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(serOut)) {
      oos.writeObject(medReq);
      oos.writeObject(medRes);
    }
    try (java.io.ObjectInputStream ois = new java.io.ObjectInputStream(
      new java.io.ByteArrayInputStream(serOut.toByteArray()))) {
      MedInsOrdersRequest decodedReq = (MedInsOrdersRequest) ois.readObject();
      MedInsOrdersResult decodedRes = (MedInsOrdersResult) ois.readObject();
      assertEquals(decodedReq.getPayer().getName(), "周医保患者");
      assertEquals(decodedRes.getMixTradeNo(), "MIX_001");
    }
  }

  private static WxPayService createStubService(KeyPair wechatPayPair,
                                                AtomicReference<String> uriRef,
                                                AtomicReference<String> serialRef,
                                                AtomicReference<String> bodyRef,
                                                AtomicReference<String> respJsonRef) {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setAppId("wx_default_app");
    config.setMchId("1900000109");
    config.setSubMchId("1900000110");
    config.setPublicKeyId(PUBLIC_KEY_ID);
    config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        uriRef.set(request.getRequestLine().getUri());
        Header serial = request.getFirstHeader("Wechatpay-Serial");
        serialRef.set(serial == null ? null : serial.getValue());
        if (request instanceof HttpEntityEnclosingRequest) {
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          ((HttpEntityEnclosingRequest) request).getEntity().writeTo(baos);
          bodyRef.set(new String(baos.toByteArray(), StandardCharsets.UTF_8));
        }
        BasicHttpResponse resp = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
        resp.setEntity(new StringEntity(respJsonRef.get() == null ? "{}" : respJsonRef.get(), ContentType.APPLICATION_JSON));
        return new CloseableResponse(resp);
      }

      @Override
      public void close() {
      }

      @Override
      public org.apache.http.params.HttpParams getParams() {
        return null;
      }

      @Override
      public org.apache.http.conn.ClientConnectionManager getConnectionManager() {
        return null;
      }
    });
    service.setConfig(config);
    return service;
  }

  private static class CloseableResponse extends BasicHttpResponse implements CloseableHttpResponse {
    CloseableResponse(BasicHttpResponse delegate) {
      super(delegate.getStatusLine());
      setEntity(delegate.getEntity());
    }

    @Override
    public void close() {
    }
  }
}
