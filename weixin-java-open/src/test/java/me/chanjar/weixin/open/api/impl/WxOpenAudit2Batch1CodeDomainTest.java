package me.chanjar.weixin.open.api.impl;

import cn.binarywang.wx.miniapp.bean.WxMaAuditMediaUploadResult;
import cn.binarywang.wx.miniapp.bean.code.WxMaCodeSubmitAuditItem;
import cn.binarywang.wx.miniapp.bean.code.WxMaCodeSubmitAuditUgcDeclare;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.bean.ma.WxMaPrefetchDomain;
import me.chanjar.weixin.open.bean.message.WxOpenMaSubmitAuditMessage;
import me.chanjar.weixin.open.bean.result.WxOpenMaDomainConfirmFileResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaDomainResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaPrefetchDomainResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaQueryAuditResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaSubmitAuditResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaVisitStatusResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaWeappSupportVersionResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaWebDomainResult;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.result.WxOpenVersioninfoResult;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台审计清零 Batch1：代管小程序代码版本/审核与域名管理（项 1~17）单元测试.
 */
public class WxOpenAudit2Batch1CodeDomainTest {

  @Test
  public void testCodeSupportVersionVisitReleaseAuditAndMedia() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"now_version\":\"2.10.0\",\"uv_info\":{\"items\":[{\"version\":\"2.10.0\",\"percentage\":80}]}}")
      .when(maService).post(eq(WxOpenMaService.API_GET_WEAPP_SUPPORT_VERSION), anyString());
    WxOpenMaWeappSupportVersionResult supportRes = maService.getSupportVersionInfo();
    assertEquals(supportRes.getNowVersion(), "2.10.0");
    assertEquals(roundTripSerialize(supportRes).getUvInfo().getItems().get(0).getPercentage(), Integer.valueOf(80));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaService.API_SET_WEAPP_SUPPORT_VERSION), anyString());
    assertTrue(maService.setSupportVersionInfo("2.10.0").isSuccess());

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaService.API_CHANGE_VISITSTATUS), anyString());
    assertTrue(maService.changeVisitStatus("close").isSuccess());
    assertTrue(maService.changeVisitStatus("open").isSuccess());

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"status\":1}").when(maService).post(eq(WxOpenMaService.API_GET_VISITSTATUS), eq("{}"));
    WxOpenMaVisitStatusResult visitStatus = maService.getVisitStatus();
    assertEquals(roundTripSerialize(visitStatus).getStatus(), Integer.valueOf(1));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"exp_info\":{\"exp_time\":1600000000,\"exp_version\":\"1.0\",\"exp_desc\":\"exp\"},"
      + "\"release_info\":{\"release_time\":1600000100,\"release_version\":\"1.1\",\"release_desc\":\"rel\"}}")
      .when(maService).post(eq(WxOpenMaService.API_GET_VERSION_INFO), anyString());
    WxOpenVersioninfoResult versionInfo = maService.getVersionInfo();
    assertEquals(roundTripSerialize(versionInfo).getExpInfo().getExpVersion(), "1.0");
    assertEquals(versionInfo.getReleaseInfo().getReleaseVersion(), "1.1");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaService.API_RELEASE), eq("{}"));
    assertTrue(maService.releaseAudited().isSuccess());

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"status\":4,\"reason\":\"延后\"}")
      .when(maService).post(eq(WxOpenMaService.API_GET_AUDIT_STATUS), anyString());
    WxOpenMaQueryAuditResult auditRes = maService.getAuditStatus(1001L);
    assertEquals(auditRes.getStatus(), Integer.valueOf(4));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaService.API_SPEED_AUDIT), anyString());
    assertTrue(maService.speedAudit(1001L));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"auditid\":2026}")
      .when(maService).post(eq(WxOpenMaService.API_SUBMIT_AUDIT), anyString());

    WxOpenMaSubmitAuditMessage msg = new WxOpenMaSubmitAuditMessage();
    WxMaCodeSubmitAuditItem item = new WxMaCodeSubmitAuditItem();
    item.setAddress("pages/index/index");
    msg.setItemList(Collections.singletonList(item));
    WxMaCodeSubmitAuditUgcDeclare ugc = new WxMaCodeSubmitAuditUgcDeclare();
    ugc.setScene(new Integer[]{1, 4});
    ugc.setMethod(new Integer[]{1});
    ugc.setHasAuditTeam(1);
    ugc.setAuditDesc("人工与机器双审");
    msg.setUgcDeclare(ugc);
    WxOpenMaSubmitAuditResult submitRes = maService.submitAudit(msg);
    assertEquals(submitRes.getAuditId(), Long.valueOf(2026L));

    ArgumentCaptor<String> submitBody = ArgumentCaptor.forClass(String.class);
    verify(maService).post(eq(WxOpenMaService.API_SUBMIT_AUDIT), submitBody.capture());
    JsonObject parsed = JsonParser.parseString(submitBody.getValue()).getAsJsonObject();
    assertTrue(parsed.has("ugc_declare"));
    assertEquals(parsed.getAsJsonObject("ugc_declare").get("has_audit_team").getAsInt(), 1);

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"type\":\"image\",\"mediaid\":\"m-123\"}")
      .when(maService).upload(eq(WxOpenMaService.API_AUDIT_UPLOAD_MEDIA), any(CommonUploadParam.class));
    File tmp = File.createTempFile("audit-media", ".png");
    tmp.deleteOnExit();
    WxMaAuditMediaUploadResult uploadRes = maService.uploadMedia(tmp);
    assertEquals(uploadRes.getMediaId(), "m-123");
  }

  @Test
  public void testDomainModifyPrefetchAndWebviewContracts() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"requestdomain\":[\"https://a.com\"],\"no_icp_domain\":[\"https://noicp.com\"]}")
      .when(maService).post(eq(WxOpenMaService.API_MODIFY_DOMAIN), anyString());
    WxOpenMaDomainResult domainRes = maService.modifyDomain("add", Collections.singletonList("https://a.com"),
      null, null, null, null, null);
    assertEquals(domainRes.getRequestDomain().get(0), "https://a.com");
    assertEquals(domainRes.getNoIcpDomain().get(0), "https://noicp.com");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaService.API_MODIFY_DOMAIN_DIRECTLY), anyString());
    assertNotNull(maService.modifyDomainDirectly("get", null, null, null, null, null, null));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"webviewdomain\":[\"https://wv.com\"]}")
      .when(maService).post(eq(WxOpenMaService.API_SET_WEBVIEW_DOMAIN), anyString());
    WxOpenMaWebDomainResult wvRes = maService.setWebViewDomainInfo(null, null);
    assertEquals(wvRes.getWebviewdomainList().get(0), "https://wv.com");
    ArgumentCaptor<String> wvBody = ArgumentCaptor.forClass(String.class);
    verify(maService).post(eq(WxOpenMaService.API_SET_WEBVIEW_DOMAIN), wvBody.capture());
    assertEquals(wvBody.getValue(), "{}");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"webviewdomain\":[\"https://wv2.com\"]}")
      .when(maService).post(eq(WxOpenMaService.API_SET_WEBVIEW_DOMAIN_DIRECTLY), anyString());
    assertEquals(maService.setWebViewDomainDirectlyInfo("set", Collections.singletonList("https://wv2.com"))
      .getWebviewdomainList().get(0), "https://wv2.com");

    assertTrue(maService.isSensitiveRequest(WxOpenMaService.API_GET_WEBVIEW_DOMAIN_CONFIRM_FILE));
    assertTrue(maService.isSensitiveRequest(WxOpenMaService.API_GET_WEBVIEW_DOMAIN_CONFIRM_FILE + "?access_token=t"));
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"file_name\":\"verify.txt\",\"file_content\":\"secret-verify-content\"}")
      .when(maService).post(eq(WxOpenMaService.API_GET_WEBVIEW_DOMAIN_CONFIRM_FILE), eq("{}"));
    WxOpenMaDomainConfirmFileResult confirmFile = maService.getWebviewDomainConfirmFile();
    assertEquals(confirmFile.getFileName(), "verify.txt");
    assertFalse(confirmFile.toString().contains("secret-verify-content"));

    doThrow(new WxErrorException(new WxError(61095, "leak secret-verify-content")))
      .when(maService).post(eq(WxOpenMaService.API_GET_WEBVIEW_DOMAIN_CONFIRM_FILE), eq("{}"));
    try {
      maService.getWebviewDomainConfirmFile();
      fail("预期 getWebviewDomainConfirmFile 抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 61095);
      assertFalse(e.getMessage().contains("secret-verify-content"));
    }

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"prefetch_dns_domain\":[{\"url\":\"d1.com\",\"status\":0}],\"size_limit\":5}")
      .when(maService).get(WxOpenMaService.API_GET_PREFETCH_DOMAIN, null);
    WxOpenMaPrefetchDomainResult prefetchRes = maService.getPrefetchDomain();
    assertEquals(roundTripSerialize(prefetchRes).getPrefetchDnsDomain().get(0).getUrl(), "d1.com");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaService.API_WX_SET_PREFETCH_DOMAIN), anyString());
    WxMaPrefetchDomain prefetchReq = new WxMaPrefetchDomain();
    WxMaPrefetchDomain.DnsDomain dns = new WxMaPrefetchDomain.DnsDomain();
    dns.setUrl("d1.com");
    prefetchReq.setPrefetchDnsDomain(Collections.singletonList(dns));
    WxOpenResult setPrefetchRes = maService.setPrefetchDomain(roundTripSerialize(prefetchReq));
    assertTrue(setPrefetchRes.isSuccess());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testChangeVisitStatusRejectsInvalidAction() throws Exception {
    mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS).changeVisitStatus("pause");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testSubmitAuditRejectsOverFiveItems() throws Exception {
    WxOpenMaSubmitAuditMessage msg = new WxOpenMaSubmitAuditMessage();
    msg.setItemList(Arrays.asList(
      new WxMaCodeSubmitAuditItem(), new WxMaCodeSubmitAuditItem(),
      new WxMaCodeSubmitAuditItem(), new WxMaCodeSubmitAuditItem(),
      new WxMaCodeSubmitAuditItem(), new WxMaCodeSubmitAuditItem()));
    mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS).submitAudit(msg);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testModifyDomainRejectsBlankAction() throws Exception {
    mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS).modifyDomain(" ", null, null, null, null, null, null);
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
