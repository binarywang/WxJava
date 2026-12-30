package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureApplyIdListRequest;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureApplyIdListResult;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureApprovalInfoResult;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureSetApprovalDetailRequest;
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

public class WxCpAdvancedFeatureServiceTest {
  private WxCpService cp;
  private WxCpAdvancedFeatureServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpAdvancedFeatureServiceImpl(cp);
  }

  @Test
  public void shouldSetApprovalDetail() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/advanced_feature/set_approval_detail"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpAdvancedFeatureSetApprovalDetailRequest request = new WxCpAdvancedFeatureSetApprovalDetailRequest()
      .setApplyId("APPLY_1")
      .setApprovalId("APV_1")
      .setApprovalStatus(WxCpAdvancedFeatureSetApprovalDetailRequest.APPROVAL_STATUS_APPROVING)
      .setApprovalUrl("https://example.com/apv/1")
      .setProcessList(new WxCpAdvancedFeatureSetApprovalDetailRequest.ProcessList()
        .setNodeList(Collections.singletonList(
          new WxCpAdvancedFeatureSetApprovalDetailRequest.ApprovalNode()
            .setCurrentApprovers(Arrays.asList("LEADER1", "LEADER2"))
            .setCompletedApprovers(Collections.singletonList("LEADER0"))
            .setNodeApvStatus(WxCpAdvancedFeatureSetApprovalDetailRequest.NODE_STATUS_APPROVING)
            .setNodeApvRel(WxCpAdvancedFeatureSetApprovalDetailRequest.NODE_REL_COUNTERSIGN)
            .setApvUpdateTime(1715741759L))));

    WxCpBaseResp resp = service.setApprovalDetail(request);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/advanced_feature/set_approval_detail"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("apply_id").getAsString(), "APPLY_1");
    assertEquals(sent.get("approval_id").getAsString(), "APV_1");
    assertEquals(sent.get("approval_url").getAsString(), "https://example.com/apv/1");
    assertEquals(sent.getAsJsonObject("process_list").getAsJsonArray("node_list").size(), 1);
    assertTrue(resp.success());
  }

  @Test
  public void shouldGetApplyIdListAndApprovalInfo() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/advanced_feature/get_apply_id_list"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"next_cursor\":\"CUR_2\","
        + "\"apply_id_list\":[\"APPLY_1\",\"APPLY_2\"],\"has_more\":true}");
    when(cp.post(eq("https://api.test/cgi-bin/advanced_feature/get_approval_info"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"approval_info\":{"
        + "\"applicant\":\"u1\",\"create_time\":1715681559,\"business_type\":3,"
        + "\"approval_id\":\"APV_1\",\"apply_id\":\"APPLY_1\",\"approval_url\":\"https://example.com/apv/1\","
        + "\"approval_status\":1,\"approval_type\":1,\"request_reason\":\"需要更多空间\"}}");

    WxCpAdvancedFeatureApplyIdListResult listResult = service.getApplyIdList(
      new WxCpAdvancedFeatureApplyIdListRequest()
        .setBusinessType(3)
        .setUserid("u1")
        .setLimit(10)
        .setCursor("CUR_1")
        .setReqType(1));
    assertTrue(listResult.success());
    assertTrue(listResult.getHasMore());
    assertEquals(listResult.getNextCursor(), "CUR_2");
    assertEquals(listResult.getApplyIdList(), Arrays.asList("APPLY_1", "APPLY_2"));

    WxCpAdvancedFeatureApprovalInfoResult infoResult = service.getApprovalInfo("APPLY_1");
    assertTrue(infoResult.success());
    assertEquals(infoResult.getApprovalInfo().getApplicant(), "u1");
    assertEquals(infoResult.getApprovalInfo().getBusinessType(), Integer.valueOf(3));
    assertEquals(infoResult.getApprovalInfo().getRequestReason(), "需要更多空间");
  }

  @Test
  public void shouldRejectInvalidParamsAndSanitizeError() throws Exception {
    try {
      service.setApprovalDetail(new WxCpAdvancedFeatureSetApprovalDetailRequest()
        .setApplyId("A1")
        .setApprovalId("P1")
        .setApprovalStatus(1)
        .setApprovalUrl("www.qq.com")
        .setProcessList(new WxCpAdvancedFeatureSetApprovalDetailRequest.ProcessList()
          .setNodeList(Collections.singletonList(
            new WxCpAdvancedFeatureSetApprovalDetailRequest.ApprovalNode()
              .setCurrentApprovers(Collections.singletonList("u1"))
              .setNodeApvStatus(1)
              .setNodeApvRel(1)))));
      fail("Expected invalid approval_url failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("http"));
    }

    try {
      service.getApplyIdList(new WxCpAdvancedFeatureApplyIdListRequest()
        .setBusinessType(1)
        .setUserid("u1")
        .setLimit(201));
      fail("Expected limit failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("200"));
    }

    when(cp.post(anyString(), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "error access_token=SECRET_ADV")));
    try {
      service.getApprovalInfo("APPLY_1");
      fail("Expected sanitized WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("SECRET_ADV"));
    }
  }
}
