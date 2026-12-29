package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpCardService;
import me.chanjar.weixin.mp.api.WxMpMerchantInvoiceService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePdfQueryResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePdfUploadResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformCardCreateRequest;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformCardCreateResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformInsertRequest;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformInsertResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformUpdateStatusRequest;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoicePlatformUrlResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoiceScanTitleResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoiceSelectTitleUrlRequest;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoiceTitleUrlResult;
import me.chanjar.weixin.mp.bean.invoice.platform.InvoiceUserTitleUrlRequest;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

/**
 * 电子发票开票平台及抬头接口单元测试.
 */
public class WxMpInvoicePlatformServiceTest {

  @Test
  public void testGetInvoiceSetUrl() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"invoice_url\":\"https://mp.weixin.qq.com/bizmall/authinvoice?action=list&s_pappid=d3xxx\"}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    InvoicePlatformUrlResult result = service.getInvoiceSetUrl();

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/card/invoice/seturl");
    assertEquals(GsonParser.parse(bodyCaptor.getValue()), new JsonObject());
    assertEquals(result.getInvoiceUrl(),
      "https://mp.weixin.qq.com/bizmall/authinvoice?action=list&s_pappid=d3xxx");
  }

  @Test
  public void testUploadInvoicePdfFromFileAndBytes() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.upload(anyString(), any(CommonUploadParam.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"s_media_id\":\"3015806758683707\"}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    File tempPdf = Files.createTempFile("invoice-", ".pdf").toFile();
    tempPdf.deleteOnExit();
    Files.write(tempPdf.toPath(), "%PDF-1.4".getBytes(StandardCharsets.UTF_8));

    InvoicePdfUploadResult fileResult = service.uploadInvoicePdf(tempPdf);
    assertEquals(fileResult.getSMediaId(), "3015806758683707");

    InvoicePdfUploadResult bytesResult = service.uploadInvoicePdf(
      "test.pdf", "%PDF-1.4".getBytes(StandardCharsets.UTF_8));
    assertEquals(bytesResult.getSMediaId(), "3015806758683707");

    ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<CommonUploadParam> paramCaptor = ArgumentCaptor.forClass(CommonUploadParam.class);
    verify(mpService, org.mockito.Mockito.times(2)).upload(urlCaptor.capture(), paramCaptor.capture());

    assertEquals(urlCaptor.getAllValues().get(0), "https://api.weixin.qq.com/card/invoice/platform/setpdf");
    assertEquals(paramCaptor.getAllValues().get(0).getName(), "pdf");
    assertEquals(paramCaptor.getAllValues().get(1).getName(), "pdf");
    assertEquals(paramCaptor.getAllValues().get(1).getData().getFileName(), "test.pdf");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testUploadInvoicePdfRejectsMissingFile() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.uploadInvoicePdf(new File("/nonexistent/path/invoice.pdf"));
  }

  @Test
  public void testGetInvoicePdf() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"pdf_url\":\"https://mp.weixin.qq.com/intp/invoice/getpdf?action=media_pdf\",\"pdf_url_expire_time\":7200}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    InvoicePdfQueryResult result = service.getInvoicePdf("75195574948725301");

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/card/invoice/platform/getpdf");
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(body.get("action").getAsString(), "get_url");
    assertEquals(body.get("s_media_id").getAsString(), "75195574948725301");
    assertEquals(result.getPdfUrl(), "https://mp.weixin.qq.com/intp/invoice/getpdf?action=media_pdf");
    assertEquals(result.getPdfUrlExpireTime(), Integer.valueOf(7200));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetInvoicePdfRejectsBlankMediaId() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.getInvoicePdf(" ");
  }

  @Test
  public void testUpdateInvoicePlatformStatus() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    service.updateInvoicePlatformStatus("pjZ8Yt7Um2jYxzneP8GomnxoVFWo", "186921658591", "INVOICE_REIMBURSE_CANCEL");

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/card/invoice/platform/updatestatus");
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(body.get("card_id").getAsString(), "pjZ8Yt7Um2jYxzneP8GomnxoVFWo");
    assertEquals(body.get("code").getAsString(), "186921658591");
    assertEquals(body.get("reimburse_status").getAsString(), "INVOICE_REIMBURSE_CANCEL");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testUpdateInvoicePlatformStatusRejectsMissingStatus() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.updateInvoicePlatformStatus(InvoicePlatformUpdateStatusRequest.builder()
      .cardId("card_id")
      .code("code")
      .build());
  }

  @Test
  public void testCreateInvoicePlatformCard() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"card_id\":\"pjZ8Yt9WoOePThU0NfUKz5-tBEWU\"}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    InvoicePlatformCardCreateRequest request = InvoicePlatformCardCreateRequest.builder()
      .invoiceInfo(InvoicePlatformCardCreateRequest.InvoiceInfo.builder()
        .payee("测试收款方")
        .type("广东省增值税普通发票")
        .baseInfo(InvoicePlatformCardCreateRequest.BaseInfo.builder()
          .logoUrl("http://mmbiz.qpic.cn/logo.png")
          .title("xx公司")
          .customUrlName("详情")
          .customUrl("https://example.com")
          .build())
        .build())
      .build();

    InvoicePlatformCardCreateResult result = service.createInvoicePlatformCard(request);

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/card/invoice/platform/createcard");
    JsonObject invoiceInfo = GsonParser.parse(bodyCaptor.getValue()).getAsJsonObject("invoice_info");
    assertEquals(invoiceInfo.get("payee").getAsString(), "测试收款方");
    assertEquals(invoiceInfo.get("type").getAsString(), "广东省增值税普通发票");
    assertEquals(invoiceInfo.getAsJsonObject("base_info").get("title").getAsString(), "xx公司");
    assertEquals(invoiceInfo.getAsJsonObject("base_info").get("custom_url_name").getAsString(), "详情");
    assertEquals(result.getCardId(), "pjZ8Yt9WoOePThU0NfUKz5-tBEWU");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testCreateInvoicePlatformCardRejectsMissingTitle() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.createInvoicePlatformCard(InvoicePlatformCardCreateRequest.builder()
      .invoiceInfo(InvoicePlatformCardCreateRequest.InvoiceInfo.builder()
        .payee("测试")
        .type("普通发票")
        .baseInfo(InvoicePlatformCardCreateRequest.BaseInfo.builder().logoUrl("http://logo").build())
        .build())
      .build());
  }

  @Test
  public void testInsertInvoiceIncludingDigitalInvoiceEmptyCode() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"code\":\"682xxxx661927\",\"openid\":\"ojZ8Ytz4lESxxxx\",\"unionid\":\"u_123\"}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    InvoicePlatformInsertRequest request = InvoicePlatformInsertRequest.builder()
      .orderId("111163")
      .cardId("pjZ8Yt9WoOePThU0NfUKz5-tBEWU")
      .appid("wxc0b84a53ed8e8d29")
      .cardExt(InvoicePlatformInsertRequest.CardExt.builder()
        .nonceStr("nonce123")
        .userCard(InvoicePlatformInsertRequest.UserCard.builder()
          .invoiceUserData(InvoicePlatformInsertRequest.InvoiceUserData.builder()
            .fee(123L)
            .title("测试抬头")
            .billingTime(1468306058L)
            .billingNo("24312000000000000001")
            .billingCode("")
            .checkCode("")
            .feeWithoutTax(110L)
            .tax(13L)
            .sPdfMediaId("s_pdf_media_id_abc123")
            .info(Collections.singletonList(InvoicePlatformInsertRequest.InfoItem.builder()
              .name("牙膏")
              .num(new BigDecimal("3"))
              .unit("个")
              .price(new BigDecimal("10000"))
              .build()))
            .build())
          .build())
        .build())
      .build();

    InvoicePlatformInsertResult result = service.insertInvoice(request);

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/card/invoice/insert");
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    JsonObject userData = body.getAsJsonObject("card_ext")
      .getAsJsonObject("user_card")
      .getAsJsonObject("invoice_user_data");
    assertEquals(userData.get("billing_no").getAsString(), "24312000000000000001");
    assertEquals(userData.get("billing_code").getAsString(), "");
    assertEquals(userData.get("check_code").getAsString(), "");
    assertEquals(userData.get("fee_without_tax").getAsLong(), 110L);
    assertEquals(userData.getAsJsonArray("info").get(0).getAsJsonObject().get("name").getAsString(), "牙膏");

    assertEquals(result.getCode(), "682xxxx661927");
    assertEquals(result.getOpenid(), "ojZ8Ytz4lESxxxx");
    assertEquals(result.getUnionid(), "u_123");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testInsertInvoiceRejectsMissingNonceStr() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.insertInvoice(InvoicePlatformInsertRequest.builder()
      .orderId("111163")
      .cardId("card_id")
      .appid("appid")
      .cardExt(InvoicePlatformInsertRequest.CardExt.builder().build())
      .build());
  }

  @Test
  public void testGetUserTitleUrl() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"url\":\"https://mp.weixin.qq.com/intp/invoice/title?k=1\"}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    InvoiceUserTitleUrlRequest request = InvoiceUserTitleUrlRequest.builder()
      .title("用户抬头")
      .taxNo("1286715052")
      .addr("abc")
      .bankType("银行")
      .bankNo("62220000")
      .phone("123456")
      .userFill(0)
      .outTitleId("out_1")
      .build();

    InvoiceTitleUrlResult result = service.getUserTitleUrl(request);

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/card/invoice/biz/getusertitleurl");
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(body.get("title").getAsString(), "用户抬头");
    assertEquals(body.get("tax_no").getAsString(), "1286715052");
    assertEquals(body.get("bank_no").getAsString(), "62220000");
    assertEquals(body.get("user_fill").getAsInt(), 0);
    assertEquals(body.get("out_title_id").getAsString(), "out_1");
    assertEquals(result.getUrl(), "https://mp.weixin.qq.com/intp/invoice/title?k=1");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetUserTitleUrlRejectsEmptyTitleWhenUserFillZero() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.getUserTitleUrl(InvoiceUserTitleUrlRequest.builder().userFill(0).build());
  }

  @Test
  public void testGetSelectTitleUrl() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"url\":\"https://mp.weixin.qq.com/intp/invoice/select?a=1\"}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    InvoiceTitleUrlResult result = service.getSelectTitleUrl("ext_data", "演示商户");

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/card/invoice/biz/getselecttitleurl");
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(body.get("attach").getAsString(), "ext_data");
    assertEquals(body.get("biz_name").getAsString(), "演示商户");
    assertEquals(result.getUrl(), "https://mp.weixin.qq.com/intp/invoice/select?a=1");

    InvoiceTitleUrlResult emptyReqResult = service.getSelectTitleUrl((InvoiceSelectTitleUrlRequest) null);
    assertEquals(emptyReqResult.getUrl(), "https://mp.weixin.qq.com/intp/invoice/select?a=1");
  }

  @Test
  public void testScanTitle() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"title_type\":0,\"tax_no\":\"1286715052\",\"addr\":\"abc\",\"title\":\"用户抬头\",\"bank_type\":\"银行\",\"bank_no\":\"62220001\",\"phone\":\"123456\"}");

    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    InvoiceScanTitleResult result = service.scanTitle("https://mp.weixin.qq.com/intp/invoice/usertitlewxa?action=list_auth&invoice_key=abcd");

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue().getUrl(null), "https://api.weixin.qq.com/card/invoice/scantitle");
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(body.get("scan_text").getAsString(),
      "https://mp.weixin.qq.com/intp/invoice/usertitlewxa?action=list_auth&invoice_key=abcd");
    assertEquals(result.getTitleType(), Integer.valueOf(0));
    assertEquals(result.getTitle(), "用户抬头");
    assertEquals(result.getTaxNo(), "1286715052");
    assertEquals(result.getBankType(), "银行");
    assertEquals(result.getBankNo(), "62220001");
    assertEquals(result.getPhone(), "123456");
    assertEquals(result.getAddr(), "abc");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testScanTitleRejectsBlankScanText() throws WxErrorException {
    WxMpMerchantInvoiceService service = new WxMpMerchantInvoiceServiceImpl(
      mock(WxMpService.class), mock(WxMpCardService.class));
    service.scanTitle(" ");
  }
}
