package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpServer;
import jodd.http.HttpConnectionProvider;
import jodd.http.ProxyInfo;
import jodd.http.net.SocketHttpConnectionProvider;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.okhttp.OkHttpProxyInfo;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpNontaxPayService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxDownloadBillRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxFeeItem;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderListRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderListResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMicropayRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMicropayResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMockNotificationRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMockQueryFeeRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxNotifyInconsistentOrderRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxQueryFeeRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxQueryFeeResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxRefundRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxRefundResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxUnifiedOrderRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxUnifiedOrderResult;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
import me.chanjar.weixin.mp.util.requestexecuter.nontax.NontaxDownloadBillRequestExecutor;
import okhttp3.OkHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.http.HttpHost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 微信非税缴费接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxMpNontaxPayServiceImplTest {

  private WxMpService mockMpServiceWithAppId(String appId) {
    WxMpService mpService = mock(WxMpService.class);
    WxMpConfigStorage config = mock(WxMpConfigStorage.class);
    when(config.getAppId()).thenReturn(appId);
    when(mpService.getWxMpConfigStorage()).thenReturn(config);
    return mpService;
  }

  private WxMpNontaxFeeItem sampleItem() {
    return WxMpNontaxFeeItem.builder()
      .no(1)
      .itemId("103050101200")
      .itemName("交通违法罚款")
      .overdue(0L)
      .penalty(0L)
      .fee(20000L)
      .build();
  }

  @Test
  public void testServiceGetterIsThreadSafeSingletonOnBaseService() {
    WxMpServiceHttpClientImpl service = new WxMpServiceHttpClientImpl();
    WxMpNontaxPayService first = service.getNontaxPayService();
    WxMpNontaxPayService second = service.getNontaxPayService();
    assertNotNull(first);
    assertSame(first, second);
  }

  @Test
  public void testQueryFeeAutoFillsAppidAndParsesResult() throws Exception {
    WxMpService mpService = mockMpServiceWithAppId("wx5f6e43071809a9dd");
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"通知书未缴款\",\"user_name\":\"叶*梅\",\"fee\":20000,"
        + "\"items\":[{\"no\":1,\"item_id\":\"103050101200\",\"item_name\":\"交通违法罚款\",\"overdue\":0,\"fee\":20000}],"
        + "\"payment_notice_no\":\"440204190185356\",\"department_code\":\"143605002004\","
        + "\"department_name\":\"韶关市公安局交警支队市区一大队\",\"payment_notice_type\":1,"
        + "\"region_code\":\"440000\",\"payment_notice_create_time\":1508806661,\"payment_expire_date\":\"20261231\"}");

    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mpService);
    WxMpNontaxQueryFeeRequest request = WxMpNontaxQueryFeeRequest.builder()
      .serviceId(123L)
      .bankId("470690268")
      .paymentNoticeNo("440204190185356")
      .departmentCode("143605002004")
      .paymentNoticeType(1)
      .regionCode("440000")
      .build();

    WxMpNontaxQueryFeeResult result = nontaxService.queryFee(request);

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/nontax/queryfee");
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("appid").getAsString(), "wx5f6e43071809a9dd");
    assertEquals(sent.get("service_id").getAsLong(), 123L);
    assertEquals(sent.get("payment_notice_no").getAsString(), "440204190185356");
    assertNull(request.getAppid());

    assertEquals(result.getUserName(), "叶*梅");
    assertEquals(result.getFee(), Long.valueOf(20000L));
    assertEquals(result.getItems().size(), 1);
    assertEquals(result.getItems().get(0).getItemName(), "交通违法罚款");
    assertEquals(result.getPaymentExpireDate(), "20261231");
    assertFalse(result.toString().contains("叶*梅"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testQueryFeeRejectsMissingRequiredFields() throws WxErrorException {
    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mockMpServiceWithAppId("wx123"));
    nontaxService.queryFee(WxMpNontaxQueryFeeRequest.builder().serviceId(123L).build());
  }

  @Test
  public void testUnifiedOrderAndSensitiveMasking() throws Exception {
    WxMpService mpService = mockMpServiceWithAppId("wx_default");
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"fee\":20000,\"payment_notice_no\":\"440204190185356\","
        + "\"department_code\":\"143605002004\",\"department_name\":\"交警支队\",\"region_code\":\"440000\"}");

    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mpService);
    WxMpNontaxUnifiedOrderRequest request = WxMpNontaxUnifiedOrderRequest.builder()
      .appid("wx_explicit")
      .bankAccount("6222020000123456789")
      .openid("oSecretOpenId123")
      .desc("交通罚款缴费")
      .fee(20000L)
      .returnUrl("https://example.com/return")
      .ip("127.0.0.1")
      .paymentNoticeNo("440204190185356")
      .departmentCode("143605002004")
      .departmentName("交警支队")
      .regionCode("440000")
      .userName("张敏")
      .items(Collections.singletonList(sampleItem()))
      .paymentNoticeCreateTime(1508806661L)
      .scene("biz")
      .autoCallPay(true)
      .build();

    assertFalse(request.toString().contains("oSecretOpenId123"));
    assertFalse(request.toString().contains("6222020000123456789"));
    assertFalse(request.toString().contains("张敏"));

    WxMpNontaxUnifiedOrderResult result = nontaxService.unifiedOrder(request);

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/nontax/unifiedorder");
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("appid").getAsString(), "wx_explicit");
    assertEquals(sent.get("scene").getAsString(), "biz");
    assertTrue(sent.get("auto_call_pay").getAsBoolean());
    assertEquals(result.getFee(), Long.valueOf(20000L));
  }

  @Test
  public void testUnifiedOrderAllowsMwebWithoutOpenidAndMiniprogramWithoutReturnUrl() throws Exception {
    WxMpService mpService = mockMpServiceWithAppId("wx123");
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mpService);
    WxMpNontaxUnifiedOrderRequest request = WxMpNontaxUnifiedOrderRequest.builder()
      .desc("非税缴费")
      .fee(100L)
      .ip("127.0.0.1")
      .orderNo("ORD_100")
      .departmentCode("D001")
      .departmentName("测试单位")
      .regionCode("440000")
      .items(Collections.singletonList(sampleItem()))
      .paymentNoticeCreateTime(1700000000L)
      .scene("miniprogram")
      .tradeType("MWEB")
      .build();

    nontaxService.unifiedOrder(request);
    verify(mpService).post(any(WxMpApiUrl.class), anyString());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testUnifiedOrderRejectsMissingOrderNoAndPaymentNoticeNo() throws WxErrorException {
    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mockMpServiceWithAppId("wx123"));
    nontaxService.unifiedOrder(WxMpNontaxUnifiedOrderRequest.builder()
      .openid("o1")
      .desc("非税缴费")
      .fee(100L)
      .returnUrl("https://example.com")
      .ip("127.0.0.1")
      .departmentCode("D001")
      .departmentName("测试单位")
      .regionCode("440000")
      .items(Collections.singletonList(sampleItem()))
      .paymentNoticeCreateTime(1700000000L)
      .scene("biz")
      .build());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testUnifiedOrderRejectsMissingOpenidWhenNotMweb() throws WxErrorException {
    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mockMpServiceWithAppId("wx123"));
    nontaxService.unifiedOrder(WxMpNontaxUnifiedOrderRequest.builder()
      .desc("非税缴费")
      .fee(100L)
      .returnUrl("https://example.com")
      .ip("127.0.0.1")
      .orderNo("ORD_1")
      .departmentCode("D001")
      .departmentName("测试单位")
      .regionCode("440000")
      .items(Collections.singletonList(sampleItem()))
      .paymentNoticeCreateTime(1700000000L)
      .scene("biz")
      .build());
  }

  @Test
  public void testDownloadBillWithMockedServiceAndRealHttpServerCsvAndError() throws Exception {
    final String csvBody = "交易时间,公众账号ID,商户号\n"
      + "`2017-06-01 15:33:10,`wxc971985892358997,`1800004561\n"
      + "总交易单数,总交易额,总退款金额,总企业红包退款金额,手续费总金额\n"
      + "`1,`0.01,`0.00,`0.00,`0.00000";

    final AtomicReference<String> serverMode = new AtomicReference<>("CSV");
    final AtomicReference<String> capturedBody = new AtomicReference<>();

    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/nontax/downloadbill", exchange -> {
      byte[] reqBytes = new byte[4096];
      int read = exchange.getRequestBody().read(reqBytes);
      if (read > 0) {
        capturedBody.set(new String(reqBytes, 0, read, StandardCharsets.UTF_8));
      }
      byte[] respBytes;
      if ("CSV".equals(serverMode.get())) {
        respBytes = csvBody.getBytes(StandardCharsets.UTF_8);
      } else {
        respBytes = "{\"errcode\":40001,\"errmsg\":\"invalid credential SECRET_TOKEN\"}".getBytes(StandardCharsets.UTF_8);
      }
      exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
      exchange.sendResponseHeaders(200, respBytes.length);
      try (OutputStream os = exchange.getResponseBody()) {
        os.write(respBytes);
      }
    });
    String previous = WxMpConfigStorageHolder.get();
    server.start();

    try {
      String endpoint = "http://127.0.0.1:" + server.getAddress().getPort() + "/nontax/downloadbill?access_token=t1";

      // 1. 验证 Apache HttpClient 执行器
      WxMpServiceHttpClientImpl mpService = new WxMpServiceHttpClientImpl();
      WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
      config.setAppId("wx6cc9648de104270d");
      config.setSecret("test_secret");
      config.setAccessToken("test_token");
      config.setExpiresTime(System.currentTimeMillis() + 3600_000L);
      mpService.setWxMpConfigStorage(config);

      RequestExecutor<String, String> apacheExecutor = NontaxDownloadBillRequestExecutor.create(mpService);
      String actualCsv = apacheExecutor.execute(endpoint, "{\"mch_id\":\"1900016021\"}", WxType.MP);
      assertEquals(actualCsv, csvBody);
      assertTrue(capturedBody.get().contains("1900016021"));

      // 2. 验证 OkHttp 执行器
      RequestHttp<OkHttpClient, OkHttpProxyInfo> okHttp = new RequestHttp<OkHttpClient, OkHttpProxyInfo>() {
        @Override
        public OkHttpClient getRequestHttpClient() {
          return new OkHttpClient();
        }

        @Override
        public OkHttpProxyInfo getRequestHttpProxy() {
          return null;
        }

        @Override
        public HttpClientType getRequestType() {
          return HttpClientType.OK_HTTP;
        }
      };
      assertEquals(NontaxDownloadBillRequestExecutor.create(okHttp).execute(endpoint, "{}", WxType.MP), csvBody);

      // 3. 验证 HttpComponents 5 执行器
      RequestHttp<org.apache.hc.client5.http.impl.classic.CloseableHttpClient, org.apache.hc.core5.http.HttpHost> hc5 =
        new RequestHttp<org.apache.hc.client5.http.impl.classic.CloseableHttpClient, org.apache.hc.core5.http.HttpHost>() {
          @Override
          public org.apache.hc.client5.http.impl.classic.CloseableHttpClient getRequestHttpClient() {
            return HttpClients.createDefault();
          }

          @Override
          public org.apache.hc.core5.http.HttpHost getRequestHttpProxy() {
            return null;
          }

          @Override
          public HttpClientType getRequestType() {
            return HttpClientType.HTTP_COMPONENTS;
          }
        };
      assertEquals(NontaxDownloadBillRequestExecutor.create(hc5).execute(endpoint, "{}", WxType.MP), csvBody);

      // 4. 验证 Jodd-Http 执行器
      RequestHttp<HttpConnectionProvider, ProxyInfo> joddHttp = new RequestHttp<HttpConnectionProvider, ProxyInfo>() {
        @Override
        public HttpConnectionProvider getRequestHttpClient() {
          return new SocketHttpConnectionProvider();
        }

        @Override
        public ProxyInfo getRequestHttpProxy() {
          return null;
        }

        @Override
        public HttpClientType getRequestType() {
          return HttpClientType.JODD_HTTP;
        }
      };
      assertEquals(NontaxDownloadBillRequestExecutor.create(joddHttp).execute(endpoint, "{}", WxType.MP), csvBody);

      // 5. 验证错误 JSON 报文抛出 WxErrorException 且 Service 入口脱敏
      serverMode.set("ERR");
      try {
        apacheExecutor.execute(endpoint, "{}", WxType.MP);
        fail("预期抛出 WxErrorException");
      } catch (WxErrorException e) {
        assertEquals(e.getError().getErrorCode(), 40001);
      }

      // 5. 验证 ServiceImpl.downloadBill 构造请求体并脱敏异常
      WxMpService mockedMp = mockMpServiceWithAppId("wx6cc9648de104270d");
      when(mockedMp.getRequestHttp()).thenReturn((RequestHttp) mpService);
      when(mockedMp.execute(any(), any(WxMpApiUrl.class), anyString())).thenAnswer(invocation -> {
        RequestExecutor<String, String> exec = invocation.getArgument(0);
        WxMpApiUrl apiUrl = invocation.getArgument(1);
        String body = invocation.getArgument(2);
        assertEquals(apiUrl.getUrl(null), "https://api.weixin.qq.com/nontax/downloadbill");
        assertEquals(GsonParser.parse(body).get("bill_type").getAsString(), "ALL");
        return exec.execute(endpoint, body, WxType.MP);
      });

      WxMpNontaxDownloadBillRequest billReq = WxMpNontaxDownloadBillRequest.builder()
        .mchId("1900016021")
        .billDate("20170925")
        .billType("ALL")
        .build();
      try {
        new WxMpNontaxPayServiceImpl(mockedMp).downloadBill(billReq);
        fail("预期脱敏抛出 WxErrorException");
      } catch (WxErrorException e) {
        assertEquals(e.getError().getErrorCode(), 40001);
        assertFalse(e.getMessage().contains("SECRET_TOKEN"));
      }
    } finally {
      WxMpConfigStorageHolder.set(previous);
      server.stop(0);
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testDownloadBillRejectsInvalidDate() throws WxErrorException {
    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mockMpServiceWithAppId("wx123"));
    nontaxService.downloadBill(WxMpNontaxDownloadBillRequest.builder()
      .mchId("1900016021")
      .billDate("2017-09-25")
      .billType("ALL")
      .build());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testDownloadBillRejectsInvalidBillType() throws WxErrorException {
    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mockMpServiceWithAppId("wx123"));
    nontaxService.downloadBill(WxMpNontaxDownloadBillRequest.builder()
      .mchId("1900016021")
      .billDate("20170925")
      .billType("INVALID")
      .build());
  }

  @Test
  public void testNotifyInconsistentOrderAndMockApis() throws Exception {
    WxMpService mpService = mockMpServiceWithAppId("wx6cc9648de104270d");
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mpService);

    nontaxService.notifyInconsistentOrder(WxMpNontaxNotifyInconsistentOrderRequest.builder()
      .orderId("AQCAGxwqp6-aBeIKDJ7fvb6x3dZt")
      .build());
    nontaxService.mockNotification(WxMpNontaxMockNotificationRequest.builder()
      .url("https://example.com/notify")
      .version(null)
      .build());
    nontaxService.mockQueryFee(WxMpNontaxMockQueryFeeRequest.builder()
      .url("https://example.com/query")
      .version(1)
      .build());

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService, org.mockito.Mockito.times(3)).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getAllValues().get(0).getUrl(null),
      "https://api.weixin.qq.com/nontax/notifyinconsistentorder");
    assertEquals(urlCaptor.getAllValues().get(1).getUrl(null),
      "https://api.weixin.qq.com/nontax/mocknotification");
    assertEquals(GsonParser.parse(bodyCaptor.getAllValues().get(1)).get("version").getAsInt(), 1);
    assertEquals(urlCaptor.getAllValues().get(2).getUrl(null),
      "https://api.weixin.qq.com/nontax/mockqueryfee");
  }

  @Test
  public void testMicropaySuccessAndExceptionSanitization() throws Exception {
    WxMpService mpService = mockMpServiceWithAppId("wx5f6e43071809a9dd");
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"order_id\":\"AQAA_UjjdbLiUjMKDJ7fvb4AAAAA\"}");

    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mpService);
    WxMpNontaxMicropayRequest request = WxMpNontaxMicropayRequest.builder()
      .bankId("test_bank_id")
      .bankAccount("6215385809487657")
      .desc("测试办证缴费")
      .fee(1L)
      .userName("*三强")
      .items(Collections.singletonList(sampleItem()))
      .paymentNoticeCreateTime(1500967298L)
      .paymentNoticeNo("08111639088")
      .departmentCode("118610002")
      .departmentName("测试执收单位")
      .regionCode("440000")
      .authCode("134971951305811268")
      .build();

    assertFalse(request.toString().contains("134971951305811268"));
    assertFalse(request.toString().contains("6215385809487657"));

    WxMpNontaxMicropayResult result = nontaxService.micropay(request);
    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    verify(mpService).post(urlCaptor.capture(), anyString());
    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/nontax/micropay");
    assertEquals(result.getOrderId(), "AQAA_UjjdbLiUjMKDJ7fvb4AAAAA");

    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "invalid auth_code=134971951305811268")));
    try {
      nontaxService.micropay(request);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("134971951305811268"));
    }
  }

  @Test
  public void testGetOrderListAndRefund() throws Exception {
    WxMpService mpService = mockMpServiceWithAppId("wx5f6e43071809a9dd");
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"order_id_list\":[\"AQCAxFJwcrQqI2BkDAqRH-UhDq2D\",\"AQCA62hwdbQqI2BkDAqRH-U4tE4p\"],"
        + "\"paid_order_id\":\"AQCA62hwdbQqI2BkDAqRH-U4tE4p\"}",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"refund_order_id\":\"REFUND_001\"}");

    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mpService);
    WxMpNontaxGetOrderListResult listResult = nontaxService.getOrderList(
      WxMpNontaxGetOrderListRequest.builder()
        .regionCode("340000")
        .departmentCode("065080906")
        .paymentNoticeNo("34000019081115065040")
        .build());
    assertEquals(listResult.getOrderIdList().size(), 2);
    assertEquals(listResult.getPaidOrderId(), "AQCA62hwdbQqI2BkDAqRH-U4tE4p");

    WxMpNontaxRefundResult refundResult = nontaxService.refund(
      WxMpNontaxRefundRequest.builder()
        .orderId("AQCAGxwqp6-aBeIKDJ7fvb6x3dZt")
        .reason("重复缴费退款")
        .refundFee(100L)
        .refundOutId("OUT_REFUND_001")
        .build());
    assertEquals(refundResult.getRefundOrderId(), "REFUND_001");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRefundRejectsPartialRefundWithoutOutId() throws WxErrorException {
    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mockMpServiceWithAppId("wx123"));
    nontaxService.refund(WxMpNontaxRefundRequest.builder()
      .orderId("ORD_1")
      .reason("部分退款")
      .refundFee(100L)
      .build());
  }

  @Test
  public void testGetOrderParsesNestedAndFlexibleListOrObject() throws Exception {
    WxMpService mpService = mockMpServiceWithAppId("wx5f6e43071809a9dd");
    String jsonWithArrayPartial = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\",\"appid\":\"wx5f6e43071809a9dd\","
      + "\"openid\":\"ont-9vjAcIdSU-LgB7ubALAVJO9U\","
      + "\"order_id\":\"AQCAGxwqp6-aBeIKDJ7fvb6x3dZt\","
      + "\"create_time\":1508847678,\"pay_finish_time\":1508847700,\"desc\":\"测试办证缴费\","
      + "\"fee\":100,\"fee_type\":1,\"trans_id\":\"420000001\",\"status\":3,"
      + "\"bank_id\":\"test_bank_id\",\"bank_name\":\"测试_银行\",\"bank_account\":\"6215385809487657\","
      + "\"items\":[{\"no\":1,\"item_id\":\"000001\",\"item_name\":\"测试办证缴费1\",\"overdue\":0,\"fee\":100}],"
      + "\"partial_refund_info\":[{\"refund_order_id\":\"R1\",\"refund_reason\":\"退差价\",\"refund_fee\":20,"
      + "\"refund_finish_time\":1508848000,\"refund_out_id\":\"OUT1\",\"refund_status\":5}],"
      + "\"notify_history\":[{\"appid\":\"wx5f6e43071809a9dd\",\"name\":\"测试财政\","
      + "\"notify_detail\":[{\"notify_time\":1524023367,\"ret\":0,\"cost_time\":39,"
      + "\"wxnontaxstr\":\"2ba37f90d155d390\",\"status\":3,\"errcode\":0,\"errmsg\":\"\"}],\"notify_cnt\":1}],"
      + "\"scene\":\"biz\""
      + "}";
    String jsonWithObjectPartial = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\",\"order_id\":\"ORD2\","
      + "\"partial_refund_info\":{\"refund_order_id\":\"R2\",\"refund_fee\":50,\"refund_status\":6}"
      + "}";
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn(jsonWithArrayPartial, jsonWithObjectPartial);

    WxMpNontaxPayService nontaxService = new WxMpNontaxPayServiceImpl(mpService);
    WxMpNontaxGetOrderResult order1 = nontaxService.getOrder(
      WxMpNontaxGetOrderRequest.builder().orderId("AQCAGxwqp6-aBeIKDJ7fvb6x3dZt").build());
    assertEquals(order1.getOpenid(), "ont-9vjAcIdSU-LgB7ubALAVJO9U");
    assertEquals(order1.getPartialRefundInfo().size(), 1);
    assertEquals(order1.getPartialRefundInfo().get(0).getRefundOrderId(), "R1");
    assertEquals(order1.getNotifyHistory().get(0).getNotifyDetail().get(0).getCostTime(), Long.valueOf(39L));
    assertFalse(order1.toString().contains("ont-9vjAcIdSU-LgB7ubALAVJO9U"));
    assertFalse(order1.toString().contains("6215385809487657"));

    WxMpNontaxGetOrderResult order2 = nontaxService.getOrder(
      WxMpNontaxGetOrderRequest.builder().orderId("ORD2").build());
    assertEquals(order2.getPartialRefundInfo().size(), 1);
    assertEquals(order2.getPartialRefundInfo().get(0).getRefundOrderId(), "R2");
  }
}
