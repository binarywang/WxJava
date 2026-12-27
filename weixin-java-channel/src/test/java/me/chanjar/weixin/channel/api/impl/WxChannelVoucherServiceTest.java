package me.chanjar.weixin.channel.api.impl;

import me.chanjar.weixin.channel.config.impl.WxChannelDefaultConfigImpl;
import com.sun.net.httpserver.HttpServer;
import me.chanjar.weixin.channel.bean.voucher.*;
import me.chanjar.weixin.common.error.WxErrorException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxChannelVoucherServiceTest {
  private static final String BASE = "/channels/ec/voucher/";
  private HttpServer server;
  private WxChannelServiceImpl channel;
  private volatile String request;
  private volatile String body;
  private volatile String response;

  @BeforeMethod
  public void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      try {
        request = exchange.getRequestMethod() + " " + exchange.getRequestURI();
        body = IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8);
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
      } finally {
        exchange.close();
      }
    });
    server.start();
    WxChannelDefaultConfigImpl config = new WxChannelDefaultConfigImpl();
    config.setApiHostUrl("http://127.0.0.1:" + server.getAddress().getPort());
    config.updateAccessToken("test", 7200);
    channel = new WxChannelServiceImpl();
    channel.setConfig(config);
  }

  @AfterMethod(alwaysRun = true)
  public void stop() throws IOException {
    if (server != null) {
      server.stop(0);
    }
    if (channel != null && channel.getRequestHttpClient() != null) {
      channel.getRequestHttpClient().close();
    }
  }

  private void verifyPost(String path, String json) {
    assertEquals(request, "POST " + BASE + path + "?access_token=test");
    assertEquals(GsonParser.parse(body), GsonParser.parse(json));
  }

  @Test
  public void uploadPartialSuccess() throws Exception {
    response = "{\"errcode\":10001,\"success_codes\":[\"A\"],\"fail_codes\":[{\"code\":\"B\",\"errcode\":111}]}";
    VoucherUploadParam param = new VoucherUploadParam();
    param.setProductId("01");
    param.setSkuId("02");
    param.setCodes(Arrays.asList("A", "B"));
    VoucherUploadResponse result = channel.getVoucherService().uploadVoucherCode(param);
    verifyPost("codes/upload", "{\"product_id\":\"01\",\"sku_id\":\"02\",\"codes\":[\"A\",\"B\"]}");
    assertEquals(result.getErrCode(), 10001);
    assertEquals(result.getSuccessCodes().get(0), "A");
    assertEquals(result.getFailCodes().get(0).getErrcode().intValue(), 111);
  }

  @Test
  public void detail() throws Exception {
    response = "{\"errcode\":0,\"voucher\":{\"telphone_no\":\"test-phone\",\"union_id\":\"u\"}}";
    VoucherCode code = new VoucherCode();
    code.setEncryptedCode("abc+/=");
    Voucher voucher = channel.getVoucherService().getVoucher(code).getVoucher();
    verifyPost("get", "{\"encrypted_code\":\"abc+/=\"}");
    assertEquals(voucher.getTelPhoneNo(), "test-phone");
    assertEquals(voucher.getUnionId(), "u");
  }

  @Test
  public void firstPage() throws Exception {
    response = "{\"errcode\":0,\"voucher_list\":[{\"status\":5}],\"page_ctx\":\"next\"}";
    VoucherListParam param = new VoucherListParam();
    param.setOpenId("u");
    param.setPageSize(20);
    VoucherListResponse result = channel.getVoucherService().getVoucherList(param);
    verifyPost("get_list", "{\"openid\":\"u\",\"page_size\":20,\"page_ctx\":\"\"}");
    assertEquals(result.getPageCtx(), "next");
    assertEquals(result.getVoucherList().get(0).getStatus().intValue(), 5);
  }

  @Test
  public void consumeMultipleUses() throws Exception {
    response = "{\"errcode\":0,\"voucher_list\":[{\"code\":\"01\",\"status\":2}]}";
    VoucherConsumeParam param = new VoucherConsumeParam();
    param.setConsumeRequestNo("no1");
    param.setConsumeChannel(2);
    param.setCodes(Arrays.asList("01", "01"));
    param.setSkuId("sku");
    VoucherOperationResponse result = channel.getVoucherService().consumeVoucher(param);
    verifyPost("consume", "{\"consume_request_no\":\"no1\",\"consume_channel\":2,"
      + "\"codes\":[\"01\",\"01\"],\"sku_id\":\"sku\"}");
    assertEquals(result.getVoucherList().get(0).getStatus().intValue(), 2);
  }

  @Test
  public void revokeFailureDetails() throws Exception {
    response = "{\"errcode\":10027061,\"fail_voucher_list\":[{\"code\":\"01\",\"ret_code\":\"locked\"}]}";
    VoucherCode code = new VoucherCode();
    code.setCode("01");
    code.setSkuId("sku");
    VoucherRevokeParam param = new VoucherRevokeParam();
    param.setRevokeRequestNo("rev");
    param.setConsumeRequestNo("no1");
    param.setRevokeVouchers(Arrays.asList(code));
    VoucherOperationResponse result = channel.getVoucherService().revokeVoucher(param);
    verifyPost("revoke", "{\"revoke_request_no\":\"rev\",\"consume_request_no\":\"no1\","
      + "\"reovke_vouchers\":[{\"code\":\"01\",\"sku_id\":\"sku\"}]}");
    assertFalse(result.isSuccess());
    assertEquals(result.getFailVoucherList().get(0).getRetCode(), "locked");
  }

  @Test
  public void billList() throws Exception {
    response = "{\"errcode\":0,\"bill_list\":[{\"mch_settle_amount\":900,\"refund_time\":2200000000}]}";
    VoucherBillListParam param = new VoucherBillListParam();
    param.setProductId("01");
    param.setBillDate("2026-01-15");
    param.setPageSize(30);
    param.setPageCtx("next");
    VoucherBillListResponse.Bill bill = channel.getVoucherService().getVoucherBillList(param).getBillList().get(0);
    verifyPost("get_bill_list", "{\"product_id\":\"01\",\"bill_date\":\"2026-01-15\","
      + "\"page_size\":30,\"page_ctx\":\"next\"}");
    assertEquals(bill.getMchSettleAmount().longValue(), 900L);
    assertEquals(bill.getRefundTime().longValue(), 2200000000L);
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void propagateUnrelatedErrors() throws Exception {
    response = "{\"errcode\":10027061,\"errmsg\":\"locked\"}";
    VoucherCode code = new VoucherCode();
    code.setEncryptedCode("abc");
    channel.getVoucherService().getVoucher(code);
  }
}
