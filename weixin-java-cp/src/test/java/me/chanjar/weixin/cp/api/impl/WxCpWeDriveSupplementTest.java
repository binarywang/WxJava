package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import java.util.Collections;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpWeDriveCapacityResult;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpWeDriveFilePermissionResult;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpWeDriveFileUploadFinishResult;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpWeDriveFileUploadInitRequest;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpWeDriveFileUploadInitResult;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpWeDriveFileUploadPartRequest;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpWeDriveNewSpaceInfoResult;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpWeDriveProInfoResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxCpWeDriveSupplementTest {
  private WxCpService cp;
  private WxCpOaWeDriveServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpOaWeDriveServiceImpl(cp);
  }

  @Test
  public void shouldGetNewSpaceInfo() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/wedrive/new_space_info"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"space_info\":{"
        + "\"spaceid\":\"SP_1\",\"space_name\":\"研发空间\",\"space_sub_type\":0,"
        + "\"auth_list\":{\"auth_info\":[{\"type\":1,\"userid\":\"u1\",\"auth\":1},"
        + "{\"type\":2,\"departmentid\":\"10\",\"auth\":7}],\"quit_userid\":[\"u_old\"]},"
        + "\"secure_setting\":{\"enable_watermark\":true,\"add_member_only_admin\":true,"
        + "\"enable_share_url\":false,\"share_url_no_approve_default_auth\":2,\"default_file_scope\":2}}}");

    WxCpWeDriveNewSpaceInfoResult result = service.newSpaceInfo("SP_1");
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/wedrive/new_space_info"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("spaceid").getAsString(), "SP_1");
    assertTrue(result.success());
    assertEquals(result.getSpaceInfo().getSpaceName(), "研发空间");
    assertEquals(result.getSpaceInfo().getAuthList().getAuthInfo().size(), 2);
    assertEquals(result.getSpaceInfo().getAuthList().getAuthInfo().get(1).getDepartmentId(), "10");
    assertEquals(result.getSpaceInfo().getAuthList().getQuitUserId().get(0), "u_old");
    assertTrue(result.getSpaceInfo().getSecureSetting().getEnableWatermark());
    assertFalse(result.getSpaceInfo().getSecureSetting().getEnableShareUrl());
  }

  @Test
  public void shouldRejectBlankSpaceIdAndSanitizeError() throws Exception {
    try {
      service.newSpaceInfo(" ");
      fail("Expected blank spaceId failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("spaceId"));
    }

    when(cp.post(anyString(), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "err access_token=SECRET_WD")));
    try {
      service.newSpaceInfo("SP_1");
      fail("Expected sanitized WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("SECRET_WD"));
    }
  }

  @Test
  public void shouldGetFilePermission() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/wedrive/get_file_permission"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"share_range\":{\"enable_corp_internal\":true,\"corp_internal_auth\":1},"
        + "\"secure_setting\":{\"enable_readonly_copy\":true,\"ban_share_external\":true},"
        + "\"inherit_father_auth\":{\"inherit\":true,\"auth_list\":[{\"type\":1,\"userid\":\"u1\",\"auth\":1}]},"
        + "\"file_member_list\":[{\"type\":2,\"departmentid\":100,\"auth\":4}],"
        + "\"watermark\":{\"text\":\"机密\",\"margin_type\":2,\"force_by_space_admin\":true}}");

    WxCpWeDriveFilePermissionResult result = service.getFilePermission("FILE_1");
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/wedrive/get_file_permission"), bodyCaptor.capture());
    assertEquals(GsonParser.parse(bodyCaptor.getValue()).get("fileid").getAsString(), "FILE_1");
    assertTrue(result.success());
    assertTrue(result.getShareRange().getEnableCorpInternal());
    assertTrue(result.getSecureSetting().getBanShareExternal());
    assertTrue(result.getInheritFatherAuth().getInherit());
    assertEquals(result.getFileMemberList().get(0).getDepartmentId(), Long.valueOf(100L));
    assertEquals(result.getWatermark().getText(), "机密");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankFileIdOnGetFilePermission() throws Exception {
    service.getFilePermission(" ");
  }

  @Test
  public void shouldGetProInfoAndCapacity() throws Exception {
    when(cp.post("https://api.test/cgi-bin/wedrive/mng_pro_info", "{}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"is_pro\":true,\"total_vip_acct_num\":100,"
        + "\"use_vip_acct_num\":25,\"pro_expire_time\":1735660800}");
    when(cp.post("https://api.test/cgi-bin/wedrive/mng_capacity", "{}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"total_capacity_for_all\":107374182400,"
        + "\"total_capacity_for_vip\":1099511627776}");

    WxCpWeDriveProInfoResult proInfo = service.getProInfo();
    assertTrue(proInfo.success());
    assertTrue(proInfo.getIsPro());
    assertEquals(proInfo.getTotalVipAcctNum(), Long.valueOf(100L));
    assertEquals(proInfo.getUseVipAcctNum(), Long.valueOf(25L));
    assertEquals(proInfo.getProExpireTime(), Long.valueOf(1735660800L));

    WxCpWeDriveCapacityResult capacity = service.getCapacity();
    assertTrue(capacity.success());
    assertEquals(capacity.getTotalCapacityForAll(), Long.valueOf(107374182400L));
    assertEquals(capacity.getTotalCapacityForVip(), Long.valueOf(1099511627776L));

    verify(cp).post("https://api.test/cgi-bin/wedrive/mng_pro_info", "{}");
    verify(cp).post("https://api.test/cgi-bin/wedrive/mng_capacity", "{}");
  }

  @Test
  public void shouldChunkUploadFile() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/wedrive/file_upload_init"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"hit_exist\":false,\"upload_key\":\"UK_1\"}");
    when(cp.post(eq("https://api.test/cgi-bin/wedrive/file_upload_part"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    when(cp.post(eq("https://api.test/cgi-bin/wedrive/file_upload_finish"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"fileid\":\"FILE_UPLOADED\"}");

    WxCpWeDriveFileUploadInitRequest initReq = new WxCpWeDriveFileUploadInitRequest()
      .setSpaceId("SPACE_1")
      .setFatherId("SPACE_1")
      .setFileName("demo.zip")
      .setSize(1024L)
      .setBlockSha(Collections.singletonList("abcdef0123456789"))
      .setSkipPushCard(true);
    WxCpWeDriveFileUploadInitResult initRes = service.fileUploadInit(initReq);
    assertTrue(initRes.success());
    assertFalse(initRes.getHitExist());
    assertEquals(initRes.getUploadKey(), "UK_1");

    WxCpWeDriveFileUploadPartRequest partReq = new WxCpWeDriveFileUploadPartRequest()
      .setUploadKey("UK_1")
      .setIndex(1)
      .setFileBase64Content("AQID");
    WxCpBaseResp partRes = service.fileUploadPart(partReq);
    assertTrue(partRes.success());

    WxCpWeDriveFileUploadFinishResult finishRes = service.fileUploadFinish("UK_1");
    assertTrue(finishRes.success());
    assertEquals(finishRes.getFileId(), "FILE_UPLOADED");

    ArgumentCaptor<String> finishCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/wedrive/file_upload_finish"), finishCaptor.capture());
    assertEquals(GsonParser.parse(finishCaptor.getValue()).get("upload_key").getAsString(), "UK_1");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectInvalidChunkUploadInit() throws Exception {
    service.fileUploadInit(new WxCpWeDriveFileUploadInitRequest()
      .setFileName("demo.zip")
      .setSize(1024L)
      .setBlockSha(Collections.singletonList("sha1")));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectInvalidChunkUploadPartIndex() throws Exception {
    service.fileUploadPart(new WxCpWeDriveFileUploadPartRequest()
      .setUploadKey("UK_1")
      .setIndex(0)
      .setFileBase64Content("AQID"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectSlashInFileNameOnChunkUploadInit() throws Exception {
    service.fileUploadInit(new WxCpWeDriveFileUploadInitRequest()
      .setSpaceId("SPACE_1")
      .setFatherId("SPACE_1")
      .setFileName("dir/demo.zip")
      .setSize(1024L)
      .setBlockSha(Collections.singletonList("sha1")));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankBlockShaItemOnChunkUploadInit() throws Exception {
    service.fileUploadInit(new WxCpWeDriveFileUploadInitRequest()
      .setSpaceId("SPACE_1")
      .setFatherId("SPACE_1")
      .setFileName("demo.zip")
      .setSize(1024L)
      .setBlockSha(Collections.singletonList(" ")));
  }
}
