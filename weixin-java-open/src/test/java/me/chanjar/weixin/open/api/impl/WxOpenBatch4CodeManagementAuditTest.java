package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.bean.ma.WxMaQrcodeParam;
import me.chanjar.weixin.open.bean.result.WxOpenMaGetCodePrivacyInfoResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaHistoryVersionResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaPageListResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaQueryAuditResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaQueryQuotaResult;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.executor.MaQrCodeApacheHttpRequestExecutor;
import me.chanjar.weixin.open.executor.MaQrCodeHttpComponentsRequestExecutor;
import me.chanjar.weixin.open.executor.MaQrCodeOkhttpRequestExecutor;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.message.BasicHeader;
import org.apache.http.entity.BasicHttpEntity;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台小程序代管代码审核与发布管理深度审计单元测试.
 */
public class WxOpenBatch4CodeManagementAuditTest {

  @Test
  public void testLatestAuditStatusPageQuotaPrivacyAndUndo() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"auditid\":12345,\"status\":1,\"reason\":\"驳回原因\","
      + "\"ScreenShot\":\"m1|m2\",\"user_version\":\"V1.5\",\"user_desc\":\"test\",\"submit_audit_time\":1640763673}")
      .when(maService).get(WxOpenMaService.API_GET_LATEST_AUDIT_STATUS, null);
    WxOpenMaQueryAuditResult auditRes = maService.getLatestAuditStatus();
    assertEquals(auditRes.getAuditId(), Long.valueOf(12345L));
    assertEquals(auditRes.getStatus(), Integer.valueOf(1));
    assertEquals(auditRes.getScreenShot(), "m1|m2");
    assertEquals(auditRes.getUserVersion(), "V1.5");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"page_list\":[\"index\",\"page/detail\"]}")
      .when(maService).get(WxOpenMaService.API_GET_PAGE, null);
    WxOpenMaPageListResult pageRes = maService.getPageList();
    assertEquals(pageRes.getPageList().size(), 2);

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"rest\":15,\"limit\":20,\"speedup_rest\":3,\"speedup_limit\":5}")
      .when(maService).get(WxOpenMaService.API_QUERY_QUOTA, null);
    WxOpenMaQueryQuotaResult quotaRes = maService.queryQuota();
    assertEquals(quotaRes.getRest(), Integer.valueOf(15));
    assertEquals(quotaRes.getSpeedupLimit(), Integer.valueOf(5));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"without_auth_list\":[\"wx.getLocation\"],\"without_conf_list\":[\"wx.onLocationChange\"]}")
      .when(maService).get(WxOpenMaService.API_GET_CODE_PRIVACY_INFO, null);
    WxOpenMaGetCodePrivacyInfoResult privacyRes = maService.getCodePrivacyInfo();
    assertEquals(privacyRes.getWithoutAuthList().get(0), "wx.getLocation");
    assertEquals(privacyRes.getWithoutConfList().get(0), "wx.onLocationChange");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).get(WxOpenMaService.API_UNDO_CODE_AUDIT, null);
    assertTrue(maService.undoCodeAudit().isSuccess());

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).get(WxOpenMaService.API_REVERT_GRAY_RELEASE, null);
    assertTrue(maService.revertGrayRelease().isSuccess());
  }

  @Test
  public void testRevertCodeReleaseWithAppVersionAndHistory() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"version_list\":[{\"app_version\":111,\"user_version\":\"1.0\",\"user_desc\":\"d\",\"commit_time\":1600000000}]}")
      .when(maService).get(WxOpenMaService.API_REVERT_CODE_RELEASE, "action=get_history_version");
    WxOpenMaHistoryVersionResult history = maService.getHistoryVersion();
    assertEquals(history.getVersions().size(), 1);
    assertEquals(history.getVersions().get(0).getAppVersion(), Integer.valueOf(111));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).get(WxOpenMaService.API_REVERT_CODE_RELEASE, null);
    assertTrue(maService.revertCodeRelease().isSuccess());
    assertTrue(maService.revertCodeRelease(null).isSuccess());

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).get(WxOpenMaService.API_REVERT_CODE_RELEASE, "app_version=111");
    WxOpenResult revertResult = maService.revertCodeRelease(111);
    assertTrue(revertResult.isSuccess());
    verify(maService).get(WxOpenMaService.API_REVERT_CODE_RELEASE, "app_version=111");
    assertTrue(WxOpenMaService.class.getMethod("revertCodeRelease", Integer.class).isDefault());
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testQrcodeParamAndConsistentErrorHandlingAcrossExecutors() throws Exception {
    WxMaQrcodeParam param = WxMaQrcodeParam.create("pages/index?scene=1");
    param.addPageParam("k", "v");
    assertEquals(param.getRequestPath(), "pages/index?scene=1&k=v");
    assertEquals(roundTripSerialize(param).getRequestPath(), "pages/index?scene=1&k=v");

    String errJson = "{\"errcode\":40001,\"errmsg\":\"invalid credential\"}";

    // OkHttp executor: verifies JSON/charset error handling and response closure
    RequestHttp<OkHttpClient, me.chanjar.weixin.common.util.http.okhttp.OkHttpProxyInfo> okHttpReq = mock(RequestHttp.class);
    OkHttpClient okClient = mock(OkHttpClient.class);
    Call okCall = mock(Call.class);
    Response okResp = new Response.Builder()
      .request(new Request.Builder().url("https://api.weixin.qq.com/wxa/get_qrcode").build())
      .protocol(Protocol.HTTP_1_1)
      .code(200)
      .message("OK")
      .header("Content-Type", "application/json; charset=utf-8")
      .body(ResponseBody.create(MediaType.parse("application/json; charset=utf-8"), errJson))
      .build();
    when(okHttpReq.getRequestHttpClient()).thenReturn(okClient);
    when(okClient.newCall(any(Request.class))).thenReturn(okCall);
    when(okCall.execute()).thenReturn(okResp);
    try {
      new MaQrCodeOkhttpRequestExecutor(okHttpReq).execute("https://api.weixin.qq.com/wxa/get_qrcode", param, WxType.MiniApp);
      fail("预期 OkHttp 执行器抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
    }

    // Apache HttpClient executor
    RequestHttp<org.apache.http.impl.client.CloseableHttpClient, org.apache.http.HttpHost> apacheReq = mock(RequestHttp.class);
    org.apache.http.impl.client.CloseableHttpClient apacheClient = mock(org.apache.http.impl.client.CloseableHttpClient.class);
    org.apache.http.client.methods.CloseableHttpResponse apacheResp = mock(org.apache.http.client.methods.CloseableHttpResponse.class);
    BasicHttpEntity apacheEntity = new BasicHttpEntity();
    apacheEntity.setContent(new ByteArrayInputStream(errJson.getBytes(StandardCharsets.UTF_8)));
    when(apacheReq.getRequestHttpClient()).thenReturn(apacheClient);
    when(apacheClient.execute(any(org.apache.http.client.methods.HttpGet.class))).thenReturn(apacheResp);
    when(apacheResp.getStatusLine())
      .thenReturn(new org.apache.http.message.BasicStatusLine(org.apache.http.HttpVersion.HTTP_1_1, 200, "OK"));
    when(apacheResp.getEntity()).thenReturn(apacheEntity);
    when(apacheResp.getHeaders("Content-Type"))
      .thenReturn(new org.apache.http.Header[]{new org.apache.http.message.BasicHeader("Content-Type", "text/plain; charset=utf-8")});
    try {
      new MaQrCodeApacheHttpRequestExecutor(apacheReq).execute("https://api.weixin.qq.com/wxa/get_qrcode", param, WxType.MiniApp);
      fail("预期 Apache HttpClient 执行器抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
    }

    // HttpComponents 5 executor
    RequestHttp<CloseableHttpClient, org.apache.hc.core5.http.HttpHost> hcReq = mock(RequestHttp.class);
    CloseableHttpClient hcClient = mock(CloseableHttpClient.class);
    org.apache.hc.core5.http.message.BasicClassicHttpResponse rawHcResp =
      new org.apache.hc.core5.http.message.BasicClassicHttpResponse(200, "OK");
    rawHcResp.addHeader("Content-Type", "application/json; charset=utf-8");
    rawHcResp.setEntity(new org.apache.hc.core5.http.io.entity.BasicHttpEntity(
      new ByteArrayInputStream(errJson.getBytes(StandardCharsets.UTF_8)),
      org.apache.hc.core5.http.ContentType.APPLICATION_JSON));
    CloseableHttpResponse hcResp = CloseableHttpResponse.adapt(rawHcResp);
    when(hcReq.getRequestHttpClient()).thenReturn(hcClient);
    when(hcClient.execute(any(HttpGet.class))).thenReturn(hcResp);
    try {
      new MaQrCodeHttpComponentsRequestExecutor(hcReq).execute("https://api.weixin.qq.com/wxa/get_qrcode", param, WxType.MiniApp);
      fail("预期 HttpComponents 5 执行器抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
    }
    assertNotNull(WxOpenMaService.API_TEST_QRCODE);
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
