package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAccountBalanceResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAccountCount;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAccountDuration;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAppLicenseInfoResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAutoActiveStatusResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseSupportPolicyQueryResp;
import me.chanjar.weixin.cp.bean.license.account.WxCpTpLicenseBatchShareActiveCodeRequest;
import me.chanjar.weixin.cp.bean.license.account.WxCpTpLicenseBatchShareActiveCodeResp;
import me.chanjar.weixin.cp.bean.license.order.WxCpTpLicensePayJobResp;
import me.chanjar.weixin.cp.bean.license.order.WxCpTpLicensePayJobResultResp;
import me.chanjar.weixin.cp.bean.license.order.WxCpTpLicenseUnionOrderCreateJobRequest;
import me.chanjar.weixin.cp.bean.license.order.WxCpTpLicenseUnionOrderCreateJobResp;
import me.chanjar.weixin.cp.bean.license.order.WxCpTpLicenseUnionOrderDetailResp;
import me.chanjar.weixin.cp.bean.license.order.WxCpTpLicenseUnionOrderJobResultResp;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.constant.WxCpTpConsts;
import me.chanjar.weixin.cp.tp.service.WxCpTpLicenseService;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.BATCH_SHARE_ACTIVE_CODE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.CANCEL_ORDER;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.CREATE_NEW_ORDER_JOB;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.GET_ACCOUNT_BALANCE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.GET_APP_LICENSE_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.GET_AUTO_ACTIVE_STATUS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.GET_UNION_ORDER;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.NEW_ORDER_JOB_RESULT;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.PAY_JOB_RESULT;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.SET_AUTO_ACTIVE_STATUS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.SUBMIT_NEW_ORDER_JOB;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.SUBMIT_PAY_JOB;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.SUPPORT_POLICY_QUERY;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 接口调用许可新增接口与回调事件单元测试.
 */
public class WxCpTpLicenseExtendedServiceTest {

  private WxCpTpServiceApacheHttpClientImpl tpService;
  private WxCpTpConfigStorage configStorage;
  private WxCpTpLicenseService licenseService;

  @BeforeMethod
  public void setUp() throws WxErrorException {
    tpService = Mockito.mock(WxCpTpServiceApacheHttpClientImpl.class);
    configStorage = new WxCpTpDefaultConfigImpl();
    Mockito.when(tpService.getWxCpTpConfigStorage()).thenReturn(configStorage);
    Mockito.when(tpService.getWxCpProviderToken()).thenReturn("provider_tok");
    licenseService = new WxCpTpLicenseServiceImpl(tpService);
  }

  private String url(String path) {
    return configStorage.getApiUrl(path) + "?provider_access_token=provider_tok";
  }

  @Test
  public void testAppLicenseAndAutoActiveAndPolicy() throws WxErrorException {
    Mockito.when(tpService.post(eq(url(GET_APP_LICENSE_INFO)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"license_status\":1,"
        + "\"trail_info\":{\"start_time\":1651752000,\"end_time\":1659700800},\"license_check_time\":1684166400}");
    WxCpTpLicenseAppLicenseInfoResp appInfo = licenseService.getAppLicenseInfo("ww1", "ww_suite", null);
    Assert.assertEquals(appInfo.getLicenseStatus(), Integer.valueOf(1));
    Assert.assertEquals(appInfo.getTrailInfo().getEndTime(), Long.valueOf(1659700800L));

    Mockito.when(tpService.post(eq(url(SET_AUTO_ACTIVE_STATUS)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    Assert.assertTrue(licenseService.setAutoActiveStatus("ww1", 1).success());

    Mockito.when(tpService.post(eq(url(GET_AUTO_ACTIVE_STATUS)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"auto_active_status\":1}");
    Assert.assertEquals(licenseService.getAutoActiveStatus("ww1").getAutoActiveStatus(), Integer.valueOf(1));

    Mockito.when(tpService.post(eq(url(SUPPORT_POLICY_QUERY)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"query_result\":0,\"unsatisfied_reason\":[701090]}");
    WxCpTpLicenseSupportPolicyQueryResp policyResp = licenseService.supportPolicyQuery("ww1");
    Assert.assertEquals(policyResp.getQueryResult(), Integer.valueOf(0));
    Assert.assertEquals(policyResp.getUnsatisfiedReason().get(0), Integer.valueOf(701090));
  }

  @Test
  public void testShareCodeAndCancelOrderAndBalance() throws WxErrorException {
    WxCpTpLicenseBatchShareActiveCodeRequest shareReq = new WxCpTpLicenseBatchShareActiveCodeRequest()
      .setFromCorpId("ww_from")
      .setToCorpId("ww_to")
      .setCorpLinkType(0)
      .setShareList(Collections.singletonList(
        new WxCpTpLicenseBatchShareActiveCodeRequest.ShareItem().setActiveCode("SECRET_ACTIVE_CODE")));
    Assert.assertFalse(shareReq.toString().contains("SECRET_ACTIVE_CODE"));

    Mockito.when(tpService.post(eq(url(BATCH_SHARE_ACTIVE_CODE)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"share_result\":[{\"active_code\":\"SECRET_FAIL_CODE\",\"errcode\":700100,\"errmsg\":\"error\"}]}");
    WxCpTpLicenseBatchShareActiveCodeResp shareResp = licenseService.batchShareActiveCode(shareReq);
    Assert.assertEquals(shareResp.getShareResult().get(0).getActiveCode(), "SECRET_FAIL_CODE");
    Assert.assertFalse(shareResp.toString().contains("SECRET_FAIL_CODE"));

    Mockito.when(tpService.post(eq(url(CANCEL_ORDER)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    Assert.assertTrue(licenseService.cancelOrder("ORD1", "ww1").success());

    Mockito.when(tpService.get(eq(url(GET_ACCOUNT_BALANCE)), Mockito.isNull(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"balance\":1000090}");
    WxCpTpLicenseAccountBalanceResp balanceResp = licenseService.getAccountBalance();
    Assert.assertEquals(balanceResp.getBalance(), Long.valueOf(1000090L));
  }

  @Test
  public void testUnionOrderAndBalancePay() throws WxErrorException {
    WxCpTpLicenseUnionOrderCreateJobRequest req = new WxCpTpLicenseUnionOrderCreateJobRequest()
      .setBuyList(Collections.singletonList(new WxCpTpLicenseUnionOrderCreateJobRequest.BuyInfo()
        .setCorpId("ww1")
        .setAccountCount(WxCpTpLicenseAccountCount.builder().baseCount(10).externalContactCount(5).build())
        .setAccountDuration(WxCpTpLicenseAccountDuration.builder().months(2).days(20).build())
        .setAutoActiveStatus(1)));

    Mockito.when(tpService.post(eq(url(CREATE_NEW_ORDER_JOB)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"jobid\":\"JOB1\",\"invalid_list\":[]}");
    WxCpTpLicenseUnionOrderCreateJobResp jobResp = licenseService.createNewOrderJob(req);
    Assert.assertEquals(jobResp.getJobId(), "JOB1");

    Mockito.when(tpService.post(eq(url(SUBMIT_NEW_ORDER_JOB)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    Assert.assertTrue(licenseService.submitNewOrderJob("JOB1", "buyer1").success());

    Mockito.when(tpService.post(eq(url(NEW_ORDER_JOB_RESULT)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"status\":1,\"order_id\":\"ORD_UNION\"}");
    WxCpTpLicenseUnionOrderJobResultResp jobResult = licenseService.getNewOrderJobResult("JOB1");
    Assert.assertEquals(jobResult.getOrderId(), "ORD_UNION");

    Mockito.when(tpService.post(eq(url(GET_UNION_ORDER)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"order\":{\"order_id\":\"ORD_UNION\",\"order_type\":8,\"order_status\":1,\"price\":10000},"
        + "\"has_more\":0,\"buy_list\":[{\"sub_order_id\":\"SUB1\",\"corpid\":\"ww1\"}]}");
    WxCpTpLicenseUnionOrderDetailResp unionOrder = licenseService.getUnionOrder("ORD_UNION", 100, null);
    Assert.assertEquals(unionOrder.getBuyList().get(0).getSubOrderId(), "SUB1");

    Mockito.when(tpService.post(eq(url(SUBMIT_PAY_JOB)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"jobid\":\"PAY_JOB1\"}");
    WxCpTpLicensePayJobResp payJob = licenseService.submitPayJob("payer1", "ORD_UNION");
    Assert.assertEquals(payJob.getJobId(), "PAY_JOB1");

    Mockito.when(tpService.post(eq(url(PAY_JOB_RESULT)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"status\":3,\"pay_job_result\":{\"errcode\":701160,\"errmsg\":\"fail\",\"fail_corp_list\":[{\"corpid\":\"ww1\",\"errcode\":701129}]}}");
    WxCpTpLicensePayJobResultResp payResult = licenseService.getPayJobResult("PAY_JOB1");
    Assert.assertEquals(payResult.getStatus(), Integer.valueOf(3));
    Assert.assertEquals(payResult.getPayJobResult().getFailCorpList().get(0).getCorpId(), "ww1");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectBlankOrderId() throws WxErrorException {
    licenseService.cancelOrder(" ", null);
  }

  @Test
  public void testAutoActivateCallbackXml() {
    String xml = "<xml>\n" +
      "  <ServiceCorpId><![CDATA[aaaa]]></ServiceCorpId>\n" +
      "  <InfoType><![CDATA[auto_activate]]></InfoType>\n" +
      "  <AuthCorpId><![CDATA[bbbb]]></AuthCorpId>\n" +
      "  <Scene>1</Scene>\n" +
      "  <TimeStamp>1403610513</TimeStamp>\n" +
      "  <AccountList>\n" +
      "    <ActiveCode><![CDATA[SECRET_CODE_1]]></ActiveCode>\n" +
      "    <Type>1</Type>\n" +
      "    <ExpireTime>1700000000</ExpireTime>\n" +
      "    <UserId><![CDATA[USERID1]]></UserId>\n" +
      "    <PreviousStatus>2</PreviousStatus>\n" +
      "    <PreviousActiveCode><![CDATA[SECRET_PREV_1]]></PreviousActiveCode>\n" +
      "  </AccountList>\n" +
      "  <AccountList>\n" +
      "    <ActiveCode><![CDATA[SECRET_CODE_2]]></ActiveCode>\n" +
      "    <Type>2</Type>\n" +
      "    <ExpireTime>1700000001</ExpireTime>\n" +
      "    <UserId><![CDATA[USERID2]]></UserId>\n" +
      "    <PreviousStatus>1</PreviousStatus>\n" +
      "  </AccountList>\n" +
      "</xml>";

    WxCpTpXmlMessage msg = WxCpTpXmlMessage.fromXml(xml);
    Assert.assertEquals(msg.getInfoType(), WxCpTpConsts.InfoType.AUTO_ACTIVATE);
    Assert.assertEquals(msg.getScene(), Integer.valueOf(1));
    Assert.assertNotNull(msg.getLicenseAccountList());
    Assert.assertEquals(msg.getLicenseAccountList().size(), 2);
    Assert.assertEquals(msg.getLicenseAccountList().get(0).getActiveCode(), "SECRET_CODE_1");
    Assert.assertEquals(msg.getLicenseAccountList().get(1).getUserId(), "USERID2");
    Assert.assertFalse(msg.getLicenseAccountList().get(0).toString().contains("SECRET_CODE_1"));
    Assert.assertFalse(msg.getLicenseAccountList().get(0).toString().contains("SECRET_PREV_1"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectTooManyShareActiveCodes() throws WxErrorException {
    List<WxCpTpLicenseBatchShareActiveCodeRequest.ShareItem> items = new ArrayList<>();
    for (int i = 0; i < 1001; i++) {
      items.add(new WxCpTpLicenseBatchShareActiveCodeRequest.ShareItem().setActiveCode("C" + i));
    }
    licenseService.batchShareActiveCode(new WxCpTpLicenseBatchShareActiveCodeRequest()
      .setFromCorpId("ww_from")
      .setToCorpId("ww_to")
      .setShareList(items));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectTooManyUnionOrderBuyItems() throws WxErrorException {
    List<WxCpTpLicenseUnionOrderCreateJobRequest.BuyInfo> buyList = new ArrayList<>();
    for (int i = 0; i < 11; i++) {
      buyList.add(new WxCpTpLicenseUnionOrderCreateJobRequest.BuyInfo().setCorpId("ww" + i));
    }
    licenseService.createNewOrderJob(new WxCpTpLicenseUnionOrderCreateJobRequest().setBuyList(buyList));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidUnionOrderLimitZero() throws WxErrorException {
    licenseService.getUnionOrder("ORD_UNION", 0, null);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidUnionOrderLimitOver1000() throws WxErrorException {
    licenseService.getUnionOrder("ORD_UNION", 1001, null);
  }
}
