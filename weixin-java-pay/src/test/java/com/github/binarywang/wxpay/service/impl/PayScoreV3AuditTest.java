package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.payscore.Device;
import com.github.binarywang.wxpay.bean.payscore.PostPayment;
import com.github.binarywang.wxpay.bean.payscore.RiskFund;
import com.github.binarywang.wxpay.bean.payscore.SyncDetail;
import com.github.binarywang.wxpay.bean.payscore.TimeRange;
import com.github.binarywang.wxpay.bean.payscore.UserAuthorizationStatusNotifyResult;
import com.github.binarywang.wxpay.bean.payscore.WxPartnerPayScoreRequest;
import com.github.binarywang.wxpay.bean.payscore.WxPartnerPayScoreResult;
import com.github.binarywang.wxpay.bean.payscore.WxPartnerUserAuthorizationStatusNotifyResult;
import com.github.binarywang.wxpay.bean.payscore.WxPayScoreRequest;
import com.github.binarywang.wxpay.bean.payscore.WxPayScoreResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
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
import org.apache.http.util.EntityUtils;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 微信支付分（直连与服务商）V3 契约、路径校验、不篡改入参与脱敏单元测试.
 */
public class PayScoreV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();

  @Test
  public void shouldHandleDirectPayScoreOrdersSafelyAndMaskSensitiveBeans() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    WxPayService service = createStubService(uriRef, bodyRef, respJsonRef);

    // #1 创建支付分订单（needUserConfirm 为 null 时不再抛出 NPE，且不篡改原始请求）
    RiskFund riskFund = new RiskFund();
    riskFund.setName("DEPOSIT");
    riskFund.setAmount(5000);
    riskFund.setDescription("押金");
    WxPayScoreRequest createReq = WxPayScoreRequest.builder()
      .outOrderNo("PS_DIRECT_001")
      .serviceIntroduction("租借服务")
      .openid("secret_ps_openid")
      .timeRange(new TimeRange("OnAccept", null, null, null))
      .riskFund(riskFund)
      .device(new Device("DEV_START_001", "DEV_END_001", "MAT_001"))
      .build();
    respJsonRef.set("{\"appid\":\"wx_app_1\",\"mchid\":\"1900000109\",\"out_order_no\":\"PS_DIRECT_001\","
      + "\"service_id\":\"500001\",\"order_id\":\"ORD_001\",\"state\":\"CREATED\","
      + "\"package\":\"pkg_token\",\"openid\":\"secret_ps_openid\"}");

    WxPayScoreResult createRes = service.getPayScoreService().createServiceOrder(createReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/payscore/serviceorder");
    JsonObject createJson = GSON.fromJson(bodyRef.get(), JsonObject.class);
    assertEquals(createJson.get("appid").getAsString(), "wx_app_1");
    assertEquals(createJson.get("service_id").getAsString(), "500001");
    assertEquals(createJson.get("notify_url").getAsString(), "https://example.com/payscore/notify");
    assertNotNull(createRes.getPayScoreSignInfo());
    assertEquals(createReq.getAppid(), null);
    assertEquals(createReq.getServiceId(), null);

    // 脱敏校验：所有支付分敏感 Bean 的 toString 不输出 openid/mchid/deviceId/token
    assertFalse(createReq.toString().contains("secret_ps_openid"));
    assertFalse(createReq.toString().contains("DEV_START_001"));
    assertFalse(createRes.toString().contains("secret_ps_openid"));
    assertFalse(createRes.toString().contains("1900000109"));

    // #2 查询支付分订单（支持 query_id 且不拼接空参数）
    respJsonRef.set("{\"out_order_no\":\"PS_DIRECT_001\",\"state\":\"DONE\",\"total_amount\":100,"
      + "\"apply_permissions_token\":\"secret_perm_tok\",\"authorization_code\":\"secret_auth_code\"}");
    WxPayScoreResult queryRes = service.getPayScoreService().queryServiceOrder(null, "Q_ID_001");
    assertTrue(uriRef.get().startsWith("https://api.mch.weixin.qq.com/v3/payscore/serviceorder?"));
    assertTrue(uriRef.get().contains("query_id=Q_ID_001"));
    assertFalse(uriRef.get().contains("out_order_no="));
    assertFalse(queryRes.toString().contains("secret_perm_tok"));
    assertFalse(queryRes.toString().contains("secret_auth_code"));

    // #3 取消订单（路径编码）
    respJsonRef.set("{\"out_order_no\":\"PS 01\",\"state\":\"REVOKED\"}");
    service.getPayScoreService().cancelServiceOrder("PS 01", "用户取消");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/payscore/serviceorder/PS%2001/cancel");

    // #4/#5/#6 完结/修改金额/同步状态（不篡改调用方 outOrderNo）
    PostPayment payment = new PostPayment();
    payment.setName("服务费");
    payment.setAmount(100);
    payment.setDescription("desc");
    payment.setCount(1);
    WxPayScoreRequest postReq = WxPayScoreRequest.builder()
      .outOrderNo("PS_DIRECT_001")
      .totalAmount(100)
      .reason("价格调整")
      .postPayments(Collections.singletonList(payment))
      .build();
    respJsonRef.set("{\"out_order_no\":\"PS_DIRECT_001\",\"state\":\"DOING\"}");
    service.getPayScoreService().completeServiceOrder(postReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/payscore/serviceorder/PS_DIRECT_001/complete");
    assertFalse(GSON.fromJson(bodyRef.get(), JsonObject.class).has("out_order_no"));
    assertEquals(postReq.getOutOrderNo(), "PS_DIRECT_001");

    service.getPayScoreService().modifyServiceOrder(postReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/payscore/serviceorder/PS_DIRECT_001/modify");
    assertFalse(GSON.fromJson(bodyRef.get(), JsonObject.class).has("out_order_no"));
    assertEquals(postReq.getOutOrderNo(), "PS_DIRECT_001");

    postReq.setType("Order_Paid");
    SyncDetail syncDetail = new SyncDetail();
    syncDetail.setPaidTime("20261231100000");
    postReq.setDetail(syncDetail);
    service.getPayScoreService().syncServiceOrder(postReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/payscore/serviceorder/PS_DIRECT_001/sync");
    assertFalse(GSON.fromJson(bodyRef.get(), JsonObject.class).has("out_order_no"));
    assertEquals(postReq.getOutOrderNo(), "PS_DIRECT_001");

    // 路径穿越拒绝
    for (String bad : new String[]{null, "", "  ", ".", "..", "a/b"}) {
      try {
        service.getPayScoreService().cancelServiceOrder(bad, "reason");
        fail("非法 outOrderNo 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("outOrderNo"));
      }
      try {
        service.getPayScoreService().permissionsQueryByAuthorizationCode(bad);
        fail("非法 authorizationCode 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("authorizationCode"));
      }
    }
  }

  @Test
  public void shouldHandlePartnerPayScoreOrdersSafelyAndMaskLogsAndBeans() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    WxPayService service = createStubService(uriRef, bodyRef, respJsonRef);

    // #18/#19/#20/#21/#22/#23 服务商创建/查询/取消/完结/修改/同步
    WxPartnerPayScoreRequest partnerReq = WxPartnerPayScoreRequest.builder()
      .outOrderNo("PS_PARTNER_001")
      .subMchid("1900000999")
      .subOpenid("secret_partner_sub_openid")
      .serviceIntroduction("充电宝租借")
      .totalAmount(300)
      .reason("修改价格")
      .build();
    respJsonRef.set("{\"out_order_no\":\"PS_PARTNER_001\",\"sub_mchid\":\"1900000999\",\"sub_openid\":\"secret_partner_sub_openid\",\"state\":\"CREATED\"}");
    WxPartnerPayScoreResult partnerRes = service.getPartnerPayScoreService().createServiceOrder(partnerReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/payscore/partner/serviceorder");
    assertFalse(partnerReq.toString().contains("secret_partner_sub_openid"));
    assertFalse(partnerReq.toString().contains("1900000999"));
    assertFalse(partnerRes.toString().contains("secret_partner_sub_openid"));
    assertFalse(partnerRes.toString().contains("1900000999"));
    assertEquals(partnerReq.getAppid(), null);

    service.getPartnerPayScoreService().permissionsQueryByOpenId("500001", "wx_app_1", "1900000999", null, "o_1", null);
    assertFalse(uriRef.get().contains("sub_appid"));
    assertFalse(uriRef.get().contains("sub_openid"));

    service.getPartnerPayScoreService().queryServiceOrder("500001", "1900000999", null, "Q_PARTNER_1");
    assertTrue(uriRef.get().contains("query_id=Q_PARTNER_1"));

    service.getPartnerPayScoreService().cancelServiceOrder("500001", "wx_app_1", "1900000999", "PS 02", "cancel");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/payscore/partner/serviceorder/PS%2002/cancel");

    service.getPartnerPayScoreService().completeServiceOrder(partnerReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/payscore/partner/serviceorder/PS_PARTNER_001/complete");
    assertEquals(partnerReq.getOutOrderNo(), "PS_PARTNER_001");

    service.getPartnerPayScoreService().modifyServiceOrder(partnerReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/payscore/partner/serviceorder/PS_PARTNER_001/modify");
    assertEquals(partnerReq.getOutOrderNo(), "PS_PARTNER_001");

    service.getPartnerPayScoreService().syncServiceOrder(partnerReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/payscore/partner/serviceorder/PS_PARTNER_001/sync");
    assertEquals(partnerReq.getOutOrderNo(), "PS_PARTNER_001");

    try {
      service.getPartnerPayScoreService().cancelServiceOrder("500001", "wx_app_1", "1900000999", "../bad", "cancel");
      fail("非法路径参数应当被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("outOrderNo"));
    }
    try {
      service.getPartnerPayScoreService().applyServiceAccount(null);
      fail("applyServiceAccount null 请求应当被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }

    // 授权回调结果 Bean 脱敏验证
    WxPartnerUserAuthorizationStatusNotifyResult notify = new WxPartnerUserAuthorizationStatusNotifyResult();
    notify.setMchid("1900000109");
    notify.setOpenid("secret_auth_openid");
    notify.setAuthorizationCode("secret_auth_code");
    notify.setSubMchId("1900000999");
    notify.setSubOpenid("secret_auth_sub_openid");
    String notifyStr = notify.toString();
    assertFalse(notifyStr.contains("secret_auth_openid"));
    assertFalse(notifyStr.contains("secret_auth_code"));
    assertFalse(notifyStr.contains("secret_auth_sub_openid"));
    assertFalse(notifyStr.contains("1900000109"));
    assertFalse(notifyStr.contains("1900000999"));
    UserAuthorizationStatusNotifyResult baseNotify = notify;
    assertFalse(baseNotify.toString().contains("secret_auth_openid"));

    // 日志 URL 脱敏校验
    java.lang.reflect.Method isSensitiveV3Url = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("isSensitiveV3Url", String.class);
    isSensitiveV3Url.setAccessible(true);
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/payscore/serviceorder"));
    java.lang.reflect.Method logUrl = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("logUrl", String.class);
    logUrl.setAccessible(true);
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/payscore/partner/serviceorder"), "[payscore]");
  }

  private static WxPayService createStubService(AtomicReference<String> uriRef,
                                                AtomicReference<String> bodyRef,
                                                AtomicReference<String> respJsonRef) {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setAppId("wx_app_1");
    config.setMchId("1900000109");
    config.setMchKey("12345678901234567890123456789012");
    config.setServiceId("500001");
    config.setPayScoreNotifyUrl("https://example.com/payscore/notify");
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        uriRef.set(request.getRequestLine().getUri());
        if (request instanceof HttpEntityEnclosingRequest) {
          bodyRef.set(EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8));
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
