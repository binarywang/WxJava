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
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCheckRealNameInfoRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCheckRealNameInfoResult;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceGetServicePathRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceGetServicePathResult;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceSendChannelMsgRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceSendMsgDataRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceSendMsgDataResult;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaTransportCodeBusinessViewResult;
import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

/** {@link WxMaCityServiceImpl} 单元测试。 */
public class WxMaCityServiceImplTest {

  private static final String GET_SERVICE_PATH_URL =
      "https://api.weixin.qq.com/cityservice/getservicepath";
  private static final String SEND_MSG_DATA_URL =
      "https://api.weixin.qq.com/cityservice/sendmsgdata";
  private static final String CHECK_REAL_NAME_INFO_URL =
      "https://api.weixin.qq.com/intp/realname/checkrealnameinfo";
  private static final String TRANSPORT_CODE_GET_BUSINESS_VIEW_URL =
      "https://api.weixin.qq.com/intp/transportcode/getbusinessview";
  private static final String SEND_CHANNEL_MSG_URL =
      "https://api.weixin.qq.com/cityservice/sendchannelmsg";

  @Test
  public void testServiceSingleton() {
    WxMaServiceImpl service = new WxMaServiceImpl();
    assertSame(service.getCityService(), service.getCityService());
  }

  @Test
  public void testGetServicePath() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_SERVICE_PATH_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"path\":\"pages/index/index\","
                + "\"business_type\":\"wxCity\",\"app_id\":\"wx123\","
                + "\"username\":\"gh_123\",\"query_string\":\"city=gz\"}")
        .thenReturn("{\"errcode\":83200,\"errmsg\":\"no exist service secret-param\"}");

    WxMaCityServiceGetServicePathRequest request =
        new WxMaCityServiceGetServicePathRequest()
            .setPageType(5)
            .setSrcChannel(1)
            .setNeedPathType(1)
            .setDeviceType(2)
            .setCityName("广州")
            .setContentName("购房落户")
            .setServiceId(1001344L)
            .setParams("[{\"key\":\"type\",\"value\":\"11\"}]")
            .setCityId("440100")
            .setExtParams(
                Collections.singletonList(
                    new WxMaCityServiceGetServicePathRequest.ExtParam()
                        .setKey("keyword")
                        .setValue("挂号就诊")));

    WxMaCityServiceGetServicePathResult result =
        new WxMaCityServiceImpl(service).getServicePath(request);
    assertEquals(result.getPath(), "pages/index/index");
    assertEquals(result.getBusinessType(), "wxCity");
    assertEquals(result.getAppId(), "wx123");
    assertEquals(result.getUsername(), "gh_123");
    assertEquals(result.getQueryString(), "city=gz");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_SERVICE_PATH_URL));
    assertFalse(request.toString().contains("440100"));
    assertFalse(result.toString().contains("city=gz"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(GET_SERVICE_PATH_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("page_type").getAsInt(), 5);
    assertEquals(sent.get("src_channel").getAsInt(), 1);
    assertEquals(sent.get("service_id").getAsLong(), 1001344L);
    assertEquals(
        sent.getAsJsonArray("ext_params").get(0).getAsJsonObject().get("key").getAsString(),
        "keyword");

    try {
      new WxMaCityServiceImpl(service).getServicePath(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 83200);
      assertFalse(e.getMessage().contains("secret-param"));
    }
  }

  @Test
  public void testSendMsgData() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(SEND_MSG_DATA_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\","
                + "\"result_page_url\":\"https://city.weixin.qq.com/static/resultpagenew.html?openid=u-123\"}")
        .thenReturn("{\"errcode\":82024,\"errmsg\":\"order_no ord-secret invalid\"}");

    Map<String, Object> data = new HashMap<>();
    data.put(
        "first",
        new WxMaCityServiceSendMsgDataRequest.TemplateDataItem()
            .setValue("恭喜预约成功")
            .setColor("#173177"));
    WxMaCityServiceSendMsgDataRequest request =
        new WxMaCityServiceSendMsgDataRequest()
            .setOpenid("u-123")
            .setBizTemplateId("tpl-1")
            .setResultPageStyleId("style-r1")
            .setDealMsgStyleId("style-d1")
            .setCardStyleId("style-c1")
            .setOrderNo("ord-secret")
            .setUrl("https://example.com/result")
            .setData(data);

    WxMaCityServiceSendMsgDataResult result =
        new WxMaCityServiceImpl(service).sendMsgData(request);
    assertEquals(
        result.getResultPageUrl(),
        "https://city.weixin.qq.com/static/resultpagenew.html?openid=u-123");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(SEND_MSG_DATA_URL));
    assertFalse(request.toString().contains("ord-secret"));
    assertFalse(request.toString().contains("u-123"));
    assertFalse(result.toString().contains("u-123"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(SEND_MSG_DATA_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("openid").getAsString(), "u-123");
    assertEquals(sent.get("biz_template_id").getAsString(), "tpl-1");
    assertEquals(sent.get("order_no").getAsString(), "ord-secret");
    assertEquals(
        sent.getAsJsonObject("data").getAsJsonObject("first").get("value").getAsString(),
        "恭喜预约成功");

    try {
      new WxMaCityServiceImpl(service).sendMsgData(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 82024);
      assertFalse(e.getMessage().contains("ord-secret"));
    }
  }

  @Test
  public void testCheckRealNameInfo() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(CHECK_REAL_NAME_INFO_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\","
                + "\"verify_openid\":\"V_OP_NM_MA\",\"verify_real_name\":\"V_NM_ID_MA\"}")
        .thenReturn("{\"errcode\":80113,\"errmsg\":\"invalid code rn-secret\"}");

    WxMaCheckRealNameInfoRequest request =
        new WxMaCheckRealNameInfoRequest()
            .setOpenid("u-rn-1")
            .setRealName("张敏感")
            .setCredId("110101199001011234")
            .setCode("rn-secret");

    WxMaCheckRealNameInfoResult result =
        new WxMaCityServiceImpl(service).checkRealNameInfo(request);
    assertEquals(result.getVerifyOpenid(), "V_OP_NM_MA");
    assertEquals(result.getVerifyRealName(), "V_NM_ID_MA");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(CHECK_REAL_NAME_INFO_URL));
    assertFalse(request.toString().contains("张敏感"));
    assertFalse(request.toString().contains("110101199001011234"));
    assertFalse(request.toString().contains("u-rn-1"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(CHECK_REAL_NAME_INFO_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("openid").getAsString(), "u-rn-1");
    assertEquals(sent.get("real_name").getAsString(), "张敏感");
    assertEquals(sent.get("cred_id").getAsString(), "110101199001011234");
    assertEquals(sent.get("cred_type").getAsString(), "1");
    assertEquals(sent.get("code").getAsString(), "rn-secret");

    try {
      new WxMaCityServiceImpl(service).checkRealNameInfo(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 80113);
      assertFalse(e.getMessage().contains("rn-secret"));
    }
  }

  @Test
  public void testGetTransportCodeBusinessView() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(TRANSPORT_CODE_GET_BUSINESS_VIEW_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"business_type\":\"wxCity\","
                + "\"query_string\":\"addr=pages%2Froute%2Fmain&business_view_token=tok-secret\","
                + "\"expire_at\":1576838728}")
        .thenReturn("{\"errcode\":40001,\"errmsg\":\"invalid tok-secret\"}");

    WxMaTransportCodeBusinessViewResult result =
        new WxMaCityServiceImpl(service).getTransportCodeBusinessView(1);
    assertEquals(result.getBusinessType(), "wxCity");
    assertEquals(
        result.getQueryString(), "addr=pages%2Froute%2Fmain&business_view_token=tok-secret");
    assertEquals(result.getExpireAt().longValue(), 1576838728L);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(TRANSPORT_CODE_GET_BUSINESS_VIEW_URL));
    assertFalse(result.toString().contains("tok-secret"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(TRANSPORT_CODE_GET_BUSINESS_VIEW_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("path_type").getAsInt(), 1);

    try {
      new WxMaCityServiceImpl(service).getTransportCodeBusinessView(1);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("tok-secret"));
    }
  }

  @Test
  public void testSendChannelMsg() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(SEND_CHANNEL_MSG_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
        .thenReturn("{\"errcode\":40001,\"errmsg\":\"invalid pat_name 李患者\"}");

    WxMaCityServiceSendChannelMsgRequest request =
        new WxMaCityServiceSendChannelMsgRequest()
            .setStatus(1501001)
            .setOpenId("u-med-1")
            .setOrderId("ord-med-1")
            .setMsgId("msg-med-1")
            .setAppId("wx-hosp-1")
            .setBusinessInfo(
                new WxMaCityServiceSendChannelMsgRequest.BusinessInfo()
                    .setPatHospitalId("card-8899")
                    .setPatName("李患者")
                    .setDocName("王医生")
                    .setDepartmentName("门诊3楼五官科")
                    .setDepartmentLocation("3楼东区")
                    .setAppointmentTime("2023-06-07 10:30-11:00")
                    .setMemo("请携带身份证")
                    .setRedirectPage(
                        new WxMaCityServiceSendChannelMsgRequest.RedirectPage()
                            .setPageType("web")
                            .setUrl("https://hosp.example.com/detail"))
                    .setElderRedirectPage(
                        new WxMaCityServiceSendChannelMsgRequest.RedirectPage()
                            .setPageType("mini_program")
                            .setAppId("wx-elder-1")
                            .setFullpath("pages/elder/index")));

    WxMaBaseResponse result = new WxMaCityServiceImpl(service).sendChannelMsg(request);
    assertEquals(result.getErrcode().intValue(), 0);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(SEND_CHANNEL_MSG_URL));
    assertFalse(request.toString().contains("card-8899"));
    assertFalse(request.toString().contains("李患者"));
    assertFalse(request.getBusinessInfo().toString().contains("card-8899"));
    assertFalse(request.getBusinessInfo().getRedirectPage().toString().contains("hosp.example.com"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(SEND_CHANNEL_MSG_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("status").getAsInt(), 1501001);
    assertEquals(sent.get("business_id").getAsInt(), 150);
    assertEquals(sent.get("open_id").getAsString(), "u-med-1");
    assertEquals(
        sent.getAsJsonObject("business_info").get("pat_hospital_id").getAsString(), "card-8899");
    assertEquals(
        sent.getAsJsonObject("business_info")
            .getAsJsonObject("elder_redirect_page")
            .get("page_type")
            .getAsString(),
        "mini_program");

    try {
      new WxMaCityServiceImpl(service).sendChannelMsg(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("李患者"));
    }
  }
}
