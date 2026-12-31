package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.WxCpApprovalDetailResult;
import me.chanjar.weixin.cp.bean.oa.WxCpCorpConfInfo;
import me.chanjar.weixin.cp.bean.oa.WxCpDialRecord;
import me.chanjar.weixin.cp.bean.oa.WxCpGetApprovalData;
import me.chanjar.weixin.cp.bean.oa.WxCpOaApplyEventRequest;
import me.chanjar.weixin.cp.bean.oa.WxCpUserVacationQuota;
import me.chanjar.weixin.cp.bean.oa.selfagent.WxCpOpenApprovalData;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 第一批企业微信路径审计子域2（公费电话与审批假期）离线单元测试.
 */
public class WxCpAuditBatch1Subdomain2Test {
  private WxCpService cpService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(invocation -> "https://api.test" + invocation.getArgument(0));
  }

  @Test
  public void testVacationCorpConfAndQuotaNewFields() throws Exception {
    WxCpOaServiceImpl service = new WxCpOaServiceImpl(cpService);
    when(cpService.get(eq("https://api.test/cgi-bin/oa/vacation/getcorpconf"), isNull()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"lists\":[{\"id\":1,\"name\":\"年假\",\"time_attr\":0,"
        + "\"duration_type\":0,\"perday_duration\":86400,\"is_newovertime\":1,\"enter_comp_time_limit\":6,"
        + "\"quota_attr\":{\"type\":1,\"quota_rule_type\":1,\"at_entry_date\":true,\"auto_reset_month_day\":1,"
        + "\"quota_rules\":{\"based_on_actual_work_time\":true,\"list\":[{\"quota\":432000,\"begin\":0,\"end\":1}]}},"
        + "\"expire_rule\":{\"type\":1,\"duration\":2,\"date\":{\"month\":12,\"day\":31},"
        + "\"extern_duration_enable\":true,\"extern_duration\":{\"month\":1,\"day\":15}}}]}");

    WxCpCorpConfInfo corpConf = service.getCorpConf();
    WxCpCorpConfInfo.CorpConf conf = corpConf.getLists().get(0);
    assertEquals(conf.getIsNewovertime(), Integer.valueOf(1));
    assertEquals(conf.getEnterCompTimeLimit(), Integer.valueOf(6));
    assertEquals(conf.getQuotaAttr().getQuotaRuleType(), Integer.valueOf(1));
    assertTrue(conf.getQuotaAttr().getAtEntryDate());
    assertTrue(conf.getQuotaAttr().getQuotaRules().getBasedOnActualWorkTime());
    assertEquals(conf.getQuotaAttr().getQuotaRules().getList().get(0).getQuota(), Long.valueOf(432000L));
    assertEquals(conf.getExpireRule().getDate().getMonth(), Integer.valueOf(12));
    assertTrue(conf.getExpireRule().getExternDurationEnable());
    assertEquals(conf.getExpireRule().getExternDuration().getDay(), Integer.valueOf(15));

    when(cpService.post(eq("https://api.test/cgi-bin/oa/vacation/getuservacationquota"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"lists\":[{\"id\":1,\"assignduration\":1296000,"
        + "\"usedduration\":0,\"leftduration\":1296000,\"vacationname\":\"病假\",\"real_assignduration\":86400}]}");
    WxCpUserVacationQuota quota = service.getUserVacationQuota("zhangsan");
    assertEquals(quota.getLists().get(0).getRealAssignDuration(), Integer.valueOf(86400));
  }

  @Test
  public void testApprovalDetailBatchApplyerAndSensitiveRedaction() throws Exception {
    WxCpOaServiceImpl service = new WxCpOaServiceImpl(cpService);
    when(cpService.post(eq("https://api.test/cgi-bin/oa/getapprovaldetail"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"info\":{\"sp_no\":\"201909270002\",\"sp_name\":\"报销\","
        + "\"batch_applyer\":{\"userid\":\"batch_secret_user\"},\"applyer\":{\"userid\":\"secret_applier\"}}}");

    WxCpApprovalDetailResult detail = service.getApprovalDetail("201909270002");
    assertNotNull(detail.getInfo().getBatchApplyer());
    assertEquals(detail.getInfo().getBatchApplyer().getUserId(), "batch_secret_user");
    assertFalse(detail.toString().contains("batch_secret_user"));
    assertFalse(detail.getInfo().toString().contains("secret_applier"));
  }

  @Test
  public void testDialRecordAndApprovalDataAndOpenApprovalRedaction() throws Exception {
    WxCpOaServiceImpl oaService = new WxCpOaServiceImpl(cpService);
    when(cpService.post(eq("https://api.test/cgi-bin/dial/get_dial_record"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"record\":[{\"call_time\":1536508800,"
        + "\"caller\":{\"userid\":\"caller_secret\",\"duration\":10},"
        + "\"callee\":[{\"phone\":\"13800138999\",\"userid\":\"callee_secret\",\"duration\":10}]}]}");

    List<WxCpDialRecord> records = oaService.getDialRecord(null, null, 0, 10);
    assertEquals(records.size(), 1);
    assertFalse(records.get(0).toString().contains("13800138999"));
    assertFalse(records.get(0).getCaller().toString().contains("caller_secret"));
    assertFalse(records.get(0).getCallee().get(0).toString().contains("13800138999"));

    WxCpGetApprovalData legacyData = WxCpGetApprovalData.fromJson("{\"errcode\":0,\"errmsg\":\"ok\",\"data\":[{"
      + "\"apply_name\":\"secret_name\",\"apply_user_id\":\"secret_uid\"}]}");
    assertFalse(legacyData.toString().contains("secret_name"));
    assertFalse(legacyData.getData().get(0).toString().contains("secret_uid"));

    WxCpOaApplyEventRequest applyReq = new WxCpOaApplyEventRequest().setCreatorUserId("secret_creator");
    assertFalse(applyReq.toString().contains("secret_creator"));

    WxCpOaAgentServiceImpl agentService = new WxCpOaAgentServiceImpl(cpService);
    when(cpService.post(eq("https://api.test/cgi-bin/corp/getopenapprovaldata"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"ThirdNo\":\"t1\",\"ApplyUsername\":\"secret_user\"}}");
    WxCpOpenApprovalData openData = agentService.getOpenApprovalData("t1");
    assertEquals(openData.getThirdNo(), "t1");
    assertFalse(openData.toString().contains("secret_user"));
  }

  @Test
  public void testOaValidationAndExceptionSanitization() throws Exception {
    WxCpOaServiceImpl oaService = new WxCpOaServiceImpl(cpService);
    try {
      oaService.setOneUserQuota("u1", 1, -1, 0, null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
      // expected
    }
    try {
      oaService.getApprovalData(200L, 100L, null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
      // expected
    }

    when(cpService.post(eq("https://api.test/cgi-bin/oa/getapprovaldetail"), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(301025).errorMsg("secret-approval-err").build()));
    try {
      oaService.getApprovalDetail("sp1");
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 301025);
      assertFalse(e.getMessage().contains("secret-approval-err"));
    }

    WxCpOaAgentServiceImpl agentService = new WxCpOaAgentServiceImpl(cpService);
    when(cpService.post(eq("https://api.test/cgi-bin/corp/getopenapprovaldata"), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40058).errorMsg("secret-open-approval").build()));
    try {
      agentService.getOpenApprovalData("t1");
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40058);
      assertFalse(e.getMessage().contains("secret-open-approval"));
    }
  }
}
