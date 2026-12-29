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
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetHospNoticeListRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetHospNoticeListResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetMsgRelationRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetMsgRelationResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetRealNameRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetRealNameResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedHopsNoticeResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedPreviewHopsNoticeRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedPublicHopsNoticeRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedSetHopsNoticeRequest;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

/** {@link WxMaElderMedicalServiceImpl} 单元测试。 */
public class WxMaElderMedicalServiceImplTest {

  private static final String GET_MED_REAL_NAME_URL =
      "https://api.weixin.qq.com/cityservice/getmedrealname";
  private static final String GET_MSG_RELATION_URL =
      "https://api.weixin.qq.com/cityservice/getmsgrelation";
  private static final String GET_HOSP_NOTICE_LIST_URL =
      "https://api.weixin.qq.com/intp/eldermedical/gethospnoticelist";
  private static final String PREVIEW_HOPS_NOTICE_URL =
      "https://api.weixin.qq.com/intp/eldermedical/previewhopsnotice";
  private static final String PUBLIC_HOPS_NOTICE_URL =
      "https://api.weixin.qq.com/intp/eldermedical/publichopsnotice";
  private static final String SET_HOPS_NOTICE_URL =
      "https://api.weixin.qq.com/intp/eldermedical/sethopsnotice";

  @Test
  public void testServiceSingleton() {
    WxMaServiceImpl service = new WxMaServiceImpl();
    assertSame(service.getElderMedicalService(), service.getElderMedicalService());
  }

  @Test
  public void testGetMedRealName() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_MED_REAL_NAME_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"cipher_real_name\":\"ZW5jcnlwdGVk\","
                + "\"cipher_algorithm\":\"AES_256_ECB_PKCS7Padding\",\"key_version\":0,"
                + "\"app_id\":\"wx-med-1\",\"open_id\":\"o-elder-1\"}")
        .thenReturn("{\"errcode\":11200,\"errmsg\":\"wxmed_authcode expired code-secret\"}");

    WxMaElderMedGetRealNameRequest request =
        new WxMaElderMedGetRealNameRequest()
            .setAppId("wx-med-1")
            .setOpenId("o-elder-1")
            .setWxmedAuthcode("code-secret");

    WxMaElderMedGetRealNameResult result =
        new WxMaElderMedicalServiceImpl(service).getMedRealName(request);
    assertEquals(result.getCipherRealName(), "ZW5jcnlwdGVk");
    assertEquals(result.getCipherAlgorithm(), "AES_256_ECB_PKCS7Padding");
    assertEquals(result.getKeyVersion().intValue(), 0);
    assertEquals(result.getAppId(), "wx-med-1");
    assertEquals(result.getOpenId(), "o-elder-1");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_MED_REAL_NAME_URL));
    assertFalse(request.toString().contains("code-secret"));
    assertFalse(request.toString().contains("o-elder-1"));
    assertFalse(result.toString().contains("ZW5jcnlwdGVk"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(GET_MED_REAL_NAME_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("app_id").getAsString(), "wx-med-1");
    assertEquals(sent.get("open_id").getAsString(), "o-elder-1");
    assertEquals(sent.get("wxmed_authcode").getAsString(), "code-secret");

    try {
      new WxMaElderMedicalServiceImpl(service).getMedRealName(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 11200);
      assertFalse(e.getMessage().contains("code-secret"));
    }
  }

  @Test
  public void testGetMsgRelation() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_MSG_RELATION_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"is_subscribed\":1}")
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"is_subscribed\":false}")
        .thenReturn("{\"errcode\":40003,\"errmsg\":\"invalid openid o-elder-secret\"}");

    WxMaElderMedGetMsgRelationResult numericResult =
        new WxMaElderMedicalServiceImpl(service).getMsgRelation("o-elder-secret");
    assertEquals(numericResult.getIsSubscribed(), Boolean.TRUE);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_MSG_RELATION_URL));
    assertFalse(
        new WxMaElderMedGetMsgRelationRequest()
            .setOpenId("o-elder-secret")
            .toString()
            .contains("o-elder-secret"));

    WxMaElderMedGetMsgRelationResult boolResult =
        new WxMaElderMedicalServiceImpl(service).getMsgRelation("o-elder-secret");
    assertEquals(boolResult.getIsSubscribed(), Boolean.FALSE);

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    org.mockito.Mockito.verify(service, org.mockito.Mockito.times(2))
        .post(eq(GET_MSG_RELATION_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("business_id").getAsString(), "130");
    assertEquals(sent.get("open_id").getAsString(), "o-elder-secret");

    try {
      new WxMaElderMedicalServiceImpl(service).getMsgRelation("o-elder-secret");
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40003);
      assertFalse(e.getMessage().contains("o-elder-secret"));
    }
  }

  @Test
  public void testGetHospNoticeList() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_HOSP_NOTICE_LIST_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"notice_list\":["
                + "{\"notice_id\":1,\"content\":\"就诊须知1\",\"status\":\"PUBLIC\",\"preview_openid\":[]},"
                + "{\"notice_id\":2,\"content\":\"就诊须知2\",\"status\":\"DRAFT\",\"preview_openid\":[\"o-prev-1\"]}"
                + "]}")
        .thenReturn("{\"errcode\":40013,\"errmsg\":\"invalid app_id wx-hosp-secret\"}");

    WxMaElderMedGetHospNoticeListResult result =
        new WxMaElderMedicalServiceImpl(service).getHospNoticeList("wx-hosp-secret", 1);
    assertEquals(result.getNoticeList().size(), 2);
    assertEquals(result.getNoticeList().get(0).getNoticeId().longValue(), 1L);
    assertEquals(result.getNoticeList().get(0).getStatus(), "PUBLIC");
    assertEquals(result.getNoticeList().get(1).getStatus(), "DRAFT");
    assertEquals(result.getNoticeList().get(1).getPreviewOpenid().get(0), "o-prev-1");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_HOSP_NOTICE_LIST_URL));
    assertFalse(result.toString().contains("o-prev-1"));
    assertFalse(
        new WxMaElderMedGetHospNoticeListRequest()
            .setAppId("wx-hosp-secret")
            .toString()
            .contains("wx-hosp-secret"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(GET_HOSP_NOTICE_LIST_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("app_id").getAsString(), "wx-hosp-secret");
    assertEquals(sent.get("notice_type").getAsInt(), 1);

    try {
      new WxMaElderMedicalServiceImpl(service).getHospNoticeList("wx-hosp-secret", 1);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40013);
      assertFalse(e.getMessage().contains("wx-hosp-secret"));
    }
  }

  @Test
  public void testPreviewHopsNotice() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(PREVIEW_HOPS_NOTICE_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"notice_id\":2}")
        .thenReturn("{\"errcode\":40001,\"errmsg\":\"invalid wx_user_secret\"}");

    WxMaElderMedPreviewHopsNoticeRequest request =
        new WxMaElderMedPreviewHopsNoticeRequest()
            .setAppId("wx-hosp-1")
            .setNoticeType(1)
            .setNoticeId("2")
            .setPreviewUsername("wx_user_secret")
            .setOperation(2);
    WxMaElderMedHopsNoticeResult result =
        new WxMaElderMedicalServiceImpl(service).previewHopsNotice(request);
    assertEquals(result.getNoticeId().longValue(), 2L);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(PREVIEW_HOPS_NOTICE_URL));
    assertFalse(request.toString().contains("wx_user_secret"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(PREVIEW_HOPS_NOTICE_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("notice_id").getAsString(), "2");
    assertEquals(sent.get("preview_username").getAsString(), "wx_user_secret");
    assertEquals(sent.get("operation").getAsInt(), 2);

    try {
      new WxMaElderMedicalServiceImpl(service).previewHopsNotice(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("wx_user_secret"));
    }
  }

  @Test
  public void testPublicHopsNotice() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(PUBLIC_HOPS_NOTICE_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"notice_id\":1}")
        .thenReturn("{\"errcode\":40013,\"errmsg\":\"invalid wx_pub_secret\"}");

    WxMaElderMedHopsNoticeResult result =
        new WxMaElderMedicalServiceImpl(service).publicHopsNotice("wx_pub_secret", 1, 1L);
    assertEquals(result.getNoticeId().longValue(), 1L);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(PUBLIC_HOPS_NOTICE_URL));
    assertFalse(
        new WxMaElderMedPublicHopsNoticeRequest()
            .setAppId("wx_pub_secret")
            .toString()
            .contains("wx_pub_secret"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(PUBLIC_HOPS_NOTICE_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("app_id").getAsString(), "wx_pub_secret");
    assertEquals(sent.get("notice_type").getAsInt(), 1);
    assertEquals(sent.get("notice_id").getAsLong(), 1L);

    try {
      new WxMaElderMedicalServiceImpl(service).publicHopsNotice("wx_pub_secret", 1, 1L);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40013);
      assertFalse(e.getMessage().contains("wx_pub_secret"));
    }
  }

  @Test
  public void testSetHopsNotice() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(SET_HOPS_NOTICE_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"notice_id\":3}")
        .thenReturn("{\"errcode\":40013,\"errmsg\":\"invalid notice secret-content\"}");

    WxMaElderMedSetHopsNoticeRequest request =
        new WxMaElderMedSetHopsNoticeRequest()
            .setAppId("wx-hosp-1")
            .setNoticeType(1)
            .setNoticeContent("<p>secret-content 请携带医保卡</p>")
            .setNoticeId(3L);
    WxMaElderMedHopsNoticeResult result =
        new WxMaElderMedicalServiceImpl(service).setHopsNotice(request);
    assertEquals(result.getNoticeId().longValue(), 3L);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(SET_HOPS_NOTICE_URL));
    assertFalse(request.toString().contains("secret-content"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(SET_HOPS_NOTICE_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("app_id").getAsString(), "wx-hosp-1");
    assertEquals(sent.get("notice_type").getAsInt(), 1);
    assertEquals(sent.get("notice_content").getAsString(), "<p>secret-content 请携带医保卡</p>");
    assertEquals(sent.get("notice_id").getAsLong(), 3L);

    try {
      new WxMaElderMedicalServiceImpl(service).setHopsNotice(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40013);
      assertFalse(e.getMessage().contains("secret-content"));
    }
  }
}
