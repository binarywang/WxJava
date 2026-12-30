package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainTaskResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpCorpGroupSessionResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpCorpGroupTokenResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxCpCorpGroupSupplementTest {
  private WxCpService cp;
  private WxCpCorpGroupServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpCorpGroupServiceImpl(cp);
  }

  @Test
  public void shouldGetCorpTokenAndHideTokenInToString() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/corpgroup/corp/gettoken"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"access_token\":\"SECRET_TOKEN_123\",\"expires_in\":7200}");

    WxCpCorpGroupTokenResult result = service.getCorpToken("wwabc", 1111L, 1);
    assertTrue(result.success());
    assertEquals(result.getAccessToken(), "SECRET_TOKEN_123");
    assertEquals(result.getExpiresIn(), Integer.valueOf(7200));
    assertFalse(result.toString().contains("SECRET_TOKEN_123"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/corpgroup/corp/gettoken"), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("corpid").getAsString(), "wwabc");
    assertEquals(sent.get("agentid").getAsLong(), 1111L);
    assertEquals(sent.get("business_type").getAsInt(), 1);
  }

  @Test
  public void shouldTransferMiniProgramSessionAndHideSessionKeyInToString() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/miniprogram/transfer_session"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"userid\":\"abcdef\",\"session_key\":\"SECRET_SK_999\"}");

    WxCpCorpGroupSessionResult result = service.transferMiniProgramSession("wmAoNVCwAA", "UPPER_SK_123");
    assertTrue(result.success());
    assertEquals(result.getUserId(), "abcdef");
    assertEquals(result.getSessionKey(), "SECRET_SK_999");
    assertFalse(result.toString().contains("SECRET_SK_999"));
  }

  @Test
  public void shouldGetChainTaskResultAndHideMobileInToString() throws Exception {
    when(cp.get(eq("https://api.test/cgi-bin/corpgroup/getresult?jobid=JOB_1"), isNull()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"status\":3,\"result\":{"
        + "\"chain_id\":\"CHAIN_1\",\"import_status\":2,\"fail_list\":[{"
        + "\"corp_name\":\"合作企业\",\"custom_id\":\"C_1\",\"errcode\":670016,\"errmsg\":\"invalid\","
        + "\"contact_info_list\":[{\"mobile\":\"13800000001\",\"errcode\":670016,\"errmsg\":\"invalid\"}]}]}}");

    WxCpChainTaskResult result = service.getChainTaskResult("JOB_1");
    assertTrue(result.success());
    assertEquals(result.getStatus(), Integer.valueOf(3));
    assertEquals(result.getResult().getChainId(), "CHAIN_1");
    assertEquals(result.getResult().getImportStatus(), Integer.valueOf(2));
    assertEquals(result.getResult().getFailList().get(0).getContactInfoList().get(0).getMobile(), "13800000001");
    assertFalse(result.toString().contains("13800000001"));
    assertFalse(result.getResult().getFailList().get(0).getContactInfoList().get(0).toString().contains("13800000001"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectInvalidBusinessType() throws Exception {
    service.getCorpToken("wwabc", 1L, 2);
  }

  @Test
  public void shouldSanitizeErrorWhenChainTaskFails() throws Exception {
    when(cp.get(eq("https://api.test/cgi-bin/corpgroup/getresult?jobid=JOB_ERR"), isNull()))
      .thenReturn("{\"errcode\":40058,\"errmsg\":\"secret-job-error\"}");
    try {
      service.getChainTaskResult("JOB_ERR");
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40058);
      assertFalse(e.getMessage().contains("secret-job-error"));
    }
  }
}
