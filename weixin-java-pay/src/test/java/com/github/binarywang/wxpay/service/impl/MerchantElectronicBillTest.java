package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.merchanttransfer.ElectronicBillApplyRequest;
import com.github.binarywang.wxpay.bean.merchanttransfer.ElectronicBillResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MerchantTransferService;
import java.io.File;
import java.io.InputStream;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class MerchantElectronicBillTest {
  private static final String BASE = "https://api.test/prefix";
  private static final String CREATED = "2026-01-01T01:02:03.120+08:00";
  private TestClient pay;
  private MerchantTransferService service;

  private static class TestClient extends WxPayServiceApacheHttpImpl {
    private String expectedUrl;
    private String expectedBody;
    private String response;

    @Override
    public InputStream downloadV3(String url) {
      throw new AssertionError("Validation must precede download");
    }

    @Override
    public String getPayBaseUrl() {
      return BASE;
    }

    @Override
    public String getV3(String url) {
      assertEquals(url, expectedUrl);
      assertNull(expectedBody);
      return response;
    }

    @Override
    public String postV3(String url, String body) {
      assertEquals(url, expectedUrl);
      assertNotNull(expectedBody);
      assertEquals(body, expectedBody);
      return response;
    }
  }

  @BeforeMethod
  public void setUp() {
    pay = new TestClient();
    service = new MerchantTransferServiceImpl(pay);
  }

  @Test
  public void applyByMerchantNumber() throws Exception {
    pay.expectedUrl = BASE + "/v3/fund-app/mch-transfer/elecsign/out-bill-no";
    pay.expectedBody = "{\"out_bill_no\":\"order-001\"}";
    pay.response = "{\"state\":\"GENERATING\",\"create_time\":\"" + CREATED + "\"}";
    ElectronicBillResult result = service.applyElectronicBill(new ElectronicBillApplyRequest().setOutBatchNo("order-001"));
    assertEquals(result.getSignatureStatus(), "GENERATING");
    assertEquals(result.getCreateTime(), CREATED);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectMissingMerchantOrder() throws Exception {
    service.applyElectronicBill(null);
  }

  @Test
  public void queryByMerchantNumber() throws Exception {
    pay.expectedUrl = BASE + "/v3/fund-app/mch-transfer/elecsign/out-bill-no/abc%2F%2B%3F";
    pay.response = "{\"state\":\"FAILED\",\"update_time\":\"" + CREATED + "\"}";
    ElectronicBillResult result = service.queryElectronicBill("abc/+?");
    assertEquals(result.getSignatureStatus(), "FAILED");
    assertEquals(result.getUpdateTime(), CREATED);
  }

  @Test
  public void applyByWechatNumber() throws Exception {
    pay.expectedUrl = BASE + "/v3/fund-app/mch-transfer/elecsign/transfer-bill-no";
    pay.expectedBody = "{\"transfer_bill_no\":\"000001\"}";
    pay.response = "{\"state\":\"FINISHED\",\"create_time\":\"" + CREATED + "\"}";
    ElectronicBillResult result = service.applyElectronicBillByTransferBillNo("000001");
    assertEquals(result.getSignatureStatus(), "FINISHED");
    assertEquals(result.getCreateTime(), CREATED);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectMissingWechatNumber() throws Exception {
    service.applyElectronicBillByTransferBillNo(" ");
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectUnsupportedClient() throws Exception {
    new MerchantTransferServiceImpl(new WxPayServiceJoddHttpImpl()).applyElectronicBillByTransferBillNo("000001");
  }

  @Test
  public void queryByWechatNumber() throws Exception {
    String download = "https://api.mch.weixin.qq.com/v3/transferbilldownload/file?token=placeholder";
    pay.expectedUrl = BASE + "/v3/fund-app/mch-transfer/elecsign/transfer-bill-no/001%2B%23";
    pay.response = "{\"state\":\"FINISHED\",\"hash_type\":\"SHA256\",\"hash_value\":\"example\","
        + "\"update_time\":\"" + CREATED + "\",\"download_url\":\"" + download + "\"}";
    ElectronicBillResult result = service.queryElectronicBillByTransferBillNo("001+#");
    assertEquals(result.getSignatureStatus(), "FINISHED");
    assertEquals(result.getHashType(), "SHA256");
    assertEquals(result.getHashValue(), "example");
    assertEquals(result.getDownloadUrl(), download);
    assertFalse(result.toString().contains("placeholder"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectLongWechatNumber() throws Exception {
    service.queryElectronicBillByTransferBillNo(new String(new char[65]).replace((char) 0, '1'));
  }

  @Test
  public void validateReceiptBeforeDownloading() throws Exception {
    String url = "https://api.mch.weixin.qq.com/v3/transferdownload/signfile?token=placeholder";
    ElectronicBillResult invalidHost = ElectronicBillResult.builder().signatureStatus("FINISHED").downloadUrl(url)
      .hashType("SHA256").hashValue(new String(new char[64]).replace((char) 0, '0')).build();
    for (ElectronicBillResult bill : new ElectronicBillResult[]{
      ElectronicBillResult.builder().signatureStatus("GENERATING").build(),
      ElectronicBillResult.builder().signatureStatus("FINISHED").downloadUrl(url).hashType("OTHER").hashValue("a").build(),
      invalidHost.setDownloadUrl("https://api.mch.weixin.qq.com.example.org/?token=placeholder")}) {
      try {
        service.downloadElectronicBill(bill, new File("unused.pdf"));
        fail("Invalid receipt must be rejected");
      } catch (WxPayException e) {
        assertFalse(e.getMessage().contains("placeholder"));
      }
    }
  }
}
