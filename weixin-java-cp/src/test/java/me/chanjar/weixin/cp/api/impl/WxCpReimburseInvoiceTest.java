package me.chanjar.weixin.cp.api.impl;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceBatch;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceInfo;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceItem;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceReimburseStatus;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpReimburseInvoiceTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  private WxCpInvoiceItem item() {
    return new WxCpInvoiceItem().setCardId("card").setEncryptCode("code");
  }

  @Test
  public void readsSingleInvoiceAndExactAmounts() throws Exception {
    assertTrue(new WxCpServiceImpl().getReimburseInvoiceService() instanceof WxCpReimburseInvoiceServiceImpl);
    String url = "https://api.test/cgi-bin/card/invoice/reimburse/getinvoiceinfo";
    when(cp.post(url, "{\"card_id\":\"card\",\"encrypt_code\":\"code\"}")).thenReturn("{\"errcode\":0,"
      + "\"card_id\":\"card\",\"begin_time\":100,\"end_time\":4102444800,\"openid\":\"user\",\"type\":\"invoice\","
      + "\"payee\":\"vendor\",\"detail\":\"detail\",\"user_info\":{\"fee\":4000000000,\"fee_without_tax\":3900000000,"
      + "\"tax\":100000000,\"billing_no\":\"00001\",\"billing_code\":\"00002\",\"billing_time\":150,"
      + "\"trip_pdf_url\":\"attachment\",\"reimburse_status\":\"INVOICE_REIMBURSE_INIT\","
      + "\"buyer_number\":\"buyer\",\"seller_bank_account\":\"bank\",\"info\":[{\"name\":\"item\","
      + "\"num\":0.125,\"price\":123.40,\"unit\":\"kg\"}]}}");
    WxCpInvoiceInfo result = new WxCpReimburseInvoiceServiceImpl(cp).getInvoiceInfo(item());
    assertEquals(result.getOpenId(), "user");
    assertEquals(result.getEndTime().longValue(), 4102444800L);
    WxCpInvoiceInfo.UserInfo user = result.getUserInfo();
    assertEquals(user.getFee().longValue(), 4000000000L);
    assertEquals(user.getFeeWithoutTax() + user.getTax(), user.getFee().longValue());
    assertEquals(user.getBillingNo(), "00001");
    assertEquals(user.getBillingCode(), "00002");
    assertEquals(user.getTripPdfUrl(), "attachment");
    assertEquals(user.getBuyerNumber(), "buyer");
    assertEquals(user.getSellerBankAccount(), "bank");
    assertEquals(user.getInfo().get(0).getNum(), new BigDecimal("0.125"));
    assertEquals(user.getInfo().get(0).getPrice(), new BigDecimal("123.40"));
  }

  @Test
  public void redactsFailuresButKeepsErrorCode() throws Exception {
    when(cp.post(anyString(), anyString())).thenReturn("{\"errcode\":48002,\"errmsg\":\"private-data\"}");
    try {
      new WxCpReimburseInvoiceServiceImpl(cp).getInvoiceInfo(item());
      fail("Expected permission error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 48002);
      assertFalse(e.getMessage().contains("private-data"));
      assertNull(e.getCause());
    }
  }

  @Test
  public void readsBatchFromItemList() throws Exception {
    String url = "https://api.test/cgi-bin/card/invoice/reimburse/getinvoiceinfobatch";
    when(cp.post(url, "{\"item_list\":[{\"card_id\":\"card\",\"encrypt_code\":\"code\"}]}"))
      .thenReturn("{\"errcode\":0,\"item_list\":[{\"card_id\":\"card\",\"user_info\":{\"order_id\":\"0003\","
        + "\"check_code\":\"01\",\"reimburse_status\":\"INVOICE_REIMBURSE_LOCK\"}}]}");
    WxCpInvoiceBatch batch = new WxCpReimburseInvoiceServiceImpl(cp).getInvoiceBatch(Collections.singletonList(item()));
    WxCpInvoiceInfo invoice = batch.getItemList().get(0);
    assertEquals(invoice.getCardId(), "card");
    assertNull(invoice.getBeginTime());
    assertEquals(invoice.getUserInfo().getCheckCode(), "01");
    assertEquals(invoice.getUserInfo().getOrderId(), "0003");
    assertEquals(invoice.getUserInfo().getReimburseStatus(), "INVOICE_REIMBURSE_LOCK");
  }

  @Test
  public void sendsEachDocumentedStatusWithCardAndCode() throws Exception {
    String url = "https://api.test/cgi-bin/card/invoice/reimburse/updateinvoicestatus";
    WxCpReimburseInvoiceServiceImpl service = new WxCpReimburseInvoiceServiceImpl(cp);
    WxCpInvoiceItem invoice = item();
    for (String status : new String[]{"INVOICE_REIMBURSE_LOCK", "INVOICE_REIMBURSE_INIT", "INVOICE_REIMBURSE_CLOSURE"}) {
      when(cp.post(url, "{\"card_id\":\"card\",\"encrypt_code\":\"code\",\"reimburse_status\":\"" + status + "\"}"))
        .thenReturn("{\"errcode\":0}");
      assertTrue(service.updateInvoiceStatus(invoice, WxCpInvoiceReimburseStatus.valueOf(status)).success());
    }
  }

  @Test
  public void submitsOneTransactionWithOpenIdAndInvoiceList() throws Exception {
    String url = "https://api.test/cgi-bin/card/invoice/reimburse/updatestatusbatch";
    String body = "{\"openid\":\"member\",\"reimburse_status\":\"INVOICE_REIMBURSE_LOCK\",\"invoice_list\":["
      + "{\"card_id\":\"card\",\"encrypt_code\":\"code\"},{\"card_id\":\"card2\",\"encrypt_code\":\"code2\"}]}";
    when(cp.post(url, body)).thenReturn("{\"errcode\":0}");
    WxCpInvoiceItem second = new WxCpInvoiceItem().setCardId("card2").setEncryptCode("code2");
    assertTrue(new WxCpReimburseInvoiceServiceImpl(cp).updateStatusBatch("member",
      WxCpInvoiceReimburseStatus.INVOICE_REIMBURSE_LOCK, Arrays.asList(item(), second)).success());
    verify(cp, times(1)).post(anyString(), anyString());
  }

  @Test
  public void doesNotSplitBatchOnFailure() throws Exception {
    when(cp.post(anyString(), anyString())).thenReturn("{\"errcode\":40003,\"errmsg\":\"private-invoice\"}");
    try {
      new WxCpReimburseInvoiceServiceImpl(cp).updateStatusBatch("member",
        WxCpInvoiceReimburseStatus.INVOICE_REIMBURSE_INIT, Collections.singletonList(item()));
      fail("Expected batch failure");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40003);
      assertFalse(e.getMessage().contains("private-invoice"));
      verify(cp, times(1)).post(anyString(), anyString());
    }
  }
}
