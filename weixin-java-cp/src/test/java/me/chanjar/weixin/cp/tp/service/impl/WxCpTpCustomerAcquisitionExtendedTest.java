package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpExternalContactService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpExternalContactServiceImpl;
import me.chanjar.weixin.cp.bean.external.acquisition.WxCpCustomerAcquisitionCompAuthInfo;
import me.chanjar.weixin.cp.bean.external.acquisition.WxCpCustomerAcquisitionCreateOnceKeyResult;
import me.chanjar.weixin.cp.bean.external.acquisition.WxCpCustomerAcquisitionPermitResult;
import me.chanjar.weixin.cp.bean.external.acquisition.WxCpTpCustomerAcquisitionBillListRequest;
import me.chanjar.weixin.cp.bean.external.acquisition.WxCpTpCustomerAcquisitionBillListResult;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ExternalContact.CUSTOMER_ACQUISITION_APP_GET_PERMIT;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ExternalContact.CUSTOMER_ACQUISITION_CREATE_ONCE_KEY;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ExternalContact.CUSTOMER_ACQUISITION_GET_COMP_AUTH_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CUSTOMER_ACQUISITION_GET_BILL_LIST;

/**
 * 获客助手组件及客户可建联成员接口单元测试.
 */
public class WxCpTpCustomerAcquisitionExtendedTest {

  private WxCpTpServiceImpl tpService;
  private WxCpTpDefaultConfigImpl tpConfig;
  private WxCpService cpService;
  private WxCpDefaultConfigImpl cpConfig;
  private WxCpExternalContactService externalContactService;

  @BeforeMethod
  public void setUp() {
    tpService = Mockito.spy(new WxCpTpServiceImpl());
    tpConfig = new WxCpTpDefaultConfigImpl();
    tpService.setWxCpTpConfigStorage(tpConfig);

    cpService = Mockito.mock(WxCpService.class);
    cpConfig = new WxCpDefaultConfigImpl();
    Mockito.when(cpService.getWxCpConfigStorage()).thenReturn(cpConfig);
    externalContactService = new WxCpExternalContactServiceImpl(cpService);
  }

  @Test
  public void testGetCustomerAcquisitionBillList() throws WxErrorException {
    WxCpTpCustomerAcquisitionBillListRequest req = new WxCpTpCustomerAcquisitionBillListRequest()
      .setBeginTime(1605171726L)
      .setEndTime(1605172726L)
      .setAuthCorpId("ww1")
      .setLimit(10);
    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"next_cursor\":\"c1\",\"bill_list\":[{\"timestamp\":1605171726,\"link_id\":\"lnk1\",\"state\":\"s1\",\"price\":30000}]}")
      .when(tpService).post(tpConfig.getApiUrl(CUSTOMER_ACQUISITION_GET_BILL_LIST), req.toJson());

    WxCpTpCustomerAcquisitionBillListResult resp = tpService.getCustomerAcquisitionBillList(req);
    Assert.assertEquals(resp.getNextCursor(), "c1");
    Assert.assertEquals(resp.getBillList().get(0).getPrice(), Long.valueOf(30000L));
    Assert.assertFalse(resp.toString().contains("lnk1"));
    Assert.assertFalse(resp.toString().contains("30000"));
    String itemStr = resp.getBillList().get(0).toString();
    Assert.assertFalse(itemStr.contains("lnk1"));
    Assert.assertFalse(itemStr.contains("s1"));
    Assert.assertFalse(itemStr.contains("30000"));
  }

  @Test
  public void testCompAuthCreateOnceKeyAndGetPermit() throws WxErrorException {
    Mockito.when(cpService.post(cpConfig.getApiUrl(CUSTOMER_ACQUISITION_CREATE_ONCE_KEY), "{\"link_id\":\"lnk1\",\"key_num\":2}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"keys\":[\"SECRET_ONCE_KEY_1\",\"SECRET_ONCE_KEY_2\"]}");
    WxCpCustomerAcquisitionCreateOnceKeyResult keyResp = externalContactService.customerAcquisitionCreateOnceKey("lnk1", 2);
    Assert.assertEquals(keyResp.getKeys().size(), 2);
    Assert.assertFalse(keyResp.toString().contains("SECRET_ONCE_KEY_1"));

    Mockito.when(cpService.post(cpConfig.getApiUrl(CUSTOMER_ACQUISITION_GET_COMP_AUTH_INFO), "{}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"pay_mode\":1,\"price\":300,\"link_auth_mode\":1,\"auth_apps\":[{\"agentid\":1000030}]}");
    WxCpCustomerAcquisitionCompAuthInfo authInfo = externalContactService.customerAcquisitionGetCompAuthInfo();
    Assert.assertEquals(authInfo.getPayMode(), Integer.valueOf(1));
    Assert.assertEquals(authInfo.getAuthApps().get(0).getAgentId(), Integer.valueOf(1000030));
    Assert.assertFalse(authInfo.toString().contains("300"));

    Mockito.when(cpService.get(cpConfig.getApiUrl(CUSTOMER_ACQUISITION_APP_GET_PERMIT), null))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"user_list\":[\"jack\",\"rose\"],\"department_list\":[1],\"tag_list\":[2]}");
    WxCpCustomerAcquisitionPermitResult permit = externalContactService.customerAcquisitionAppGetPermit();
    Assert.assertEquals(permit.getUserList(), Arrays.asList("jack", "rose"));
    Assert.assertEquals(permit.getDepartmentList(), Arrays.asList(1L));
    Assert.assertEquals(permit.getTagList(), Arrays.asList(2L));
    Assert.assertFalse(permit.toString().contains("jack"));
    Assert.assertFalse(permit.toString().contains("rose"));
  }

  @Test
  public void testSanitizeExceptionInCreateOnceKey() throws WxErrorException {
    Mockito.when(cpService.post(cpConfig.getApiUrl(CUSTOMER_ACQUISITION_CREATE_ONCE_KEY), "{\"link_id\":\"lnk1\"}"))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40001).errorMsg("SECRET_RESPONSE_BODY").build()));
    try {
      externalContactService.customerAcquisitionCreateOnceKey("lnk1", null);
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 40001);
      Assert.assertFalse(e.getMessage().contains("SECRET_RESPONSE_BODY"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectBlankLinkId() throws WxErrorException {
    externalContactService.customerAcquisitionCreateOnceKey(" ", 1);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidBillListReq() throws WxErrorException {
    tpService.getCustomerAcquisitionBillList(new WxCpTpCustomerAcquisitionBillListRequest());
  }
}
