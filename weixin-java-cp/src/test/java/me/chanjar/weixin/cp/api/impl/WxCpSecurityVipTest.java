package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityVipJob;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityVipJobResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityVipList;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpSecurityVipTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void followsAddJobAndSeparatesInvalidFromFailedMembers() throws Exception {
    String base = "https://api.test/cgi-bin/security/vip/";
    when(cp.post(base + "submit_batch_add_job", "{\"userid_list\":[\"a\",\"b\",\"c\"]}"))
      .thenReturn("{\"errcode\":0,\"jobid\":\"task\",\"invalid_userid_list\":[\"c\"]}");
    when(cp.post(base + "batch_add_job_result", "{\"jobid\":\"task\"}"))
      .thenReturn("{\"errcode\":0,\"job_result\":{\"succ_userid_list\":[\"a\"],\"fail_userid_list\":[\"b\"]}}");
    WxCpSecurityVipServiceImpl vip = new WxCpSecurityVipServiceImpl(cp);
    WxCpSecurityVipJob job = vip.submitBatchAddJob(Arrays.asList("a", "b", "c"));
    assertEquals(job.getInvalidUserIdList().get(0), "c");
    WxCpSecurityVipJobResult result = vip.getBatchAddJobResult(job.getJobId());
    assertEquals(result.getJobResult().getSuccessUserIdList().get(0), "a");
    assertEquals(result.getJobResult().getFailedUserIdList().get(0), "b");
  }

  @Test
  public void exposesServiceAndHidesPrivateErrors() throws Exception {
    assertTrue(new WxCpServiceImpl().getSecurityVipService() instanceof WxCpSecurityVipServiceImpl);
    when(cp.post(anyString(), anyString())).thenReturn("{\"errcode\":48002,\"errmsg\":\"private-user\"}");
    try {
      new WxCpSecurityVipServiceImpl(cp).getBatchAddJobResult("task");
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 48002);
      assertFalse(e.getMessage().contains("private-user"));
    }
  }

  @Test
  public void followsDeleteJobAndSeparatesInvalidFromFailedMembers() throws Exception {
    String base = "https://api.test/cgi-bin/security/vip/";
    when(cp.post(base + "submit_batch_del_job", "{\"userid_list\":[\"a\",\"b\",\"c\"]}"))
      .thenReturn("{\"errcode\":0,\"jobid\":\"task\",\"invalid_userid_list\":[\"c\"]}");
    when(cp.post(base + "batch_del_job_result", "{\"jobid\":\"task\"}"))
      .thenReturn("{\"errcode\":0,\"job_result\":{\"succ_userid_list\":[\"a\"],\"fail_userid_list\":[\"b\"]}}");
    WxCpSecurityVipServiceImpl vip = new WxCpSecurityVipServiceImpl(cp);
    WxCpSecurityVipJob job = vip.submitBatchDeleteJob(Arrays.asList("a", "b", "c"));
    assertEquals(job.getInvalidUserIdList().get(0), "c");
    WxCpSecurityVipJobResult result = vip.getBatchDeleteJobResult(job.getJobId());
    assertEquals(result.getJobResult().getSuccessUserIdList().get(0), "a");
    assertEquals(result.getJobResult().getFailedUserIdList().get(0), "b");
  }

  @Test
  public void followsHasMoreEvenWhenThePageIsShort() throws Exception {
    String url = "https://api.test/cgi-bin/security/vip/list";
    when(cp.post(url, "{}")).thenReturn("{\"errcode\":0,\"has_more\":true,\"next_cursor\":\"next\","
      + "\"userid_list\":[\"member\"]}");
    when(cp.post(url, "{\"cursor\":\"next\",\"limit\":200}"))
      .thenReturn("{\"errcode\":0,\"has_more\":false,\"userid_list\":[]}");
    WxCpSecurityVipServiceImpl vip = new WxCpSecurityVipServiceImpl(cp);
    WxCpSecurityVipList first = vip.listUsers(null, null);
    assertEquals(first.getUserIdList().get(0), "member");
    assertTrue(first.getHasMore());
    assertFalse(vip.listUsers(first.getNextCursor(), 200).getHasMore());
  }
}
