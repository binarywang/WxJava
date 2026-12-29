package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.util.Arrays;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpSecurityService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityAdminOperLogRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityAdminOperLogResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityFileOperRecordRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityFileOperRecordResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityMemberOperLogRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityMemberOperLogResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityScreenOperRecordRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityScreenOperRecordResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityServerDomainIp;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 企业微信安全管理与审计日志接口离线单元测试。
 */
public class WxCpSecurityServiceTest {
  private static final String HOST = "https://api.test/custom";
  private WxCpService cpService;
  private WxCpSecurityService securityService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> HOST + call.getArgument(0));
    securityService = new WxCpSecurityServiceImpl(cpService);
  }

  @Test
  public void getServerDomainIp() throws Exception {
    WxCpService client = new WxCpServiceImpl();
    assertSame(client.getSecurityService(), client.getSecurityService());
    assertTrue(client.getSecurityService() instanceof WxCpSecurityServiceImpl);
    when(cpService.get(HOST + "/cgi-bin/security/get_server_domain_ip", null))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"domain_list\":[{\"domain\":\"i.work.weixin.qq.com\","
        + "\"universal_domian\":\"work.weixin.qq.com\",\"protocol\":\"TCP\","
        + "\"port\":[443,80],\"is_necessary\":1,\"description\":\"客户端长连接\"}],"
        + "\"ip_list\":[{\"ip\":\"115.238.203.110\",\"protocol\":\"TCP\","
        + "\"port\":[443,80],\"is_necessary\":1,\"description\":\"HTTPDNS解析\"}]}");
    WxCpSecurityServerDomainIp result = securityService.getServerDomainIp();
    assertTrue(result.success());
    assertEquals(result.getDomainList().size(), 1);
    assertEquals(result.getDomainList().get(0).getDomain(), "i.work.weixin.qq.com");
    assertEquals(result.getDomainList().get(0).getUniversalDomain(), "work.weixin.qq.com");
    assertEquals(result.getDomainList().get(0).getPort().size(), 2);
    assertEquals(result.getDomainList().get(0).getIsNecessary().intValue(), 1);
    assertEquals(result.getIpList().size(), 1);
    assertEquals(result.getIpList().get(0).getIp(), "115.238.203.110");
  }

  @Test
  public void hidesServerDomainIpErrors() throws Exception {
    when(cpService.get(HOST + "/cgi-bin/security/get_server_domain_ip", null))
      .thenReturn("{\"errcode\":48002,\"errmsg\":\"private-error-msg\"}");
    try {
      securityService.getServerDomainIp();
      fail("Expected WxErrorException");
    } catch (WxErrorException ex) {
      assertEquals(ex.getError().getErrorCode(), 48002);
      assertFalse(ex.getMessage().contains("private-error-msg"));
    }
  }

  @Test
  public void getFileOperRecord() throws Exception {
    WxCpSecurityFileOperRecordRequest request = new WxCpSecurityFileOperRecordRequest()
      .setStartTime(166666666L)
      .setEndTime(166666667L)
      .setUserIdList(Arrays.asList("zhangsan", "lisi"))
      .setOperation(new WxCpSecurityFileOperRecordRequest.Operation().setType(103).setSource(401))
      .setCursor("cursor-1")
      .setLimit(100);
    when(cpService.post(eq(HOST + "/cgi-bin/security/get_file_oper_record"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.get("start_time").getAsLong(), 166666666L);
      assertEquals(body.get("end_time").getAsLong(), 166666667L);
      assertEquals(body.getAsJsonArray("userid_list").size(), 2);
      assertEquals(body.getAsJsonObject("operation").get("type").getAsInt(), 103);
      assertEquals(body.get("cursor").getAsString(), "cursor-1");
      assertEquals(body.get("limit").getAsInt(), 100);
      return "{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":true,\"next_cursor\":\"next-1\","
        + "\"record_list\":[{\"time\":16666666666,\"userid\":\"zhangsan\","
        + "\"operation\":{\"type\":101,\"source\":401},\"file_info\":\"demo.jpg\","
        + "\"file_size\":405842,\"file_md5\":\"md5val\"},"
        + "{\"time\":16666666667,\"external_user\":{\"type\":2,\"name\":\"ext\",\"corp_name\":\"CorpA\"},"
        + "\"operation\":{\"type\":10001},\"file_info\":\"download\",\"applicant_name\":\"张三\"},"
        + "{\"time\":16666666668,\"userid\":\"lisi\",\"operation\":{\"type\":103,\"source\":401},"
        + "\"file_info\":\"dl\",\"device_type\":1,\"device_code\":\"dev-1\"}]}";
    });
    WxCpSecurityFileOperRecordResult result = securityService.getFileOperRecord(request);
    assertTrue(result.getHasMore());
    assertEquals(result.getNextCursor(), "next-1");
    assertEquals(result.getRecordList().size(), 3);
    assertEquals(result.getRecordList().get(0).getFileSize().longValue(), 405842L);
    assertEquals(result.getRecordList().get(0).getFileMd5(), "md5val");
    assertEquals(result.getRecordList().get(1).getExternalUser().getCorpName(), "CorpA");
    assertEquals(result.getRecordList().get(1).getApplicantName(), "张三");
    assertEquals(result.getRecordList().get(2).getDeviceType().intValue(), 1);
    assertEquals(result.getRecordList().get(2).getDeviceCode(), "dev-1");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getFileOperRecordRejectsOver14Days() throws Exception {
    WxCpSecurityFileOperRecordRequest request = new WxCpSecurityFileOperRecordRequest()
      .setStartTime(1000L)
      .setEndTime(1000L + 14L * 24 * 3600 + 1);
    try {
      securityService.getFileOperRecord(request);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void getScreenOperRecord() throws Exception {
    WxCpSecurityScreenOperRecordRequest request = new WxCpSecurityScreenOperRecordRequest()
      .setStartTime(166666666L)
      .setEndTime(166666667L)
      .setUserIdList(Arrays.asList("zhangsan", "lisi"))
      .setDepartmentIdList(Arrays.asList(2L, 3L))
      .setScreenShotType(1)
      .setCursor("cursor-screen")
      .setLimit(100);
    when(cpService.post(eq(HOST + "/cgi-bin/security/get_screen_oper_record"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.get("start_time").getAsLong(), 166666666L);
      assertEquals(body.getAsJsonArray("department_id_list").size(), 2);
      assertEquals(body.get("screen_shot_type").getAsInt(), 1);
      return "{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":true,\"next_cursor\":\"next-screen\","
        + "\"record_list\":[{\"time\":1788164413,\"userid\":\"zhangsan\",\"department_id\":2,"
        + "\"screen_shot_type\":1,\"screen_shot_content\":\"聊天\",\"system\":\"Mac\","
        + "\"operation_type\":2,\"ip\":\"14.22.11.188(广州市)\","
        + "\"device_info\":{\"platform\":\"Mac\",\"device_code\":\"DEV123\",\"device_model\":\"Mac16,7\","
        + "\"mac\":{\"mac_addr\":[\"36:99:71:2a:29:40\"],\"seq_no\":\"SN123\"},"
        + "\"windows\":{\"mac_addr\":[\"00:11:22:33:44:55\"],\"harddisk_uuid\":[\"HD1\"],"
        + "\"motherboard_uuid\":\"MB1\",\"domain\":\"corp.local\",\"pc_name\":\"PC-1\"},"
        + "\"mobile\":{\"type\":2}}}]}";
    });
    WxCpSecurityScreenOperRecordResult result = securityService.getScreenOperRecord(request);
    assertTrue(result.getHasMore());
    assertEquals(result.getNextCursor(), "next-screen");
    WxCpSecurityScreenOperRecordResult.RecordItem item = result.getRecordList().get(0);
    assertEquals(item.getDepartmentId().longValue(), 2L);
    assertEquals(item.getOperationType().intValue(), 2);
    assertEquals(item.getDeviceInfo().getPlatform(), "Mac");
    assertEquals(item.getDeviceInfo().getMac().getSeqNo(), "SN123");
    assertEquals(item.getDeviceInfo().getWindows().getMotherboardUuid(), "MB1");
    assertEquals(item.getDeviceInfo().getMobile().getType().intValue(), 2);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getScreenOperRecordRejectsOver100Departments() throws Exception {
    java.util.List<Long> deps = new java.util.ArrayList<>();
    for (long i = 0; i < 101; i++) {
      deps.add(i);
    }
    WxCpSecurityScreenOperRecordRequest request = new WxCpSecurityScreenOperRecordRequest()
      .setStartTime(1000L).setEndTime(2000L).setDepartmentIdList(deps);
    try {
      securityService.getScreenOperRecord(request);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void listMemberOperLog() throws Exception {
    WxCpSecurityMemberOperLogRequest request = new WxCpSecurityMemberOperLogRequest()
      .setStartTime(1724256000L)
      .setEndTime(1724860799L)
      .setOperType(1)
      .setUserId("sam")
      .setCursor("cur-1")
      .setLimit(2);
    when(cpService.post(eq(HOST + "/cgi-bin/security/member_oper_log/list"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.get("start_time").getAsLong(), 1724256000L);
      assertEquals(body.get("end_time").getAsLong(), 1724860799L);
      assertEquals(body.get("oper_type").getAsInt(), 1);
      assertEquals(body.get("userid").getAsString(), "sam");
      assertEquals(body.get("cursor").getAsString(), "cur-1");
      assertEquals(body.get("limit").getAsInt(), 2);
      return "{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":true,\"next_cursor\":\"next-m\","
        + "\"record_list\":[{\"time\":1724256000,\"userid\":\"sam\",\"oper_type\":1,"
        + "\"detail_info\":\"姓名：shel；手机号：15600000000\",\"ip\":\"183.40.88.*\"}]}";
    });
    WxCpSecurityMemberOperLogResult result = securityService.listMemberOperLog(request);
    assertTrue(result.getHasMore());
    assertEquals(result.getNextCursor(), "next-m");
    assertEquals(result.getRecordList().size(), 1);
    assertEquals(result.getRecordList().get(0).getUserId(), "sam");
    assertEquals(result.getRecordList().get(0).getOperType().intValue(), 1);
    assertEquals(result.getRecordList().get(0).getIp(), "183.40.88.*");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listMemberOperLogRejectsOver400Limit() throws Exception {
    WxCpSecurityMemberOperLogRequest request = new WxCpSecurityMemberOperLogRequest()
      .setStartTime(1724256000L).setEndTime(1724257000L).setLimit(401);
    try {
      securityService.listMemberOperLog(request);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void listAdminOperLog() throws Exception {
    WxCpSecurityAdminOperLogRequest request = new WxCpSecurityAdminOperLogRequest()
      .setStartTime(1724256000L)
      .setEndTime(1724860799L)
      .setOperType(2)
      .setUserId("sam")
      .setCursor("cur-admin")
      .setLimit(2);
    when(cpService.post(eq(HOST + "/cgi-bin/security/admin_oper_log/list"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.get("start_time").getAsLong(), 1724256000L);
      assertEquals(body.get("end_time").getAsLong(), 1724860799L);
      assertEquals(body.get("oper_type").getAsInt(), 2);
      assertEquals(body.get("userid").getAsString(), "sam");
      assertEquals(body.get("cursor").getAsString(), "cur-admin");
      assertEquals(body.get("limit").getAsInt(), 2);
      return "{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":true,\"next_cursor\":\"next-a\","
        + "\"record_list\":[{\"time\":1724256000,\"userid\":\"sam\",\"oper_type\":2,"
        + "\"detail_type\":7,\"detail_info\":\"姓名：shel；手机号：15600000000\",\"ip\":\"183.40.88.11\"}]}";
    });
    WxCpSecurityAdminOperLogResult result = securityService.listAdminOperLog(request);
    assertTrue(result.getHasMore());
    assertEquals(result.getNextCursor(), "next-a");
    assertEquals(result.getRecordList().size(), 1);
    assertEquals(result.getRecordList().get(0).getDetailType().intValue(), 7);
    assertEquals(result.getRecordList().get(0).getUserId(), "sam");
    assertEquals(result.getRecordList().get(0).getIp(), "183.40.88.11");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listAdminOperLogRejectsOver7Days() throws Exception {
    WxCpSecurityAdminOperLogRequest request = new WxCpSecurityAdminOperLogRequest()
      .setStartTime(1724256000L).setEndTime(1724256000L + 7L * 24 * 3600 + 1);
    try {
      securityService.listAdminOperLog(request);
    } finally {
      verifyNoInteractions(cpService);
    }
  }
}
