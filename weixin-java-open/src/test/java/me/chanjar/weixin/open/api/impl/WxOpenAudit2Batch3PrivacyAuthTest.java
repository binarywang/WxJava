package me.chanjar.weixin.open.api.impl;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonParser;
import me.chanjar.weixin.common.bean.CommonUploadData;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenMaAuthAndIcpService;
import me.chanjar.weixin.open.api.WxOpenMaAuthService;
import me.chanjar.weixin.open.api.WxOpenMaPrivacyService;
import me.chanjar.weixin.open.bean.auth.MaAuthQueryIdentityTreeResult;
import me.chanjar.weixin.open.bean.auth.MaAuthQueryResult;
import me.chanjar.weixin.open.bean.auth.MaAuthResubmitParam;
import me.chanjar.weixin.open.bean.auth.MaAuthResubmitParamAuthData;
import me.chanjar.weixin.open.bean.auth.MaAuthSubmitParam;
import me.chanjar.weixin.open.bean.auth.MaAuthSubmitParamAuthData;
import me.chanjar.weixin.open.bean.auth.MaAuthSubmitParamContactInfo;
import me.chanjar.weixin.open.bean.auth.MaAuthSubmitParamInvoiceVat;
import me.chanjar.weixin.open.bean.auth.MaAuthSubmitResult;
import me.chanjar.weixin.open.bean.auth.MaAuthUploadResult;
import me.chanjar.weixin.open.bean.authandicp.WxOpenQueryAuthAndIcpResult;
import me.chanjar.weixin.open.bean.authandicp.WxOpenSubmitAuthAndIcpParam;
import me.chanjar.weixin.open.bean.authandicp.WxOpenSubmitAuthAndIcpResult;
import me.chanjar.weixin.open.bean.ma.privacy.ApplyPrivacyInterface;
import me.chanjar.weixin.open.bean.ma.privacy.ApplyPrivacyInterfaceResult;
import me.chanjar.weixin.open.bean.ma.privacy.GetPrivacyInterfaceResult;
import me.chanjar.weixin.open.bean.ma.privacy.GetPrivacySettingResult;
import me.chanjar.weixin.open.bean.ma.privacy.PrivacyOwnerSetting;
import me.chanjar.weixin.open.bean.ma.privacy.SetPrivacySetting;
import me.chanjar.weixin.open.bean.ma.privacy.UploadPrivacyFileResult;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台审计清零 Batch3：隐私接口/保护指引与认证/认证及备案（项 33~37, 54~60）单元测试.
 */
public class WxOpenAudit2Batch3PrivacyAuthTest {

  @Test
  public void testPrivacySettingSdkListUploadAndSanitization() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaPrivacyService.OPEN_SET_PRIVACY_SETTING));
    assertTrue(maService.isSensitiveRequest(WxOpenMaPrivacyService.OPEN_GET_PRIVACY_SETTING));
    assertTrue(maService.isSensitiveRequest(WxOpenMaPrivacyService.OPEN_UPLOAD_PRIVACY_FILE));
    assertTrue(maService.isSensitiveRequest(WxOpenMaPrivacyService.GET_PRIVATE_INTERFACE));
    assertTrue(maService.isSensitiveRequest(WxOpenMaPrivacyService.APPLY_PRIVATE_INTERFACE));

    WxOpenMaPrivacyServiceImpl privacyService = new WxOpenMaPrivacyServiceImpl(maService);

    PrivacyOwnerSetting owner = new PrivacyOwnerSetting("secret@example.com", "13800001111",
      "888888", "wx_secret", "ext-1", "公告", "30天");
    assertFalse(owner.toString().contains("secret@example.com"));
    assertFalse(owner.toString().contains("13800001111"));
    assertFalse(owner.toString().contains("wx_secret"));

    SetPrivacySetting.Setting settingItem = new SetPrivacySetting.Setting("Location", "定位服务");
    SetPrivacySetting.SdkPrivacyInfo sdkInfo = SetPrivacySetting.SdkPrivacyInfo.builder()
      .sdkName("地图SDK")
      .sdkBizName("某科技")
      .sdkList(Collections.singletonList(settingItem))
      .build();
    SetPrivacySetting setReq = new SetPrivacySetting(2, owner, Collections.singletonList(settingItem));
    setReq.setSdkPrivacyInfoList(Collections.singletonList(sdkInfo));
    assertEquals(roundTripSerialize(setReq).getSdkPrivacyInfoList().get(0).getSdkName(), "地图SDK");
    assertFalse(setReq.toString().contains("secret@example.com"));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService)
      .post(eq(WxOpenMaPrivacyService.OPEN_SET_PRIVACY_SETTING), eq(setReq));
    privacyService.setPrivacySetting(setReq);

    String getJson = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\",\"code_exist\":1,"
      + "\"owner_setting\":{\"contact_phone\":\"13800001111\",\"notice_method\":\"公告\"},"
      + "\"sdk_privacy_info_list\":[{\"sdk_name\":\"推送SDK\",\"sdk_biz_name\":\"推送方\",\"sdk_list\":[{\"privacy_key\":\"Device\",\"privacy_text\":\"消息推送\"}]}]"
      + "}";
    doReturn(getJson).when(maService).post(eq(WxOpenMaPrivacyService.OPEN_GET_PRIVACY_SETTING), any(java.util.Map.class));
    GetPrivacySettingResult getRes = privacyService.getPrivacySetting(2);
    assertEquals(getRes.getSdkPrivacyInfoList().get(0).getSdkName(), "推送SDK");
    assertFalse(getRes.toString().contains("13800001111"));
    assertEquals(roundTripSerialize(getRes).getSdkPrivacyInfoList().get(0).getSdkBizName(), "推送方");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"ext_file_media_id\":\"media-txt-1\"}")
      .when(maService).upload(eq(WxOpenMaPrivacyService.OPEN_UPLOAD_PRIVACY_FILE), any(CommonUploadParam.class));
    UploadPrivacyFileResult uploadRes = privacyService.uploadPrivacyFile("用户隐私保护指引正文");
    assertEquals(uploadRes.getExtFileMediaId(), "media-txt-1");
    assertEquals(roundTripSerialize(uploadRes).getExtFileMediaId(), "media-txt-1");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"interface_list\":[{\"api_name\":\"wx.getLocation\",\"status\":\"5\"}]}")
      .when(maService).get(eq(WxOpenMaPrivacyService.GET_PRIVATE_INTERFACE), eq(""));
    GetPrivacyInterfaceResult ifaceRes = privacyService.getPrivacyInterface();
    assertEquals(roundTripSerialize(ifaceRes).getInterfaceList().get(0).getApiName(), "wx.getLocation");

    ApplyPrivacyInterface applyDto = new ApplyPrivacyInterface();
    applyDto.setApiName("wx.getLocation");
    applyDto.setContent("地图导航");
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"audit_id\":9001}")
      .when(maService).post(eq(WxOpenMaPrivacyService.APPLY_PRIVATE_INTERFACE), eq(applyDto));
    ApplyPrivacyInterfaceResult applyRes = privacyService.applyPrivacyInterface(roundTripSerialize(applyDto));
    assertEquals(applyRes.getAuditId(), Long.valueOf(9001L));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testUploadPrivacyFileRejectsOver100Kb() throws Exception {
    WxOpenMaPrivacyServiceImpl privacyService = new WxOpenMaPrivacyServiceImpl(mock(WxOpenMaServiceImpl.class));
    byte[] large = new byte[101 * 1024];
    Arrays.fill(large, (byte) 'a');
    privacyService.uploadPrivacyFile(new String(large, StandardCharsets.UTF_8));
  }

  @Test
  public void testMaAuthAndAuthAndIcpArrayCompatibilityAndSanitization() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaAuthService.OPEN_MA_AUTH_SUBMIT));
    assertTrue(maService.isSensitiveRequest(WxOpenMaAuthService.OPEN_MA_AUTH_QUERY));
    assertTrue(maService.isSensitiveRequest(WxOpenMaAuthService.OPEN_MA_AUTH_RESUBMIT));
    assertTrue(maService.isSensitiveRequest(WxOpenMaAuthAndIcpService.QUERY_AUTH_AND_ICP));
    assertTrue(maService.isSensitiveRequest(WxOpenMaAuthAndIcpService.SUBMIT_AUTH_AND_ICP));

    WxOpenMaAuthServiceImpl authService = new WxOpenMaAuthServiceImpl(maService);

    MaAuthSubmitParamContactInfo contact = new MaAuthSubmitParamContactInfo();
    contact.setName("张三secret");
    contact.setEmail("zsecret@example.com");
    contact.setMobile("13900002222");
    assertFalse(contact.toString().contains("张三secret"));
    assertFalse(contact.toString().contains("13900002222"));

    MaAuthSubmitParamInvoiceVat vat = new MaAuthSubmitParamInvoiceVat();
    vat.setEnterprisePhone("010-88889999");
    vat.setId("91440000TAXSECRET");
    vat.setBankAccount("6222000011112222");
    assertFalse(vat.toString().contains("91440000TAXSECRET"));
    assertFalse(vat.toString().contains("6222000011112222"));

    MaAuthSubmitParamAuthData authData = new MaAuthSubmitParamAuthData();
    authData.setCustomerType(15);
    authData.setContactInfo(contact);
    authData.setAuthIdentMaterial("media-compat-1");
    assertEquals(authData.getAuthIdentMaterial(), "media-compat-1");
    assertEquals(authData.getAuthIdentMaterialList(), Collections.singletonList("media-compat-1"));
    String serialized = WxMaGsonBuilder.create().toJson(authData);
    assertTrue(JsonParser.parseString(serialized).getAsJsonObject().get("auth_ident_material").isJsonArray());
    assertFalse(authData.toString().contains("13900002222"));

    MaAuthSubmitParam submitParam = new MaAuthSubmitParam(authData);
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"taskid\":\"task-secret-1\",\"auth_url\":\"https://mp.weixin.qq.com/auth?t=secret\"}")
      .when(maService).post(eq(WxOpenMaAuthService.OPEN_MA_AUTH_SUBMIT), eq(submitParam));
    MaAuthSubmitResult submitRes = authService.submit(roundTripSerialize(submitParam));
    assertEquals(submitRes.getTaskId(), "task-secret-1");
    assertFalse(submitRes.toString().contains("task-secret-1"));
    assertFalse(submitRes.toString().contains("t=secret"));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"task_status\":9,\"auth_url\":\"https://mp.weixin.qq.com/q?t=secret\","
      + "\"dispatch_info\":{\"provider\":\"倍通\",\"contact\":\"0411-88887777\",\"dispatch_time\":1700000000}}")
      .when(maService).post(eq(WxOpenMaAuthService.OPEN_MA_AUTH_QUERY), eq(Collections.singletonMap("taskid", "task-secret-1")));
    MaAuthQueryResult queryRes = authService.query("task-secret-1");
    assertFalse(queryRes.toString().contains("t=secret"));
    assertFalse(queryRes.getDispatchInfo().toString().contains("0411-88887777"));

    MaAuthResubmitParamAuthData reAuthData = new MaAuthResubmitParamAuthData();
    reAuthData.setTaskId("task-secret-1");
    MaAuthResubmitParam reParam = new MaAuthResubmitParam(reAuthData);
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"taskid\":\"task-secret-2\"}")
      .when(maService).post(eq(WxOpenMaAuthService.OPEN_MA_AUTH_RESUBMIT), eq(reParam));
    assertEquals(authService.resubmit(roundTripSerialize(reParam)).getTaskId(), "task-secret-2");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"mediaid\":\"m-auth-1\"}")
      .when(maService).upload(eq(WxOpenMaAuthService.OPEN_MA_AUTH_UPLOAD), any(CommonUploadParam.class));
    MaAuthUploadResult authUpload = authService.upload(new CommonUploadData("1.jpg", new ByteArrayInputStream(new byte[]{1}), 1));
    assertEquals(roundTripSerialize(authUpload).getMediaId(), "m-auth-1");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"identity_tree_list\":[{\"name\":\"个人\",\"node_id\":1}]}")
      .when(maService).get(eq(WxOpenMaAuthService.OPEN_MA_AUTH_IDENTITY), eq(null));
    MaAuthQueryIdentityTreeResult tree = authService.queryIdentityTree();
    assertEquals(roundTripSerialize(tree).getNodeList().get(0).getName(), "个人");

    // 认证及备案：audit_data 数组反序列化与向后兼容 + 脱敏
    WxOpenMaAuthAndIcpServiceImpl authAndIcpService = new WxOpenMaAuthAndIcpServiceImpl(maService);
    String queryIcpJson = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\",\"procedure_status\":23,\"orderid\":123,"
      + "\"icp_audit\":{\"audit_data\":[{\"key_name\":\"主体证件\",\"error\":\"不清晰\",\"suggest\":\"重新上传\"}],\"sms_verify_status\":1}"
      + "}";
    doReturn(queryIcpJson).when(maService)
      .post(eq(WxOpenMaAuthAndIcpService.QUERY_AUTH_AND_ICP), any(com.google.gson.JsonObject.class));
    WxOpenQueryAuthAndIcpResult icpRes = authAndIcpService.queryAuthAndIcp("proc-1");
    assertEquals(icpRes.getIcpAudit().getAuditData().getKeyName(), "主体证件");
    assertEquals(icpRes.getIcpAudit().getAuditDataList().size(), 1);
    assertFalse(icpRes.toString().contains("主体证件"));

    WxOpenSubmitAuthAndIcpParam submitAuthAndIcp = WxOpenSubmitAuthAndIcpParam.builder()
      .icpSubject(WxOpenSubmitAuthAndIcpParam.IcpSubject.builder()
        .principalInfo(WxOpenSubmitAuthAndIcpParam.SubjectPrincipalInfo.builder()
          .name("法人张三").certificateNumber("440100199001011234").mobile("13800003333").verifyTaskId("face-secret").build())
        .build())
      .build();
    assertFalse(submitAuthAndIcp.toString().contains("440100199001011234"));
    assertFalse(submitAuthAndIcp.toString().contains("13800003333"));
    assertFalse(submitAuthAndIcp.toString().contains("face-secret"));

    doThrow(new WxErrorException(new WxError(61090, "bad 440100199001011234")))
      .when(maService).post(eq(WxOpenMaAuthAndIcpService.SUBMIT_AUTH_AND_ICP), eq(submitAuthAndIcp));
    try {
      authAndIcpService.submitAuthAndIcp(submitAuthAndIcp);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 61090);
      assertFalse(e.getMessage().contains("440100199001011234"));
    }

    WxOpenSubmitAuthAndIcpResult icpSubmitRes = new WxOpenSubmitAuthAndIcpResult();
    icpSubmitRes.setProcedureId("proc-secret-1");
    icpSubmitRes.setPayUrl("https://pay.weixin.qq.com?t=paysecret");
    assertFalse(icpSubmitRes.toString().contains("proc-secret-1"));
    assertFalse(icpSubmitRes.toString().contains("paysecret"));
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
