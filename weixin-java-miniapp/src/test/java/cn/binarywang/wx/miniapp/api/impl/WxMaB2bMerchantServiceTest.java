package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaB2bService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.b2b.*;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaB2bMerchantServiceTest {
  private final WxMaService client = mock(WxMaService.class);
  private final WxMaB2bService service = new WxMaB2bServiceImpl(client);

  @Test
  public void registerMerchant() throws Exception {
    WxMaB2bRegisterMerchantRequest request = new WxMaB2bRegisterMerchantRequest()
      .setAccountInfo(new WxMaB2bRegisterMerchantRequest.AccountInfo()
        .setAccountBank("bank"))
      .setContactInfo(new WxMaB2bRegisterMerchantRequest.ContactInfo()
        .setContactName("test"))
      .setMerchantShortname("test")
      .setOrganizationType(1)
      .setIgnoreSameEntity(false)
      .setLaunchPollTask(true)
      .setQualification(new WxMaB2bRegisterMerchantRequest.Qualification()
        .setQualifications("[\"id\"]"));
    when(client.post("https://api.weixin.qq.com/retail/B2b/retailregistermch",
      "{\"account_info\":{\"account_bank\":\"bank\"},\"contact_info\":{\"contact_name\":\"test\"},"
      + "\"merchant_shortname\":\"test\",\"organization_type\":1,"
      + "\"ignore_same_entity\":false,\"launch_poll_task\":true,"
      + "\"qualification\":{\"qualifications\":\"[\\\"id\\\"]\"}}"))
      .thenReturn("{\"errcode\":0,\"order_no\":\"registration\"}");
    assertEquals(service.registerMerchant(request).getOrderNo(), "registration");
  }

  @Test
  public void uploadMerchantFile() throws Exception {
    WxMaB2bUploadMerchantFileRequest request = new WxMaB2bUploadMerchantFileRequest()
      .setFileName("test.png")
      .setFile("YWJj");
    when(client.post("https://api.weixin.qq.com/retail/B2b/retailuploadmchfile",
      "{\"file_name\":\"test.png\",\"file\":\"YWJj\"}"))
      .thenReturn("{\"errcode\":0,\"file_id\":\"image\"}");
    assertEquals(service.uploadMerchantFile(request).getFileId(), "image");
  }

  @Test
  public void getRegistrationOrder() throws Exception {
    WxMaB2bGetRegistrationOrderRequest request = new WxMaB2bGetRegistrationOrderRequest()
      .setPageIndex(0)
      .setPageSize(20);
    when(client.post("https://api.weixin.qq.com/retail/B2b/retailgetmchorder",
      "{\"page_index\":0,\"page_size\":20}"))
      .thenReturn("{\"errcode\":0,"
      + "\"list\":[{\"inner_resp\":{\"sub_merchant_registration_status\":{\"audit_detail\":[{\"rejec"
      + "t_reason\":\"missing\"}]}}}]}");
    assertEquals(service.getRegistrationOrder(request).getList().get(0).getInnerResp().getSubMerchantRegistrationStatus().getAuditDetail().get(0).getRejectReason(), "missing");
  }

  @Test
  public void registerBankTransfer() throws Exception {
    WxMaB2bRegisterBankTransferRequest request = new WxMaB2bRegisterBankTransferRequest()
      .setOutRegistrationId("reg");
    when(client.post("https://api.weixin.qq.com/retail/B2b/registeronlywqf",
      "{\"out_registration_id\":\"reg\"}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.registerBankTransfer(request).getErrcode().intValue(), 0);
  }

  @Test
  public void createBankTransferLink() throws Exception {
    WxMaB2bCreateBankTransferLinkRequest request = new WxMaB2bCreateBankTransferLinkRequest()
      .setRequestNo("req");
    when(client.post("https://api.weixin.qq.com/retail/B2b/createwqflink",
      "{\"request_no\":\"req\"}"))
      .thenReturn("{\"errcode\":0,\"url\":\"link\"}");
    assertEquals(service.createBankTransferLink(request).getUrl(), "link");
  }

  @Test
  public void getMerchantInfo() throws Exception {
    when(client.post("https://api.weixin.qq.com/retail/B2b/getmchinfo",
      "{}"))
      .thenReturn("{\"errcode\":0,\"mch_list\":[{\"sub_mchid\":\"merchant\"}]}");
    assertEquals(service.getMerchantInfo().getMchList().get(0).getSubMchid(), "merchant");
  }

  @Test
  public void setProfitRate() throws Exception {
    WxMaB2bSetProfitRateRequest request = new WxMaB2bSetProfitRateRequest()
      .setSubMchid("merchant")
      .setProfitRate(40);
    when(client.post("https://api.weixin.qq.com/retail/B2b/setmchprofitrate",
      "{\"sub_mchid\":\"merchant\",\"profit_rate\":40}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.setProfitRate(request).getErrcode().intValue(), 0);
  }

  @Test
  public void updateBankTransferFee() throws Exception {
    WxMaB2bUpdateBankTransferFeeRequest request = new WxMaB2bUpdateBankTransferFeeRequest()
      .setSubMchid("merchant")
      .setCertifiedChargeFeeNumerator(10);
    when(client.post("https://api.weixin.qq.com/retail/B2b/updatewqfchargefee",
      "{\"sub_mchid\":\"merchant\",\"certified_charge_fee_numerator\":10}"))
      .thenReturn("{\"errcode\":0,\"certified_charge_fee_numerator\":10}");
    assertEquals(service.updateBankTransferFee(request).getCertifiedChargeFeeNumerator().intValue(), 10);
  }

  @Test
  public void getBankTransferFee() throws Exception {
    WxMaB2bGetBankTransferFeeRequest request = new WxMaB2bGetBankTransferFeeRequest()
      .setSubMchid("merchant");
    when(client.post("https://api.weixin.qq.com/retail/B2b/getwqfchargefee",
      "{\"sub_mchid\":\"merchant\"}"))
      .thenReturn("{\"errcode\":0,\"uncertified_charge_fee_numerator\":20,"
        + "\"effect_time\":\"2026-01-01T00:00:00+08:00\",\"expire_time\":\"2027-01-01T00:00:00+08:00\"}");
    WxMaB2bUpdateBankTransferFeeResponse fee = service.getBankTransferFee(request);
    assertEquals(fee.getUncertifiedChargeFeeNumerator().intValue(), 20);
    assertEquals(fee.getEffectTime(), "2026-01-01T00:00:00+08:00");
    assertEquals(fee.getExpireTime(), "2027-01-01T00:00:00+08:00");
  }
}
