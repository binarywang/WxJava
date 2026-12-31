package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBatchCallback;
import me.chanjar.weixin.cp.bean.WxCpDepart;
import me.chanjar.weixin.cp.bean.WxCpInviteResult;
import me.chanjar.weixin.cp.bean.WxCpOpenUseridToUseridResult;
import me.chanjar.weixin.cp.bean.WxCpTagAddOrRemoveUsersResult;
import me.chanjar.weixin.cp.bean.WxCpTagGetResult;
import me.chanjar.weixin.cp.bean.WxCpUser;
import me.chanjar.weixin.cp.bean.WxCpUseridToOpenUserid;
import me.chanjar.weixin.cp.bean.WxCpUseridToOpenUseridResult;
import me.chanjar.weixin.cp.bean.export.WxCpExportRequest;
import me.chanjar.weixin.cp.bean.export.WxCpExportResult;
import me.chanjar.weixin.cp.bean.user.WxCpDeptUserResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 第二批企业微信路径审计子域1（开发指南/账号ID/通讯录/异步导入导出）离线单元测试.
 */
public class WxCpAuditBatch2Subdomain1Test {
  private WxCpService cpService;
  private WxCpUserServiceImpl userService;
  private WxCpDepartmentServiceImpl departmentService;
  private WxCpTagServiceImpl tagService;
  private WxCpExportServiceImpl exportService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(invocation -> "https://api.test" + invocation.getArgument(0));
    userService = new WxCpUserServiceImpl(cpService);
    departmentService = new WxCpDepartmentServiceImpl(cpService);
    tagService = new WxCpTagServiceImpl(cpService);
    exportService = new WxCpExportServiceImpl(cpService);
  }

  @Test
  public void testBatchImportWithCallbackAndTaskResultEncoding() throws Exception {
    List<String> capturedPosts = new ArrayList<>();
    List<String> capturedUrls = new ArrayList<>();
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(config.getApiUrl(anyString())).thenAnswer(invocation -> "https://api.test" + invocation.getArgument(0));

    WxCpServiceImpl baseService = new WxCpServiceImpl() {
      @Override
      public String getAccessToken(boolean forceRefresh) {
        return "tok";
      }

      @Override
      public String post(String url, String postData) {
        capturedUrls.add(url);
        capturedPosts.add(postData);
        return "{\"errcode\":0,\"errmsg\":\"ok\",\"jobid\":\"job_123\"}";
      }

      @Override
      public String get(String url, String queryParam) {
        capturedUrls.add(url);
        return "{\"errcode\":0,\"errmsg\":\"ok\",\"ip_list\":null}";
      }
    };
    baseService.setWxCpConfigStorage(config);

    WxCpBatchCallback callback = new WxCpBatchCallback()
      .setUrl("https://cb.secret/hook")
      .setToken("SECRET_CB_TOKEN")
      .setEncodingAesKey("SECRET_CB_AESKEY");
    assertFalse(callback.toString().contains("SECRET_CB_TOKEN"));
    assertFalse(callback.toString().contains("SECRET_CB_AESKEY"));
    assertFalse(callback.toString().contains("https://cb.secret/hook"));

    assertEquals(baseService.syncUser("media_1", Boolean.FALSE, callback), "job_123");
    JsonObject syncBody = GsonParser.parse(capturedPosts.get(0));
    assertEquals(syncBody.get("media_id").getAsString(), "media_1");
    assertFalse(syncBody.get("to_invite").getAsBoolean());
    assertEquals(syncBody.getAsJsonObject("callback").get("encodingaeskey").getAsString(), "SECRET_CB_AESKEY");

    baseService.replaceUser("media_2", Boolean.TRUE, callback);
    baseService.replaceParty("media_3", callback);
    JsonObject partyBody = GsonParser.parse(capturedPosts.get(2));
    assertFalse(partyBody.has("to_invite"));
    assertEquals(partyBody.get("media_id").getAsString(), "media_3");

    baseService.getTaskResult("job+a/b");
    assertEquals(capturedUrls.get(3), "https://api.test/cgi-bin/batch/getresult?jobid=job%2Ba%2Fb");

    assertEquals(baseService.getCallbackIp().length, 0);

    try {
      baseService.syncUser(" ", true, null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
  }

  @Test
  public void testUserValidationEncodingAndNumericSourceAgentId() throws Exception {
    when(cpService.get(anyString(), isNull())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"userid\":\"u1\"}");
    userService.getById("user/a b");
    verify(cpService).get(eq("https://api.test/cgi-bin/user/get?userid=user%2Fa+b"), isNull());

    when(cpService.post(anyString(), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"userid_list\":[{\"open_userid\":\"o1\",\"userid\":\"u1\"}]}");
    userService.openUseridToUserid(Collections.singletonList("o1"), "100001");
    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/batch/openuserid_to_userid"), captor.capture());
    JsonObject body = GsonParser.parse(captor.getValue());
    assertEquals(body.get("source_agentid").getAsLong(), 100001L);

    try {
      userService.listByDepartment(null, true, 0);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      userService.delete();
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      userService.getJoinQrCode(5);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      userService.getUserListId(null, 10001);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }

    when(cpService.get(anyString(), isNull()))
      .thenThrow(new WxErrorException(new WxError(40001, "leak_mobile_13800138000")));
    try {
      userService.authenticate("zhangsan");
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("13800138000"));
    }
  }

  @Test
  public void testDepartmentTagAndExportValidationEncodingAndSanitization() throws Exception {
    try {
      departmentService.get(null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      departmentService.delete(null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }

    when(cpService.get(anyString(), isNull())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"department\":null}");
    assertTrue(departmentService.list(null).isEmpty());

    try {
      tagService.addUsers2Tag("1", Collections.emptyList(), null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    when(cpService.get(anyString(), isNull())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    tagService.delete("tag+1/2");
    verify(cpService).get(eq("https://api.test/cgi-bin/tag/delete?tagid=tag%2B1%2F2"), isNull());

    try {
      exportService.simpleUser(null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    when(cpService.get(anyString(), isNull()))
      .thenThrow(new WxErrorException(new WxError(40001, "secret_export_url")));
    try {
      exportService.getResult("job_1");
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("secret_export_url"));
    }
  }

  @Test
  public void testSubdomain1BeansDesensitizedToStringAndSerializable() {
    WxCpUser user = new WxCpUser()
      .setUserId("secret_uid")
      .setName("secret_name")
      .setMobile("13900139000")
      .setEmail("secret@example.com")
      .setOpenUserId("secret_open_uid")
      .setAddress("secret_addr");
    assertFalse(user.toString().contains("secret_uid"));
    assertFalse(user.toString().contains("13900139000"));
    assertFalse(user.toString().contains("secret@example.com"));

    WxCpDepart depart = new WxCpDepart();
    depart.setName("研发部");
    depart.setDepartmentLeader(new String[]{"secret_leader"});
    assertFalse(depart.toString().contains("secret_leader"));

    WxCpTagGetResult tagGet = new WxCpTagGetResult();
    tagGet.setTagname("核心标签");
    tagGet.setUserlist(Collections.singletonList(user));
    assertFalse(tagGet.toString().contains("secret_uid"));

    WxCpTagAddOrRemoveUsersResult tagUsersResult = new WxCpTagAddOrRemoveUsersResult();
    tagUsersResult.setInvalidUsers("secret_inv_u");
    assertFalse(tagUsersResult.toString().contains("secret_inv_u"));

    WxCpInviteResult inviteResult = new WxCpInviteResult();
    inviteResult.setInvalidUsers(new String[]{"secret_inv_invite"});
    assertFalse(inviteResult.toString().contains("secret_inv_invite"));

    WxCpUseridToOpenUserid pair = new WxCpUseridToOpenUserid();
    pair.setUserid("secret_pair_uid");
    pair.setOpenUserid("secret_pair_open");
    assertFalse(pair.toString().contains("secret_pair_uid"));

    WxCpOpenUseridToUseridResult o2u = new WxCpOpenUseridToUseridResult();
    o2u.setUseridList(Collections.singletonList(pair));
    assertFalse(o2u.toString().contains("secret_pair_uid"));

    WxCpUseridToOpenUseridResult u2o = new WxCpUseridToOpenUseridResult();
    u2o.setOpenUseridList(Collections.singletonList(pair));
    assertFalse(u2o.toString().contains("secret_pair_open"));

    WxCpDeptUserResult deptUser = new WxCpDeptUserResult();
    WxCpDeptUserResult.DeptUserList duItem = new WxCpDeptUserResult.DeptUserList();
    duItem.setUserId("secret_du_uid");
    deptUser.setDeptUser(Collections.singletonList(duItem));
    assertFalse(deptUser.toString().contains("secret_du_uid"));
    assertFalse(duItem.toString().contains("secret_du_uid"));

    WxCpExportRequest exportReq = new WxCpExportRequest();
    exportReq.setEncodingAesKey("SECRET_EXPORT_KEY");
    exportReq.setBlockSize(1000000);
    assertFalse(exportReq.toString().contains("SECRET_EXPORT_KEY"));

    WxCpExportResult exportRes = new WxCpExportResult();
    WxCpExportResult.ExportData exportData = new WxCpExportResult.ExportData();
    exportData.setUrl("https://secret.export/download?token=abc");
    exportRes.setDataList(Collections.singletonList(exportData));
    assertTrue(exportData instanceof Serializable);
    assertFalse(exportRes.toString().contains("https://secret.export"));
    assertFalse(exportData.toString().contains("https://secret.export"));
  }
}
