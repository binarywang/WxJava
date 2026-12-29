package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bBatchCreateRetailRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bBatchCreateRetailResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailInfoRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailInfoResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailMessageListRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailMessageListResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailOpenidListResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bRetailBusinessApplyRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bRetailNotifyBusinessRequest;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

/** {@link WxMaB2bStoreAssistantServiceImpl} 单元测试。 */
public class WxMaB2bStoreAssistantServiceImplTest {

  private static final String RETAIL_BUSINESS_APPLY_URL =
      "https://api.weixin.qq.com/wxa/business/retailbusinessapply";
  private static final String BATCH_CREATE_RETAIL_URL =
      "https://api.weixin.qq.com/wxa/business/batchcreateretail";
  private static final String GET_RETAIL_INFO_URL =
      "https://api.weixin.qq.com/wxa/business/getretailinfo";
  private static final String GET_RETAIL_OPENID_LIST_URL =
      "https://api.weixin.qq.com/wxa/business/getretailopenidlist";
  private static final String RETAIL_NOTIFY_BUSINESS_URL =
      "https://api.weixin.qq.com/wxa/business/retailnotifybusiness";
  private static final String GET_RETAIL_MESSAGE_LIST_URL =
      "https://api.weixin.qq.com/wxa/business/getretailmessagelist";

  @Test
  public void testRetailBusinessApply() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(RETAIL_BUSINESS_APPLY_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaB2bRetailBusinessApplyRequest request =
        new WxMaB2bRetailBusinessApplyRequest()
            .setGoodsTypeList(Arrays.asList("食品", "其他"))
            .setGoodsSaleList(Arrays.asList("杂货店", "便利店"))
            .setCoverNum("0-5千")
            .setServiceList(Collections.singletonList("门店订货"))
            .setDescription("使用订货功能，线上下单、配送到店，支持查看活动信息及订货")
            .setContactName("张三")
            .setContactPhone("13712345678")
            .setContactEmail("zhangsan@qq.com");

    WxMaBaseResponse result =
        new WxMaB2bStoreAssistantServiceImpl(service).retailBusinessApply(request);
    assertEquals(result.getErrcode().intValue(), 0);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(RETAIL_BUSINESS_APPLY_URL));
    assertFalse(request.toString().contains("13712345678"));
    assertFalse(request.toString().contains("zhangsan@qq.com"));
    assertFalse(request.toString().contains("张三"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(RETAIL_BUSINESS_APPLY_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("cover_num").getAsString(), "0-5千");
    assertEquals(sent.get("contact_phone").getAsString(), "13712345678");
  }

  @Test
  public void testRetailBusinessApplyErrorSanitized() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(RETAIL_BUSINESS_APPLY_URL), anyString()))
        .thenReturn("{\"errcode\":9404207,\"errmsg\":\"无效的联系人手机号 13712345678\"}");
    try {
      new WxMaB2bStoreAssistantServiceImpl(service)
          .retailBusinessApply(
              new WxMaB2bRetailBusinessApplyRequest().setContactPhone("13712345678"));
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 9404207);
      assertFalse(e.getMessage().contains("13712345678"));
    }
  }

  @Test
  public void testServiceInstanceCached() {
    WxMaServiceImpl service = new WxMaServiceImpl();
    assertSame(service.getB2bStoreAssistantService(), service.getB2bStoreAssistantService());
  }

  @Test
  public void testBatchCreateRetail() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(BATCH_CREATE_RETAIL_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"num_success\":1,\"num_failure\":1,"
                + "\"failure_record_list\":[{\"mobile_phone\":\"13800000001\","
                + "\"registration_number\":\"914400000001\",\"failure_code\":2}]}");

    WxMaB2bBatchCreateRetailRequest.RetailInfo info =
        new WxMaB2bBatchCreateRetailRequest.RetailInfo()
            .setMobilePhone("13800000000")
            .setRetailName("张三便利店")
            .setRetailType("便利店")
            .setAddressProvince("广东省")
            .setAddressCity("广州市")
            .setAddressRegion("海珠区")
            .setAddressStreet("新港中路397号")
            .setRegistrationNumber("914400000000")
            .setBizName("广州张三便利店")
            .setCorporationName("张三")
            .setLatitude(new BigDecimal("23.0996132"))
            .setLongitude(new BigDecimal("113.32531"))
            .setBusinessType(Arrays.asList("食品饮料"));

    WxMaB2bBatchCreateRetailRequest request =
        new WxMaB2bBatchCreateRetailRequest().setRetailInfoList(Collections.singletonList(info));

    WxMaB2bBatchCreateRetailResult result =
        new WxMaB2bStoreAssistantServiceImpl(service).batchCreateRetail(request);
    assertEquals(result.getNumSuccess().intValue(), 1);
    assertEquals(result.getNumFailure().intValue(), 1);
    assertEquals(result.getFailureRecordList().get(0).getFailureCode().intValue(), 2);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(BATCH_CREATE_RETAIL_URL));
    assertFalse(request.toString().contains("13800000000"));
    assertFalse(request.toString().contains("914400000000"));
    assertFalse(result.toString().contains("13800000001"));
  }

  @Test
  public void testGetRetailInfoTopLevelAndInfoList() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_RETAIL_INFO_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"info\":[{\"mobile_phone\":\"13800000002\","
                + "\"retail_name\":\"李四便利店\",\"identification\":\"914400000002\","
                + "\"legal_person_name\":\"李四\",\"openid\":\"o-admin\",\"status\":1}]}")
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"mobile_phone\":\"13800000003\","
                + "\"retail_name\":\"王五超市\",\"openid\":\"o-admin2\",\"role\":1,"
                + "\"staff_list\":[{\"openid\":\"o-staff\",\"role\":2,\"create_time\":1700000000}]}");

    WxMaB2bGetRetailInfoRequest req = new WxMaB2bGetRetailInfoRequest().setOpenid("o-admin");
    WxMaB2bGetRetailInfoResult fromExample =
        new WxMaB2bStoreAssistantServiceImpl(service).getRetailInfo(req);
    assertEquals(fromExample.getInfo().size(), 1);
    assertEquals(fromExample.getInfo().get(0).getRetailName(), "李四便利店");
    assertEquals(fromExample.getRetailName(), "李四便利店");
    assertEquals(fromExample.getIdentification(), "914400000002");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_RETAIL_INFO_URL));
    assertFalse(req.toString().contains("o-admin"));
    assertFalse(fromExample.toString().contains("13800000002"));

    WxMaB2bGetRetailInfoResult fromTopLevel =
        new WxMaB2bStoreAssistantServiceImpl(service).getRetailInfo(req);
    assertEquals(fromTopLevel.getRetailName(), "王五超市");
    assertEquals(fromTopLevel.getRole(), "1");
    assertEquals(fromTopLevel.getStaffList().get(0).getOpenid(), "o-staff");
    assertEquals(fromTopLevel.getInfo().get(0).getRetailName(), "王五超市");
    assertFalse(fromTopLevel.toString().contains("13800000003"));
  }

  @Test
  public void testGetRetailOpenidList() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_RETAIL_OPENID_LIST_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"openid_list\":[\"openid-1\",\"openid-2\"],"
                + "\"page_context\":\"ctx-2\"}");

    WxMaB2bGetRetailOpenidListResult result =
        new WxMaB2bStoreAssistantServiceImpl(service).getRetailOpenidList(100, null);
    assertEquals(result.getOpenidList(), Arrays.asList("openid-1", "openid-2"));
    assertEquals(result.getPageContext(), "ctx-2");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_RETAIL_OPENID_LIST_URL));
    assertFalse(result.toString().contains("openid-1"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(GET_RETAIL_OPENID_LIST_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("limit").getAsInt(), 100);
    assertEquals(sent.get("page_context").getAsString(), "");
  }

  @Test
  public void testRetailNotifyBusiness() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(RETAIL_NOTIFY_BUSINESS_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
        .thenReturn("{\"errcode\":40003,\"errmsg\":\"openid bad-user invalid\"}");

    WxMaB2bRetailNotifyBusinessRequest request =
        new WxMaB2bRetailNotifyBusinessRequest()
            .setType(2)
            .setToUserList(Arrays.asList("o-1", "o-2"))
            .setContent("{\"keyword1\":\"订单已发货\"}");
    WxMaBaseResponse result =
        new WxMaB2bStoreAssistantServiceImpl(service).retailNotifyBusiness(request);
    assertEquals(result.getErrcode().intValue(), 0);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(RETAIL_NOTIFY_BUSINESS_URL));
    assertFalse(request.toString().contains("o-1"));
    assertFalse(request.toString().contains("订单已发货"));

    try {
      new WxMaB2bStoreAssistantServiceImpl(service).retailNotifyBusiness(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40003);
      assertFalse(e.getMessage().contains("bad-user"));
    }
  }

  @Test
  public void testGetRetailMessageList() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_RETAIL_MESSAGE_LIST_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"total_num\":1,"
                + "\"data_line\":[{\"msg_id\":1001,\"msg_type\":2,\"date\":\"2024-08-05\","
                + "\"msg_time\":\"2024-08-05 10:00:00\",\"send_uv\":50,\"entry_uv\":12,"
                + "\"business_msg_id\":\"biz-msg-1\"}]}")
        .thenReturn("{\"errcode\":40079,\"errmsg\":\"date 2024-08-01 invalid\"}");

    WxMaB2bGetRetailMessageListRequest request =
        new WxMaB2bGetRetailMessageListRequest()
            .setStart(0)
            .setOffset(20)
            .setBeginDate("2024-08-01")
            .setEndDate("2024-08-10");
    WxMaB2bGetRetailMessageListResult result =
        new WxMaB2bStoreAssistantServiceImpl(service).getRetailMessageList(request);
    assertEquals(result.getTotalNum().longValue(), 1L);
    assertEquals(result.getDataLine().size(), 1);
    assertEquals(result.getDataLine().get(0).getMsgId().longValue(), 1001L);
    assertEquals(result.getDataLine().get(0).getMsgType().intValue(), 2);
    assertEquals(result.getDataLine().get(0).getDate(), "2024-08-05");
    assertEquals(result.getDataLine().get(0).getMsgTime(), "2024-08-05 10:00:00");
    assertEquals(result.getDataLine().get(0).getSendUv().longValue(), 50L);
    assertEquals(result.getDataLine().get(0).getEntryUv().longValue(), 12L);
    assertEquals(result.getDataLine().get(0).getBusinessMsgId(), "biz-msg-1");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_RETAIL_MESSAGE_LIST_URL));
    assertFalse(request.toString().contains("2024-08-01"));
    assertFalse(result.toString().contains("biz-msg-1"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(GET_RETAIL_MESSAGE_LIST_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("start").getAsInt(), 0);
    assertEquals(sent.get("offset").getAsInt(), 20);
    assertEquals(sent.get("begin_date").getAsString(), "2024-08-01");
    assertEquals(sent.get("end_date").getAsString(), "2024-08-10");

    try {
      new WxMaB2bStoreAssistantServiceImpl(service).getRetailMessageList(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40079);
      assertFalse(e.getMessage().contains("2024-08-01"));
    }
  }
}
