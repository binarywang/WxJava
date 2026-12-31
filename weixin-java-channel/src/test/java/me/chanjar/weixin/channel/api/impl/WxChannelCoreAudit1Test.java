package me.chanjar.weixin.channel.api.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import me.chanjar.weixin.channel.bean.after.AfterSaleDetail;
import me.chanjar.weixin.channel.bean.after.AfterSaleInfo;
import me.chanjar.weixin.channel.bean.after.AfterSaleInfoResponse;
import me.chanjar.weixin.channel.bean.after.AfterSaleVirtualNumberInfo;
import me.chanjar.weixin.channel.bean.after.ReturnInfo;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;
import me.chanjar.weixin.channel.bean.fund.FlowListResponse;
import me.chanjar.weixin.channel.bean.fund.FundsListParam;
import me.chanjar.weixin.channel.bean.lead.component.request.GetLeadInfoByComponentRequest;
import me.chanjar.weixin.channel.bean.lead.component.request.GetLeadsInfoByRequestIdRequest;
import me.chanjar.weixin.channel.bean.lead.component.response.GetLeadsComponentPromoteRecordResponse;
import me.chanjar.weixin.channel.bean.lead.component.response.LeadInfoResponse;
import me.chanjar.weixin.channel.bean.order.OrderInfo;
import me.chanjar.weixin.channel.bean.order.OrderInfoResponse;
import me.chanjar.weixin.channel.bean.product.SkuStockResponse;
import me.chanjar.weixin.channel.bean.token.StableTokenParam;
import me.chanjar.weixin.channel.bean.window.request.GetWindowProductListRequest;
import me.chanjar.weixin.channel.bean.window.request.WindowProductRequest;
import me.chanjar.weixin.channel.bean.window.response.GetWindowProductListResponse;
import me.chanjar.weixin.channel.bean.window.response.GetWindowProductResponse;
import me.chanjar.weixin.channel.config.impl.WxChannelDefaultConfigImpl;
import me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants;
import me.chanjar.weixin.channel.util.JsonUtils;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * 视频号 28 项核心接口深度审计离线单元测试.
 */
public class WxChannelCoreAudit1Test {

  private HttpServer server;
  private volatile String responseBody = "{\"errcode\":0,\"errmsg\":\"ok\"}";
  private volatile String lastRequestLine;
  private volatile String lastRequestBody;
  private String baseHostUrl;

  @BeforeMethod
  public void startServer() throws IOException {
    responseBody = "{\"errcode\":0,\"errmsg\":\"ok\"}";
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      try {
        lastRequestBody = IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8);
        lastRequestLine = exchange.getRequestMethod() + " " + exchange.getRequestURI();
        byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
      } finally {
        exchange.close();
      }
    });
    server.start();
    baseHostUrl = "http://127.0.0.1:" + server.getAddress().getPort();
  }

  @AfterMethod(alwaysRun = true)
  public void stopServer() {
    if (server != null) {
      server.stop(0);
    }
  }

  private WxChannelDefaultConfigImpl buildConfig(String appid, String secret) {
    WxChannelDefaultConfigImpl config = new WxChannelDefaultConfigImpl();
    config.setAppid(appid);
    config.setSecret(secret);
    config.setApiHostUrl(baseHostUrl);
    config.updateAccessToken("offline-channel-token", 7200);
    return config;
  }

  @Test
  public void testTokenClientsConsistencyEncodingAndRedaction() throws Exception {
    StableTokenParam tokenParam = new StableTokenParam("client_credential", "wx_app_1", "sec_val_999", false);
    assertFalse(tokenParam.toString().contains("sec_val_999"));

    // 验证三大 HTTP 实现对 stable_token 均尊重 apiHostUrl 且对普通 token 进行 URL 编码与空白校验
    WxChannelServiceHttpClientImpl httpClientSvc = new WxChannelServiceHttpClientImpl();
    httpClientSvc.setConfig(buildConfig("wx+app", "sec&1=2"));
    this.responseBody = "{\"access_token\":\"tok_1\",\"expires_in\":7200}";
    String rawGet = httpClientSvc.doGetAccessTokenRequest();
    assertTrue(rawGet.contains("tok_1"));
    assertTrue(lastRequestLine.contains("appid=wx%2Bapp"));
    assertTrue(lastRequestLine.contains("secret=sec%261%3D2"));

    String rawStable1 = httpClientSvc.doGetStableAccessTokenRequest(true);
    assertTrue(rawStable1.contains("tok_1"));
    assertEquals(lastRequestLine, "POST /cgi-bin/stable_token");
    assertTrue(lastRequestBody.contains("\"force_refresh\":true"));
    httpClientSvc.getRequestHttpClient().close();

    WxChannelServiceHttpComponentsImpl hcSvc = new WxChannelServiceHttpComponentsImpl();
    hcSvc.setConfig(buildConfig("wx_hc", "sec_hc"));
    assertTrue(hcSvc.doGetStableAccessTokenRequest(false).contains("tok_1"));
    assertEquals(lastRequestLine, "POST /cgi-bin/stable_token");
    hcSvc.getRequestHttpClient().close();

    WxChannelServiceOkHttpImpl okSvc = new WxChannelServiceOkHttpImpl();
    okSvc.setConfig(buildConfig("wx_ok", "sec_ok"));
    assertTrue(okSvc.doGetStableAccessTokenRequest(false).contains("tok_1"));
    assertEquals(lastRequestLine, "POST /cgi-bin/stable_token");

    // 空白 appid/secret 拦截
    WxChannelServiceHttpClientImpl invalidSvc = new WxChannelServiceHttpClientImpl();
    invalidSvc.setConfig(buildConfig(null, "sec"));
    expectThrows(IllegalArgumentException.class, invalidSvc::doGetAccessTokenRequest);
    expectThrows(IllegalArgumentException.class, () -> invalidSvc.doGetStableAccessTokenRequest(false));
    invalidSvc.getRequestHttpClient().close();
  }

  @Test
  public void testWindowProductContractsAndSerialization() throws Exception {
    WindowProductRequest compatReq = new WindowProductRequest("prod_1", "wx1");
    assertEquals(compatReq.getProductId(), "prod_1");
    WindowProductRequest cpsReq = new WindowProductRequest("prod_1", "wx1", true);
    assertTrue(JsonUtils.encode(cpsReq).contains("\"need_cps_product\":true"));

    GetWindowProductListRequest compatListReq = new GetWindowProductListRequest("wx1", 0, 20, 1, null, 1);
    assertEquals(compatListReq.getPageSize(), 20);
    GetWindowProductListRequest cpsListReq = new GetWindowProductListRequest("wx1", 0, 20, 1, null, 1, true);
    assertTrue(JsonUtils.encode(cpsListReq).contains("\"query_cps_product\":true"));

    // 官方标准 JSON Object 形式返回 product 与 cps_products
    String officialJson = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"product\":{\"product_id\":\"p_100\",\"out_product_id\":\"out_100\",\"title\":\"Switch\",\"status\":1},"
      + "\"cps_products\":[{\"product_id\":\"cps_1\",\"out_product_id\":\"out_cps\",\"cps_item_type\":1,\"product_promotion_link\":\"v1=abc\"}]"
      + "}";
    GetWindowProductResponse resp = JsonUtils.decode(officialJson, GetWindowProductResponse.class);
    assertNotNull(resp.getProductDetail());
    assertEquals(resp.getProductDetail().getOutProductId(), "out_100");
    assertNotNull(resp.getProduct());
    assertEquals(resp.getCpsProducts().get(0).getCpsItemType(), Integer.valueOf(1));
    assertEquals(resp.getCpsProducts().get(0).getProductPromotionLink(), "v1=abc");

    // 兼容历史字符串形式 product
    String legacyJson = "{\"errcode\":0,\"errmsg\":\"ok\",\"product\":\"{\\\"product_id\\\":\\\"p_legacy\\\"}\"}";
    GetWindowProductResponse legacyResp = JsonUtils.decode(legacyJson, GetWindowProductResponse.class);
    assertEquals(legacyResp.getProductDetail().getProductId(), "p_legacy");

    // 验证 Serializable 往返
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(resp);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      GetWindowProductResponse restored = (GetWindowProductResponse) ois.readObject();
      assertEquals(restored.getCpsProducts().get(0).getCpsItemType(), Integer.valueOf(1));
    }

    String listJson = "{\"errcode\":0,\"errmsg\":\"ok\",\"products\":[{\"product_id\":\"439000\",\"out_product_id\":\"100234\",\"product_source\":1}]}";
    GetWindowProductListResponse listResp = JsonUtils.decode(listJson, GetWindowProductListResponse.class);
    assertEquals(listResp.getProducts().get(0).getOutProductId(), "100234");
    assertEquals(listResp.getProducts().get(0).getProductSource(), Integer.valueOf(1));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testLeadComponentRedactionNpeFixAndPromoteCloseFlag() throws Exception {
    String promoteJson = "{\"errcode\":0,\"errmsg\":\"ok\",\"continue_flag\":true,"
      + "\"record_data\":[{\"anchor_nickname\":\"主播A\",\"leads_num\":\"64\",\"close_flag\":1}]}";
    GetLeadsComponentPromoteRecordResponse promoteResp =
      JsonUtils.decode(promoteJson, GetLeadsComponentPromoteRecordResponse.class);
    assertEquals(promoteResp.getRecordData().get(0).getCloseFlag(), Integer.valueOf(1));

    // 走 executeWithoutLog + 嵌套字符串解析 + NPE 防护 + PII 脱敏
    BaseWxChannelServiceImpl<?, ?> mockService = mock(BaseWxChannelServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    String leadJson = "{\"errcode\":0,\"errmsg\":\"ok\",\"continue_flag\":false,"
      + "\"user_data\":[\"{\\\"anchor_nickname\\\":\\\"主播B\\\",\\\"live_description\\\":\\\"直播间描述\\\","
      + "\\\"close_flag\\\":1,\\\"leads_data\\\":\\\"[{\\\\\\\"title\\\\\\\":\\\\\\\"手机号\\\\\\\",\\\\\\\"value\\\\\\\":\\\\\\\"13811112222\\\\\\\"}]\\\"}\"]}";
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxChannelApiUrlConstants.LeadComponent.GET_LEADS_INFO_BY_REQUEST_ID), anyString()))
      .thenReturn(leadJson);

    WxLeadComponentServiceImpl leadService = new WxLeadComponentServiceImpl(mockService);
    GetLeadsInfoByRequestIdRequest req = new GetLeadsInfoByRequestIdRequest();
    req.setRequestId("req_1");
    LeadInfoResponse leadResp = leadService.getLeadsInfoByRequestId(req);
    assertEquals(leadResp.getUserData().get(0).getLiveDescription(), "直播间描述");
    assertEquals(leadResp.getUserData().get(0).getCloseFlag(), Integer.valueOf(1));
    assertEquals(leadResp.getUserData().get(0).getLeadsData().get(0).getValue(), "13811112222");
    assertFalse(leadResp.toString().contains("13811112222"));
    assertFalse(leadResp.getUserData().get(0).toString().contains("13811112222"));

    // user_data 为空时不抛 NullPointerException
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxChannelApiUrlConstants.LeadComponent.GET_LEADS_INFO_BY_COMPONENT_ID), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    GetLeadInfoByComponentRequest compReq = new GetLeadInfoByComponentRequest();
    compReq.setLeadsComponentId("comp_1");
    LeadInfoResponse emptyLead = leadService.getLeadsInfoByComponentId(compReq);
    assertTrue(emptyLead.isSuccess());

    // 异常脱敏
    when(mockService.executeWithoutLog(any(RequestExecutor.class), anyString(), anyString()))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(40097).errorMsg("err access_token=tok_secret&mobile=13800138000").build()));
    WxErrorException err = expectThrows(WxErrorException.class, () -> leadService.getLeadsInfoByRequestId(req));
    assertFalse(err.getMessage().contains("tok_secret"));
  }

  @Test
  public void testLocalLifeAfterSaleOrderFundStockContractsAndSanitization() throws Exception {
    WxChannelServiceHttpClientImpl svc = new WxChannelServiceHttpClientImpl();
    svc.setConfig(buildConfig("wx_ch", "sec_ch"));

    try {
      // #21 售后单详情新增字段 + postSensitive + 脱敏
      this.responseBody = "{"
        + "\"errcode\":0,\"errmsg\":\"ok\","
        + "\"after_sale_order\":{"
        + "  \"after_sale_order_id\":\"as_1\",\"openid\":\"open_as_secret\",\"unionid\":\"union_as_secret\","
        + "  \"present_giver_openid\":\"giver_as_secret\",\"compensation_liability_amount\":500,"
        + "  \"sub_type\":\"REFUND_PRICE_DIFF\",\"complete_time\":1710000000,\"need_offline_refund\":true,"
        + "  \"aftersale_voucher_type\":1,"
        + "  \"product_info\":{\"product_id\":\"p1\",\"sku_id\":\"s1\",\"count\":1,\"fast_refund\":true,\"sku_code\":\"SC_1\"},"
        + "  \"details\":{\"tel_number\":\"13812345678\",\"desc\":\"私密售后描述\"},"
        + "  \"return_info\":{\"waybill_id\":\"SF_AS_SECRET\"},"
        + "  \"virtual_tel_num_info\":{\"virtual_tel_number\":\"17099990000\"}"
        + "}}";
      AfterSaleInfoResponse asResp = svc.getAfterSaleService().get("as_1");
      AfterSaleInfo asInfo = asResp.getInfo();
      assertEquals(asInfo.getSubType(), "REFUND_PRICE_DIFF");
      assertEquals(asInfo.getCompensationLiabilityAmount(), Long.valueOf(500L));
      assertEquals(asInfo.getAftersaleVoucherType(), Integer.valueOf(1));
      assertEquals(asInfo.getProductInfo().getFastRefund(), Boolean.TRUE);
      assertEquals(asInfo.getProductInfo().getSkuCode(), "SC_1");
      assertFalse(asInfo.toString().contains("open_as_secret"));
      assertFalse(asInfo.toString().contains("13812345678"));
      assertFalse(asInfo.toString().contains("SF_AS_SECRET"));
      assertFalse(asInfo.toString().contains("17099990000"));
      assertFalse(asInfo.getDetails().toString().contains("13812345678"));
      assertFalse(asInfo.getReturnInfo().toString().contains("SF_AS_SECRET"));
      assertFalse(asInfo.getVirtualTelNumInfo().toString().contains("17099990000"));

      // #22 资金流水列表 postSensitive
      this.responseBody = "{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":false}";
      FlowListResponse flowList = svc.getFundService().listFundsFlow(new FundsListParam());
      assertTrue(flowList.isSuccess());

      // #23 订单详情新字段与脱敏
      this.responseBody = "{"
        + "\"errcode\":0,\"errmsg\":\"ok\","
        + "\"order\":{"
        + "  \"order_id\":\"ord_ch_1\",\"openid\":\"open_ord_secret\",\"is_flash_sale_order\":true,"
        + "  \"is_mind_product_order\":true,\"present_send_type\":2,\"voucher_order_status\":1,"
        + "  \"user_info\":{\"nickname\":\"ChannelUserSecret\"},"
        + "  \"order_detail\":{"
        + "    \"pay_info\":{\"payment_method\":5,\"transaction_id\":\"tx_ch_secret\","
        + "      \"installment_pay_info\":{\"selected_periods\":6,\"fee_rate\":50}},"
        + "    \"price_info\":{\"point_discounted_price\":80},"
        + "    \"ext_info\":{\"merchant_notes\":\"备注机密\",\"vip_order_session_id\":\"vip_ch_1\",\"merchant_notes_tag_color\":3},"
        + "    \"delivery_info\":{\"sn_code_flag\":1,\"sn_info\":{\"sn_code\":\"SN_CH_888\"},"
        + "      \"address_info\":{\"user_name\":\"收件人机密\",\"tel_number\":\"13911112222\"}}"
        + "  }"
        + "}}";
      OrderInfoResponse ordResp = svc.getOrderService().getOrder("ord_ch_1");
      OrderInfo ord = ordResp.getOrder();
      assertEquals(ord.getFlashSaleOrder(), Boolean.TRUE);
      assertEquals(ord.getMindProductOrder(), Boolean.TRUE);
      assertEquals(ord.getOrderDetail().getPayInfo().getInstallmentPayInfo().getSelectedPeriods(), Integer.valueOf(6));
      assertEquals(ord.getOrderDetail().getPriceInfo().getPointDiscountedPrice(), Integer.valueOf(80));
      assertEquals(ord.getOrderDetail().getExtInfo().getMerchantNotesTagColor(), Integer.valueOf(3));
      assertEquals(ord.getOrderDetail().getDeliveryInfo().getSnInfo().getSnCode(), "SN_CH_888");
      assertFalse(ord.toString().contains("open_ord_secret"));
      assertFalse(ord.toString().contains("ChannelUserSecret"));
      assertFalse(ord.getOrderDetail().getPayInfo().toString().contains("tx_ch_secret"));
      assertFalse(ord.getOrderDetail().getExtInfo().toString().contains("备注机密"));
      assertFalse(ord.getOrderDetail().getDeliveryInfo().toString().contains("SN_CH_888"));
      assertFalse(ord.getOrderDetail().getDeliveryInfo().getAddressInfo().toString().contains("13911112222"));

      // #28 库存查询安全 JSON 构造与空参校验
      this.responseBody = "{\"errcode\":0,\"errmsg\":\"ok\"}";
      SkuStockResponse stockResp = svc.getProductStockService().getSkuStock("p\"1", "s\\2");
      assertTrue(stockResp.isSuccess());
      assertTrue(lastRequestBody.contains("\\\""));
      expectThrows(IllegalArgumentException.class, () -> svc.getProductStockService().getSkuStock(" ", "s1"));

      // 团长授权查询防 JSON 注入
      WxChannelBaseResponse authResp = svc.getLeagueWindowService().getWindowAuthStatus("finder\"1");
      assertTrue(authResp.isSuccess());
      expectThrows(IllegalArgumentException.class, () -> svc.getLeagueWindowService().getWindowAuthInfo(""));
    } finally {
      svc.getRequestHttpClient().close();
    }
  }
}
