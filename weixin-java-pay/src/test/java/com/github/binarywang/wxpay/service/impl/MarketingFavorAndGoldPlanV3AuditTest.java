package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.goldplan.GoldPlanResult;
import com.github.binarywang.wxpay.bean.marketing.FavorCallbacksGetResult;
import com.github.binarywang.wxpay.bean.marketing.FavorCallbacksSaveRequest;
import com.github.binarywang.wxpay.bean.marketing.FavorCallbacksSaveResult;
import com.github.binarywang.wxpay.bean.marketing.FavorCouponsCreateRequest;
import com.github.binarywang.wxpay.bean.marketing.FavorCouponsCreateResult;
import com.github.binarywang.wxpay.bean.marketing.FavorCouponsGetResult;
import com.github.binarywang.wxpay.bean.marketing.FavorCouponsQueryRequest;
import com.github.binarywang.wxpay.bean.marketing.FavorCouponsQueryResult;
import com.github.binarywang.wxpay.bean.marketing.FavorStocksCreateRequest;
import com.github.binarywang.wxpay.bean.marketing.FavorStocksCreateResult;
import com.github.binarywang.wxpay.bean.marketing.FavorStocksFlowGetResult;
import com.github.binarywang.wxpay.bean.marketing.FavorStocksGetResult;
import com.github.binarywang.wxpay.bean.marketing.FavorStocksItemsGetResult;
import com.github.binarywang.wxpay.bean.marketing.FavorStocksMerchantsGetResult;
import com.github.binarywang.wxpay.bean.marketing.FavorStocksQueryRequest;
import com.github.binarywang.wxpay.bean.marketing.FavorStocksQueryResult;
import com.github.binarywang.wxpay.bean.marketing.FavorStocksSetRequest;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.GoldPlanService;
import com.github.binarywang.wxpay.service.MarketingFavorService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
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
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 营销产品代金券（#33~#47）与点金计划（#48~#52）V3 契约、新增字段、路径与参数安全离线单测.
 */
public class MarketingFavorAndGoldPlanV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_MKT_001";

  @Test
  public void shouldHandleMarketingFavorAndGoldPlanApisSafely() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();

    AtomicReference<String> methodRef = new AtomicReference<>();
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> serialRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    // 先测试未配置 verifier 时调用代金券写接口不触发 NPE
    WxPayService noVerifierService = createStubService(null, methodRef, uriRef, serialRef, bodyRef, respJsonRef);
    respJsonRef.set("{\"stock_id\":\"STK_001\"}");
    FavorStocksCreateResult noCertStock = noVerifierService.getMarketingFavorService()
      .createFavorStocksV3(new FavorStocksCreateRequest());
    assertEquals(noCertStock.getStockId(), "STK_001");

    // 配置 verifier 后的常规完整流程
    WxPayService service = createStubService(wechatPayPair, methodRef, uriRef, serialRef, bodyRef, respJsonRef);
    MarketingFavorService favorService = service.getMarketingFavorService();

    // #33 查询用户券与脱敏
    FavorCouponsQueryRequest queryCouponsReq = FavorCouponsQueryRequest.builder()
      .openid("secret_favor_openid").appid("wx123").stockId("STK 01").offset(null).limit(null).build();
    assertFalse(queryCouponsReq.toString().contains("secret_favor_openid"));
    respJsonRef.set("{\"total_count\":1,\"data\":[{\"coupon_id\":\"CPN001\",\"available_balance\":500,"
      + "\"business_type\":\"MULTIUSE\",\"discount_msg\":{\"discount_amount_max\":1000,\"discount_percent\":80,\"transaction_minimum\":2000}}]}");
    FavorCouponsQueryResult couponsQueryRes = favorService.queryFavorCouponsV3(queryCouponsReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/users/secret_favor_openid/coupons?appid=wx123&stock_id=STK+01");
    assertEquals(couponsQueryRes.getData().get(0).getAvailableBalance(), Long.valueOf(500L));
    assertEquals(couponsQueryRes.getData().get(0).getBusinessType(), "MULTIUSE");
    assertEquals(couponsQueryRes.getData().get(0).getDiscountMsg().getDiscountPercent(), Long.valueOf(80L));

    // #34/#35 查询券详情与发放券
    respJsonRef.set("{\"coupon_id\":\"CPN 01\",\"available_balance\":300,\"business_type\":\"MULTIUSE\","
      + "\"discount_msg\":{\"discount_amount_max\":800,\"discount_percent\":85}}");
    FavorCouponsGetResult couponDetail = favorService.getFavorCouponsV3("CPN 01", "wx123", "secret_openid");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/users/secret_openid/coupons/CPN%2001?appid=wx123");
    assertEquals(couponDetail.getAvailableBalance(), Long.valueOf(300L));
    assertEquals(couponDetail.getDiscountMsg().getDiscountAmountMax(), Long.valueOf(800L));

    respJsonRef.set("{\"coupon_id\":\"CPN_NEW_1\"}");
    FavorCouponsCreateResult sendRes = favorService.createFavorCouponsV3("user_1", new FavorCouponsCreateRequest());
    assertEquals(sendRes.getCouponId(), "CPN_NEW_1");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/users/user_1/coupons");

    // #36~#45 批次查询（新增字段 + 不拼 null）、可用商户/单品、核销/退款流水、暂停/重启/激活
    FavorStocksQueryRequest stockQueryReq = new FavorStocksQueryRequest();
    stockQueryReq.setStockCreatorMchid("1900000109");
    respJsonRef.set("{\"total_count\":1}");
    FavorStocksQueryResult stockQueryRes = favorService.queryFavorStocksV3(stockQueryReq);
    assertEquals(stockQueryRes.getTotalCount(), Long.valueOf(1L));
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/stocks?stock_creator_mchid=1900000109");
    assertFalse(uriRef.get().contains("=null"));

    respJsonRef.set("{\"stock_id\":\"STK01\",\"card_id\":\"CARD_01\",\"business_type\":\"MULTIUSE\","
      + "\"available_industry_list\":[\"CATERING\"],"
      + "\"available_region_list\":[{\"type\":\"CITY\",\"country\":\"CN\",\"province\":\"440000\",\"city\":\"440300\"}],"
      + "\"stock_use_rule\":{\"fixed_discount_coupon\":{\"discount_amount_max\":1500,\"discount_percent\":75,\"transaction_minimum\":3000}}}");
    FavorStocksGetResult stockDetail = favorService.getFavorStocksV3("STK01", "1900000109");
    assertEquals(stockDetail.getCardId(), "CARD_01");
    assertEquals(stockDetail.getBusinessType(), "MULTIUSE");
    assertEquals(stockDetail.getAvailableIndustryList().get(0), "CATERING");
    assertEquals(stockDetail.getAvailableRegionList().get(0).getCity(), "440300");
    assertEquals(stockDetail.getStockUseRule().getFixedDiscountCoupon().getDiscountPercent(), Long.valueOf(75L));

    respJsonRef.set("{\"total_count\":0}");
    FavorStocksMerchantsGetResult merchantsRes = favorService.getFavorStocksMerchantsV3("STK01", "1900000109", null, null);
    assertEquals(merchantsRes.getTotalCount(), Integer.valueOf(0));
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/stocks/STK01/merchants?stock_creator_mchid=1900000109");

    FavorStocksItemsGetResult itemsRes = favorService.getFavorStocksItemsV3("STK01", "1900000109", 0, 10);
    assertNotNull(itemsRes);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/stocks/STK01/items?stock_creator_mchid=1900000109&offset=0&limit=10");

    respJsonRef.set("{\"url\":\"https://api.mch.weixin.qq.com/v3/billdownload/file?token=flow\"}");
    FavorStocksFlowGetResult useFlow = favorService.getFavorStocksUseFlowV3("STK01");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/stocks/STK01/use-flow");
    assertNotNull(useFlow.getUrl());
    favorService.getFavorStocksRefundFlowV3("STK01");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/stocks/STK01/refund-flow");

    FavorStocksSetRequest setReq = new FavorStocksSetRequest();
    setReq.setStockCreatorMchid("1900000109");
    favorService.startFavorStocksV3("STK01", setReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/stocks/STK01/start");
    favorService.pauseFavorStocksV3("STK01", setReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/stocks/STK01/pause");
    favorService.restartFavorStocksV3("STK01", setReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/stocks/STK01/restart");

    // #46/#47 查询与设置代金券消息通知地址（新增 getFavorCallbacksV3 与 appid 字段、保留 3 参构造兼容）
    respJsonRef.set("{\"mchid\":\"1900000109\",\"notify_url\":\"https://example.com/cb\",\"appid\":\"wx123\"}");
    FavorCallbacksGetResult cbGet = favorService.getFavorCallbacksV3("1900000109", null);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/callbacks?mchid=1900000109");
    assertEquals(cbGet.getNotifyUrl(), "https://example.com/cb");
    assertEquals(cbGet.getAppid(), "wx123");

    favorService.getFavorCallbacksV3("1900000109", "wx123");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/marketing/favor/callbacks?mchid=1900000109&appid=wx123");

    FavorCallbacksSaveRequest compatReq = new FavorCallbacksSaveRequest("1900000109", "https://example.com/cb", Boolean.TRUE);
    compatReq.setAppid("wx123");
    respJsonRef.set("{\"update_time\":\"2026-12-31T10:00:00+08:00\",\"notify_url\":\"https://example.com/cb\",\"appid\":\"wx123\"}");
    FavorCallbacksSaveResult cbSave = favorService.saveFavorCallbacksV3(compatReq);
    assertEquals(cbSave.getAppid(), "wx123");
    assertEquals(GSON.fromJson(bodyRef.get(), JsonObject.class).get("appid").getAsString(), "wx123");

    // #48~#52 点金计划 5 个接口路由与参数校验
    GoldPlanService goldPlanService = service.getGoldPlanService();
    respJsonRef.set("{\"sub_mchid\":\"1900000209\"}");
    GoldPlanResult gpRes = goldPlanService.openGoldPlan("1900000209", "JSAPI_AND_MINIPROGRAM");
    assertEquals(gpRes.getSubMchId(), "1900000209");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/goldplan/merchants/changegoldplanstatus");

    goldPlanService.closeGoldPlan("1900000209", "JSAPI_AND_MINIPROGRAM");
    goldPlanService.openCustomPage("1900000209");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/goldplan/merchants/changecustompagestatus");

    goldPlanService.setAdvertisingIndustryFilter("1900000209", Collections.singletonList("CATERING"));
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/goldplan/merchants/set-advertising-industry-filter");

    goldPlanService.openAdvertisingShow("1900000209", Collections.singletonList("CATERING"));
    assertEquals(methodRef.get(), "PATCH");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/goldplan/merchants/open-advertising-show");

    goldPlanService.closeAdvertisingShow("1900000209");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/goldplan/merchants/close-advertising-show");

    // 路径防穿越与空参拦截校验
    for (String bad : new String[]{null, "", "  ", ".", "..", "a/b"}) {
      try {
        favorService.getFavorStocksV3(bad, "1900000109");
        fail("非法 stockId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("stockId"));
      }
      try {
        favorService.getFavorCouponsV3("CPN1", "wx123", bad);
        fail("非法 openid 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("openid"));
      }
    }
    try {
      goldPlanService.openGoldPlan("  ", "JSAPI");
      fail("点金计划空白 subMchId 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("subMchId"));
    }

    // 日志 URL 脱敏校验
    java.lang.reflect.Method isSensitiveV3Url = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("isSensitiveV3Url", String.class);
    isSensitiveV3Url.setAccessible(true);
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/marketing/favor/callbacks?mchid=1"));
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/goldplan/merchants/open-advertising-show"));
    java.lang.reflect.Method logUrl = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("logUrl", String.class);
    logUrl.setAccessible(true);
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/marketing/favor/callbacks?mchid=1"), "[marketing-favor]");
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/goldplan/merchants/open-advertising-show"), "[goldplan]");
  }

  private static WxPayService createStubService(KeyPair wechatPayPair,
                                                AtomicReference<String> methodRef,
                                                AtomicReference<String> uriRef,
                                                AtomicReference<String> serialRef,
                                                AtomicReference<String> bodyRef,
                                                AtomicReference<String> respJsonRef) {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    if (wechatPayPair != null) {
      config.setPublicKeyId(PUBLIC_KEY_ID);
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
    }
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        methodRef.set(request.getRequestLine().getMethod());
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
