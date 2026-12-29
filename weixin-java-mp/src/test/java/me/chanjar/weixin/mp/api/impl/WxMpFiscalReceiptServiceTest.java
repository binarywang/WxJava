package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpCardService;
import me.chanjar.weixin.mp.api.WxMpMerchantInvoiceService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillAuthUrlRequest;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillAuthUrlResult;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillCardCreateRequest;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillCardCreateResult;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillInsertRequest;
import me.chanjar.weixin.mp.bean.invoice.fiscal.BillInsertResult;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.fail;

/**
 * 财政电子票据（非税票据）接口单元测试.
 */
public class WxMpFiscalReceiptServiceTest {

  @Test
  public void testGetBillAuthUrlAutoFillsTicket() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(cardService.getCardApiTicket()).thenReturn("auto_ticket_value");
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"auth_url\":\"http://auth_url\",\"expire_time\":7200}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    BillAuthUrlRequest request = BillAuthUrlRequest.builder()
      .sPappid("wxabcd")
      .orderId("1234")
      .money(11L)
      .timestamp(1474875876L)
      .source("web")
      .redirectUrl("https://mp.weixin.qq.com")
      .build();

    BillAuthUrlResult result = service.getBillAuthUrl(request);

    verify(cardService).getCardApiTicket();
    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/nontax/getbillauthurl");
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(body.get("s_pappid").getAsString(), "wxabcd");
    assertEquals(body.get("order_id").getAsString(), "1234");
    assertEquals(body.get("money").getAsLong(), 11L);
    assertEquals(body.get("timestamp").getAsLong(), 1474875876L);
    assertEquals(body.get("source").getAsString(), "web");
    assertEquals(body.get("redirect_url").getAsString(), "https://mp.weixin.qq.com");
    assertEquals(body.get("ticket").getAsString(), "auto_ticket_value");
    assertNull(request.getTicket());

    assertEquals(result.getAuthUrl(), "http://auth_url");
    assertEquals(result.getExpireTime(), Integer.valueOf(7200));
  }

  @Test
  public void testGetBillAuthUrlUsesExplicitTicket() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"auth_url\":\"http://auth_url_2\",\"expire_time\":3600}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    BillAuthUrlRequest request = BillAuthUrlRequest.builder()
      .sPappid("wxabcd")
      .orderId("5678")
      .money(500L)
      .timestamp(1700000000L)
      .source("app")
      .ticket("explicit_ticket")
      .build();

    BillAuthUrlResult result = service.getBillAuthUrl(request);

    verify(cardService, never()).getCardApiTicket();
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(any(WxMpApiUrl.class), bodyCaptor.capture());
    assertEquals(GsonParser.parse(bodyCaptor.getValue()).get("ticket").getAsString(), "explicit_ticket");
    assertEquals(result.getAuthUrl(), "http://auth_url_2");
    assertEquals(result.getExpireTime(), Integer.valueOf(3600));
  }

  @Test
  public void testGetBillAuthUrlSanitizesTicketOnFailure() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "invalid ticket=SECRET_TICKET_VALUE")));

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    BillAuthUrlRequest request = BillAuthUrlRequest.builder()
      .sPappid("wxabcd")
      .orderId("5678")
      .money(500L)
      .timestamp(1700000000L)
      .source("web")
      .ticket("SECRET_TICKET_VALUE")
      .build();

    try {
      service.getBillAuthUrl(request);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("SECRET_TICKET_VALUE"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetBillAuthUrlRejectsMissingRequiredFields() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.getBillAuthUrl(BillAuthUrlRequest.builder().orderId("1234").build());
  }

  @Test
  public void testCreateBillCard() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"card_id\":\"pjZ8Yt9WoOePThU0NfUKz5-tBEWU\"}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    BillCardCreateResult result = service.createBillCard("测试非税票据", "http://mmbiz.qpic.cn/logo.png");

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/nontax/createbillcard");
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    JsonObject invoiceInfo = body.getAsJsonObject("invoice_info");
    assertEquals(invoiceInfo.get("payee").getAsString(), "测试非税票据");
    assertEquals(invoiceInfo.getAsJsonObject("base_info").get("logo_url").getAsString(), "http://mmbiz.qpic.cn/logo.png");
    assertEquals(result.getCardId(), "pjZ8Yt9WoOePThU0NfUKz5-tBEWU");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testCreateBillCardRejectsMissingFields() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.createBillCard(BillCardCreateRequest.of(" ", "http://mmbiz.qpic.cn/logo.png"));
  }

  @Test
  public void testInsertBill() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"code\":\"682xxxx661927\",\"openid\":\"ojZ8Ytz4lESxxxx_R1TvB2Kds\"}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    BillInsertRequest.InvoiceUserData userData = BillInsertRequest.InvoiceUserData.builder()
      .fee(123L)
      .title("测试缴费单位")
      .billingTime(1511169724L)
      .billingNo("1511169724")
      .billingCode("aabbccdd")
      .sPdfMediaId("s_pdf_media_id")
      .build();
    BillInsertRequest request = BillInsertRequest.of(
      "1511169724", "pjZ8Yt7xiy3b9UfffRIA4Tm2xTnw", "wxc0b84a53ed8e8d29", userData);

    BillInsertResult result = service.insertBill(request);

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/nontax/insertbill");
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(body.get("order_id").getAsString(), "1511169724");
    assertEquals(body.get("card_id").getAsString(), "pjZ8Yt7xiy3b9UfffRIA4Tm2xTnw");
    assertEquals(body.get("appid").getAsString(), "wxc0b84a53ed8e8d29");

    JsonObject sentData = body.getAsJsonObject("card_ext")
      .getAsJsonObject("user_card")
      .getAsJsonObject("invoice_user_data");
    assertEquals(sentData.get("fee").getAsLong(), 123L);
    assertEquals(sentData.get("title").getAsString(), "测试缴费单位");
    assertEquals(sentData.get("billing_time").getAsLong(), 1511169724L);
    assertEquals(sentData.get("billing_no").getAsString(), "1511169724");
    assertEquals(sentData.get("billing_code").getAsString(), "aabbccdd");
    assertEquals(sentData.get("s_pdf_media_id").getAsString(), "s_pdf_media_id");

    assertEquals(result.getCode(), "682xxxx661927");
    assertEquals(result.getOpenid(), "ojZ8Ytz4lESxxxx_R1TvB2Kds");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testInsertBillRejectsMissingInvoiceUserData() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.insertBill(BillInsertRequest.of(
      "1511169724", "card_id", "appid", BillInsertRequest.InvoiceUserData.builder().fee(100L).build()));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetBillAuthUrlRejectsNegativeMoney() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.getBillAuthUrl(BillAuthUrlRequest.builder()
      .sPappid("wxabcd")
      .orderId("1234")
      .money(-1L)
      .timestamp(1700000000L)
      .source("web")
      .ticket("t")
      .build());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetBillAuthUrlRejectsInvalidSource() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.getBillAuthUrl(BillAuthUrlRequest.builder()
      .sPappid("wxabcd")
      .orderId("1234")
      .money(100L)
      .timestamp(1700000000L)
      .source("h5")
      .ticket("t")
      .build());
  }

  @Test
  public void testGetBillAuthUrlSanitizesTicketFetchFailure() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(cardService.getCardApiTicket())
      .thenThrow(new WxErrorException(new WxError(40001, "access_token=SECRET_MP_TOKEN")));

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    BillAuthUrlRequest request = BillAuthUrlRequest.builder()
      .sPappid("wxabcd")
      .orderId("1234")
      .money(100L)
      .timestamp(1700000000L)
      .source("web")
      .build();
    try {
      service.getBillAuthUrl(request);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("SECRET_MP_TOKEN"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testInsertBillRejectsNegativeFee() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.insertBill(BillInsertRequest.of(
      "1511169724", "card_id", "appid",
      BillInsertRequest.InvoiceUserData.builder()
        .fee(-10L)
        .title("测试")
        .billingTime(1511169724L)
        .billingNo("123")
        .billingCode("456")
        .sPdfMediaId("media")
        .build()));
  }

  @Test
  public void testInsertBillSanitizesException() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "openid=SECRET_OPENID access_token=SECRET_TOKEN")));

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    BillInsertRequest request = BillInsertRequest.of(
      "1511169724", "card_id", "appid",
      BillInsertRequest.InvoiceUserData.builder()
        .fee(100L)
        .title("测试")
        .billingTime(1511169724L)
        .billingNo("123")
        .billingCode("456")
        .sPdfMediaId("media")
        .build());
    try {
      service.insertBill(request);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("SECRET_OPENID"));
      assertFalse(e.getMessage().contains("SECRET_TOKEN"));
    }
  }

  @Test
  public void testSensitiveFiscalBeansToStringDoNotExposeCredentials() {
    BillAuthUrlRequest req = BillAuthUrlRequest.builder()
      .sPappid("SECRET_S_PAPPID")
      .ticket("SECRET_TICKET")
      .orderId("order1")
      .money(100L)
      .timestamp(1700000000L)
      .source("web")
      .build();
    assertFalse(req.toString().contains("SECRET_S_PAPPID"));
    assertFalse(req.toString().contains("SECRET_TICKET"));

    BillAuthUrlResult authUrlResult = BillAuthUrlResult.builder()
      .authUrl("https://auth.weixin.qq.com/?token=SECRET_AUTH_URL")
      .expireTime(7200)
      .build();
    assertFalse(authUrlResult.toString().contains("SECRET_AUTH_URL"));

    BillInsertResult insertResult = BillInsertResult.builder()
      .code("code_1")
      .openid("SECRET_OPENID_VALUE")
      .build();
    assertFalse(insertResult.toString().contains("SECRET_OPENID_VALUE"));
  }
}
