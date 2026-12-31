package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.bean.CommonUploadData;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.open.api.WxOpenMaIcpService;
import me.chanjar.weixin.open.bean.CommonUploadMultiParam;
import me.chanjar.weixin.open.bean.icp.WxOpenApplyIcpFilingParam;
import me.chanjar.weixin.open.bean.icp.WxOpenApplyIcpFilingResult;
import me.chanjar.weixin.open.bean.icp.WxOpenIcpCreateIcpVerifyTaskResult;
import me.chanjar.weixin.open.bean.icp.WxOpenIcpEntranceInfoResult;
import me.chanjar.weixin.open.bean.icp.WxOpenIcpVerifyTaskResult;
import me.chanjar.weixin.open.bean.icp.WxOpenOnlineIcpOrderResult;
import me.chanjar.weixin.open.bean.icp.WxOpenQueryIcpCertificateTypeResult;
import me.chanjar.weixin.open.bean.icp.WxOpenQueryIcpDistrictCodeResult;
import me.chanjar.weixin.open.bean.icp.WxOpenQueryIcpNrlxTypesResult;
import me.chanjar.weixin.open.bean.icp.WxOpenQueryIcpServiceContentTypesResult;
import me.chanjar.weixin.open.bean.icp.WxOpenQueryIcpSubjectTypeResult;
import me.chanjar.weixin.open.bean.icp.WxOpenUploadIcpMediaParam;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台审计清零 Batch4：小程序 ICP 备案全流程（项 38~51）单元测试.
 */
public class WxOpenAudit2Batch4IcpRecordTest {

  @Test
  public void testIcpRecordQueriesApplyCancelVerifyAndSanitization() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaIcpService.QUERY_ICP_VERIFY_TASK));
    assertTrue(maService.isSensitiveRequest(WxOpenMaIcpService.CREATE_ICP_VERIFY_TASK));
    assertTrue(maService.isSensitiveRequest(WxOpenMaIcpService.UPLOAD_ICP_MEDIA));
    assertTrue(maService.isSensitiveRequest(WxOpenMaIcpService.CANCEL_APPLY_ICP_FILING));
    assertTrue(maService.isSensitiveRequest(WxOpenMaIcpService.APPLY_ICP_FILING));
    assertTrue(maService.isSensitiveRequest(WxOpenMaIcpService.CANCEL_ICP_FILING));
    assertTrue(maService.isSensitiveRequest(WxOpenMaIcpService.GET_ICP_ENTRANCE_INFO));
    assertTrue(maService.isSensitiveRequest(WxOpenMaIcpService.GET_ONLINE_ICP_ORDER));
    assertTrue(maService.isSensitiveRequest(WxOpenMaIcpService.GET_ICP_MEDIA));

    WxOpenMaIcpServiceImpl icpService = new WxOpenMaIcpServiceImpl(maService);

    // 项 38：获取备案状态及驳回原因
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"info\":{\"status\":3,\"available\":1,\"audit_data\":[{\"key_name\":\"证件号\",\"error\":\"有误\"}]}}")
      .when(maService).get(WxOpenMaIcpService.GET_ICP_ENTRANCE_INFO, null);
    WxOpenIcpEntranceInfoResult entranceRes = icpService.getIcpEntranceInfo();
    assertEquals(entranceRes.getInfo().getStatus(), Integer.valueOf(3));
    assertFalse(entranceRes.toString().contains("证件号"));

    // 项 39：getIcpMedia URL 编码与异常脱敏
    RequestHttp<?, ?> reqHttp = mock(RequestHttp.class);
    doReturn(HttpClientType.APACHE_HTTP).when(reqHttp).getRequestType();
    doReturn(reqHttp).when(maService).getRequestHttp();
    doReturn(new java.io.File("/tmp/icp.jpg")).when(maService)
      .execute(any(), eq(WxOpenMaIcpService.GET_ICP_MEDIA), eq("media_id=id%2Bwith%26param"));
    icpService.getIcpMedia("id+with&param");
    verify(maService).execute(any(), eq(WxOpenMaIcpService.GET_ICP_MEDIA), eq("media_id=id%2Bwith%26param"));

    // 项 40：已备案详情（对象结构 icp_applets + 脱敏）
    String onlineJson = "{\"icp_subject\":{\"principal_info\":{\"name\":\"张三\",\"certificate_number\":\"440100199001011234\"}},"
      + "\"icp_applets\":{\"base_info\":{\"appid\":\"wx1\"},\"principal_info\":{\"mobile\":\"13800004444\"}}}";
    doReturn(onlineJson).when(maService).get(WxOpenMaIcpService.GET_ONLINE_ICP_ORDER, null);
    WxOpenOnlineIcpOrderResult onlineRes = icpService.getOnlineIcpOrder();
    assertEquals(onlineRes.getIcpApplets().getBaseInfo().getAppId(), "wx1");
    assertFalse(onlineRes.toString().contains("440100199001011234"));
    assertFalse(onlineRes.toString().contains("13800004444"));

    // 项 41~45：基础类型查询及序列化
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"items\":[{\"type\":2,\"name\":\"居民身份证\"}]}")
      .when(maService).get(WxOpenMaIcpService.QUERY_ICP_CERTIFICATE_TYPES, null);
    WxOpenQueryIcpCertificateTypeResult certRes = icpService.queryIcpCertificateTypes();
    assertEquals(roundTripSerialize(certRes).getItems().get(0).getType(), Integer.valueOf(2));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"items\":[{\"type\":1,\"code\":110000,\"name\":\"北京市\"}]}")
      .when(maService).get(WxOpenMaIcpService.QUERY_ICP_DISTRICT_CODE, null);
    WxOpenQueryIcpDistrictCodeResult distRes = icpService.queryIcpDistrictCode();
    assertEquals(roundTripSerialize(distRes).getItems().get(0).getName(), "北京市");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"items\":[{\"type\":24,\"name\":\"以上都不涉及\"}]}")
      .when(maService).get(WxOpenMaIcpService.QUERY_ICP_NRLX_TYPES, null);
    WxOpenQueryIcpNrlxTypesResult nrlxRes = icpService.queryIcpNrlxTypes();
    assertEquals(roundTripSerialize(nrlxRes).getItems().get(0).getType(), Integer.valueOf(24));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"items\":[{\"type\":3,\"parent_type\":0,\"name\":\"工具\"}]}")
      .when(maService).get(WxOpenMaIcpService.QUERY_ICP_SERVICE_CONTENT_TYPES, null);
    WxOpenQueryIcpServiceContentTypesResult contentRes = icpService.queryIcpServiceContentTypes();
    assertEquals(roundTripSerialize(contentRes).getItems().get(0).getName(), "工具");

    doReturn("{\"items\":[{\"type\":5,\"name\":\"个人\"}]}")
      .when(maService).get(WxOpenMaIcpService.QUERY_ICP_SUBJECT_TYPES, null);
    WxOpenQueryIcpSubjectTypeResult subjectRes = icpService.queryIcpSubjectTypes();
    assertEquals(roundTripSerialize(subjectRes).getItems().get(0).getName(), "个人");

    // 项 46：applyIcpFiling 敏感字段脱敏、序列化与异常脱敏
    WxOpenApplyIcpFilingParam applyParam = WxOpenApplyIcpFilingParam.builder()
      .icpSubject(WxOpenApplyIcpFilingParam.Subject.builder()
        .principalInfo(WxOpenApplyIcpFilingParam.SubjectPrincipalInfo.builder()
          .name("王五secret").certificateNumber("440100199102029999").mobile("13900005555").verifyTaskId("face-task-secret").build())
        .legalPersonInfo(WxOpenApplyIcpFilingParam.SubjectLegaPersonInfo.builder()
          .name("法人李四").certificateNumber("440100198801018888").build())
        .build())
      .icpMaterials(WxOpenApplyIcpFilingParam.Materials.builder()
        .commitmentLetter(Collections.singletonList("media-commit-secret"))
        .build())
      .build();
    assertFalse(applyParam.toString().contains("440100199102029999"));
    assertFalse(applyParam.toString().contains("13900005555"));
    assertFalse(applyParam.toString().contains("face-task-secret"));
    assertFalse(applyParam.toString().contains("440100198801018888"));
    assertFalse(applyParam.toString().contains("media-commit-secret"));
    assertEquals(roundTripSerialize(applyParam).getIcpMaterials().getCommitmentLetter().get(0), "media-commit-secret");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"hints\":[]}")
      .when(maService).post(eq(WxOpenMaIcpService.APPLY_ICP_FILING), eq(applyParam));
    WxOpenApplyIcpFilingResult applyRes = icpService.applyIcpFiling(applyParam);
    assertTrue(applyRes.isSuccess());

    doThrow(new WxErrorException(new WxError(86329, "bad 440100199102029999")))
      .when(maService).post(eq(WxOpenMaIcpService.APPLY_ICP_FILING), eq(applyParam));
    try {
      icpService.applyIcpFiling(applyParam);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 86329);
      assertFalse(e.getMessage().contains("440100199102029999"));
    }

    // 项 47：撤回备案申请
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(WxOpenMaIcpService.CANCEL_APPLY_ICP_FILING, "{}");
    assertTrue(icpService.cancelApplyIcpFiling().isSuccess());

    // 项 48：注销备案支持可选 reason_type
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaIcpService.CANCEL_ICP_FILING), any(JsonObject.class));
    WxOpenResult cancelRes = icpService.cancelIcpFiling(2, 1);
    assertTrue(cancelRes.isSuccess());
    ArgumentCaptor<JsonObject> cancelBody = ArgumentCaptor.forClass(JsonObject.class);
    verify(maService).post(eq(WxOpenMaIcpService.CANCEL_ICP_FILING), cancelBody.capture());
    assertEquals(cancelBody.getValue().get("cancel_type").getAsInt(), 2);
    assertEquals(cancelBody.getValue().get("reason_type").getAsInt(), 1);
    assertTrue(WxOpenMaIcpService.class.getMethod("cancelIcpFiling", Integer.class, Integer.class).isDefault());

    // 项 49/50：人脸核身发起与查询脱敏
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"task_id\":\"verify-secret-1\",\"verify_url\":\"https://mp.weixin.qq.com/face?t=secret\"}")
      .when(maService).post(eq(WxOpenMaIcpService.CREATE_ICP_VERIFY_TASK), any(JsonObject.class));
    WxOpenIcpCreateIcpVerifyTaskResult verifyCreate = icpService.createIcpVerifyTask(true);
    assertEquals(verifyCreate.getTaskId(), "verify-secret-1");
    assertFalse(verifyCreate.toString().contains("verify-secret-1"));
    assertFalse(verifyCreate.toString().contains("t=secret"));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"is_finish\":true,\"face_status\":3}")
      .when(maService).post(eq(WxOpenMaIcpService.QUERY_ICP_VERIFY_TASK), any(JsonObject.class));
    WxOpenIcpVerifyTaskResult verifyQuery = icpService.queryIcpVerifyTask("verify-secret-1");
    assertTrue(verifyQuery.getFinish());
    assertEquals(verifyQuery.getFaceStatus(), Integer.valueOf(3));

    // 项 51：uploadIcpMedia certificate_type 为空时不传 "null" 字符串
    WxOpenUploadIcpMediaParam mediaParam = WxOpenUploadIcpMediaParam.builder()
      .type("image")
      .certificateType(null)
      .icpOrderField("icp_materials.commitment_letter")
      .media(new CommonUploadData("c.jpg", new ByteArrayInputStream(new byte[]{1}), 1))
      .build();
    CommonUploadMultiParam multiParam = mediaParam.toCommonUploadMultiParam();
    for (CommonUploadMultiParam.NormalParam np : multiParam.getNormalParams()) {
      assertFalse("certificate_type".equals(np.getName()));
    }
    assertNotNullWxGson(WxOpenGsonBuilder.create().toJson(applyRes));
  }

  private static void assertNotNullWxGson(String json) {
    assertTrue(json != null && !json.isEmpty());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testCancelIcpFilingRejectsInvalidReasonType() throws Exception {
    new WxOpenMaIcpServiceImpl(mock(WxOpenMaServiceImpl.class)).cancelIcpFiling(1, 3);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetIcpMediaRejectsBlankMediaId() throws Exception {
    new WxOpenMaIcpServiceImpl(mock(WxOpenMaServiceImpl.class)).getIcpMedia(" ");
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
