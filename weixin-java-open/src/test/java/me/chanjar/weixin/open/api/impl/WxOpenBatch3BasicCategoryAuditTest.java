package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenMaBasicService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.ma.WxFastMaCategory;
import me.chanjar.weixin.open.bean.ma.WxOpenMaApplyOrderPathInfo;
import me.chanjar.weixin.open.bean.result.WxFastMaAccountBasicInfoResult;
import me.chanjar.weixin.open.bean.result.WxFastMaBeenSetCategoryResult;
import me.chanjar.weixin.open.bean.result.WxFastMaSetNickameResult;
import me.chanjar.weixin.open.bean.result.WxOpenGetAllCategoriesByTypeResult;
import me.chanjar.weixin.open.bean.result.WxOpenHaveResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaGetOrderPathResult;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台小程序代管基础信息与类目管理深度审计单元测试.
 */
public class WxOpenBatch3BasicCategoryAuditTest {

  @Test
  public void testAccountBasicInfoAndOrderPathDeserializationAndSanitization() throws Exception {
    String basicJson = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"appid\":\"wxapp1\",\"account_type\":3,\"principal_type\":1,"
      + "\"principal_name\":\"某保密企业名称\",\"credential\":\"91440000SECRET001T\","
      + "\"realname_status\":1,\"nickname\":\"示例应用\","
      + "\"wx_verify_info\":{\"qualification_verify\":true,\"naming_verify\":true},"
      + "\"signature_info\":{\"signature\":\"简介\",\"modify_used_count\":0,\"modify_quota\":5},"
      + "\"head_image_info\":{\"head_image_url\":\"https://example.org/a.png\",\"modify_used_count\":0,\"modify_quota\":5},"
      + "\"nickname_info\":{\"nickname\":\"示例应用\",\"modify_used_count\":0,\"modify_quota\":2}"
      + "}";
    WxFastMaAccountBasicInfoResult basicInfo = WxOpenGsonBuilder.create().fromJson(basicJson, WxFastMaAccountBasicInfoResult.class);
    assertEquals(basicInfo.getPrincipalName(), "某保密企业名称");
    assertEquals(basicInfo.getCredential(), "91440000SECRET001T");
    assertFalse(basicInfo.toString().contains("某保密企业名称"));
    assertFalse(basicInfo.toString().contains("91440000SECRET001T"));
    WxFastMaAccountBasicInfoResult basicRoundTrip = roundTripSerialize(basicInfo);
    assertEquals(basicRoundTrip.getSignatureInfo().getSignature(), "简介");

    WxOpenMaApplyOrderPathInfo.BatchReqBean batchReq = WxOpenMaApplyOrderPathInfo.BatchReqBean.builder()
      .path("pages/order/detail")
      .testAccount("secret_test_user")
      .testPwd("secret_test_pwd")
      .testRemark("secret_remark")
      .appIdList(Arrays.asList("wx1", "wx2"))
      .build();
    WxOpenMaApplyOrderPathInfo applyInfo = new WxOpenMaApplyOrderPathInfo(batchReq);
    assertFalse(batchReq.toString().contains("secret_test_user"));
    assertFalse(batchReq.toString().contains("secret_test_pwd"));
    assertFalse(applyInfo.toString().contains("secret_test_pwd"));

    String getOrderJson = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"msg\":{\"path\":\"pages/order\",\"test_account\":\"secret_acc\",\"test_pwd\":\"secret_pwd\","
      + "\"test_remark\":\"secret_rem\",\"come_from\":1,\"status\":4,\"apply_time\":1669012695}"
      + "}";
    WxOpenMaGetOrderPathResult orderRes = WxOpenGsonBuilder.create().fromJson(getOrderJson, WxOpenMaGetOrderPathResult.class);
    assertEquals(orderRes.getMsg().getComeFrom(), Integer.valueOf(1));
    assertEquals(orderRes.getMsg().getStatus(), 4);
    assertFalse(orderRes.toString().contains("secret_acc"));
    assertFalse(orderRes.toString().contains("secret_pwd"));
    assertFalse(orderRes.getMsg().toString().contains("secret_pwd"));

    WxOpenHaveResult haveResult = WxOpenHaveResult.fromJson("{\"have_open\":true,\"errcode\":0,\"errmsg\":\"ok\"}");
    assertTrue(roundTripSerialize(haveResult).getHaveOpen());
  }

  @Test
  public void testApplyAndGetOrderPathValidationAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
    config.updateComponentAccessToken("comp-token", 7200);
    when(openService.getWxOpenConfigStorage()).thenReturn(config);
    WxOpenComponentServiceImpl component = new WxOpenComponentServiceImpl(openService);

    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.OPEN_APPLY_SET_ORDER_PATH_INFO));

    List<String> over100 = new ArrayList<>();
    for (int i = 0; i < 101; i++) {
      over100.add("wx" + i);
    }
    WxOpenMaApplyOrderPathInfo overInfo = new WxOpenMaApplyOrderPathInfo(
      WxOpenMaApplyOrderPathInfo.BatchReqBean.builder().path("pages/order").appIdList(over100).build());
    try {
      component.applySetOrderPathInfo(overInfo);
      fail("预期超过 100 个 appid 抛 IllegalArgumentException");
    } catch (IllegalArgumentException expected) {
      assertTrue(expected.getMessage().contains("100"));
    }

    WxOpenMaApplyOrderPathInfo validInfo = new WxOpenMaApplyOrderPathInfo(
      WxOpenMaApplyOrderPathInfo.BatchReqBean.builder()
        .path("pages/order")
        .testAccount("acc_secret")
        .testPwd("pwd_secret")
        .appIdList(Collections.singletonList("wx1"))
        .build());
    when(openService.post(eq(WxOpenComponentService.OPEN_APPLY_SET_ORDER_PATH_INFO + "?component_access_token=comp-token"), anyString()))
      .thenThrow(new WxErrorException(new WxError(61043, "bad pwd_secret")));
    try {
      component.applySetOrderPathInfo(validInfo);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 61043);
      assertFalse(e.getMessage().contains("pwd_secret"));
    }

    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaBasicService.OPEN_GET_ORDER_PATH_INFO));
    assertTrue(maService.isSensitiveRequest(WxOpenMaBasicService.OPEN_GET_ACCOUNT_BASIC_INFO));
    assertTrue(maService.isSensitiveRequest(WxOpenMaBasicService.OPEN_SET_NICKNAME));

    WxOpenMaBasicServiceImpl basic = new WxOpenMaBasicServiceImpl(maService, component);
    doThrow(new WxErrorException(new WxError(61041, "secret_acc_leak")))
      .when(maService).post(eq(WxOpenMaBasicService.OPEN_GET_ORDER_PATH_INFO), any(JsonObject.class));
    try {
      basic.getOrderPathInfo(0);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 61041);
      assertFalse(e.getMessage().contains("secret_acc_leak"));
    }
  }

  @Test
  public void testSetNicknameAndCategoriesAndValidation() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class);
    WxOpenComponentService component = mock(WxOpenComponentService.class);
    WxOpenMaBasicServiceImpl basic = new WxOpenMaBasicServiceImpl(maService, component);

    when(maService.post(eq(WxOpenMaBasicService.OPEN_SET_NICKNAME), any(JsonObject.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"audit_id\":123}");

    WxFastMaSetNickameResult nickRes = basic.setNickname("新昵称", null, "license_media",
      Arrays.asList("s1", "s2", "s3", "s4", "s5"));
    assertEquals(nickRes.getAuditId(), Long.valueOf(123L));
    ArgumentCaptor<JsonObject> nickBody = ArgumentCaptor.forClass(JsonObject.class);
    verify(maService).post(eq(WxOpenMaBasicService.OPEN_SET_NICKNAME), nickBody.capture());
    assertFalse(nickBody.getValue().has("id_card"));
    assertEquals(nickBody.getValue().get("license").getAsString(), "license_media");
    assertEquals(nickBody.getValue().get("naming_other_stuff_5").getAsString(), "s5");

    when(maService.post(eq(WxOpenMaBasicService.OPEN_GET_ALL_CATEGORIES_BY_TYPE), any(JsonObject.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"categories_list\":{\"categories\":[]}}");
    // 源码向后兼容验证：直接传入 null 不做强转时不得产生重载编译歧义
    WxOpenMaBasicService serviceRef = basic;
    WxOpenGetAllCategoriesByTypeResult legacyNullRes = serviceRef.getAllCategoriesByType(null);
    assertTrue(legacyNullRes.isSuccess());

    WxOpenGetAllCategoriesByTypeResult catRes = basic.getAllCategoriesByVerifyType(1);
    assertTrue(catRes.isSuccess());
    ArgumentCaptor<JsonObject> catBody = ArgumentCaptor.forClass(JsonObject.class);
    verify(maService, org.mockito.Mockito.times(2)).post(eq(WxOpenMaBasicService.OPEN_GET_ALL_CATEGORIES_BY_TYPE), catBody.capture());
    assertFalse(catBody.getAllValues().get(0).has("verify_type"));
    assertEquals(catBody.getAllValues().get(1).get("verify_type").getAsInt(), 1);

    WxOpenGetAllCategoriesByTypeResult defaultCatRes = basic.getAllCategoriesByVerifyType(null);
    assertTrue(defaultCatRes.isSuccess());
    assertTrue(WxOpenMaBasicService.class.getMethod("getAllCategoriesByVerifyType", Integer.class).isDefault());

    WxFastMaBeenSetCategoryResult beenSet = WxOpenGsonBuilder.create().fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"categories\":[{\"first\":8,\"first_name\":\"教育\",\"second\":39,\"second_name\":\"出国移民\",\"audit_status\":3}]}",
      WxFastMaBeenSetCategoryResult.class);
    assertEquals(roundTripSerialize(beenSet).getCategories().get(0).getFirst(), 8);

    WxFastMaCategory category = new WxFastMaCategory();
    category.setFirst(8);
    category.setSecond(39);
    WxFastMaCategory.Certificate cert = new WxFastMaCategory.Certificate();
    cert.setKey("资质");
    cert.setValue("media1");
    category.setCerticates(Collections.singletonList(cert));
    assertEquals(roundTripSerialize(category).getCerticates().get(0).getKey(), "资质");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testModifyHeadImageRejectsInvalidCoords() throws Exception {
    WxOpenMaBasicServiceImpl basic = new WxOpenMaBasicServiceImpl(mock(WxOpenMaServiceImpl.class), mock(WxOpenComponentService.class));
    basic.modifyHeadImage("media1", 0f, 0f, 1.5f, 1f);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testChangeWxaSearchStatusRejectsInvalidValue() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    maService.changeWxaSearchStatus(2);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetOrderPathInfoRejectsInvalidType() throws Exception {
    WxOpenMaBasicServiceImpl basic = new WxOpenMaBasicServiceImpl(mock(WxOpenMaServiceImpl.class), mock(WxOpenComponentService.class));
    basic.getOrderPathInfo(2);
  }

  @SuppressWarnings("unchecked")
  private static <T> T roundTripSerialize(T obj) throws Exception {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(obj);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      return (T) ois.readObject();
    }
  }
}
