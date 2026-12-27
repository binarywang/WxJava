package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.result.*;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxOpenMaBetaUpgradeTest {
  private static final String URL = "https://api.weixin.qq.com/wxa/component/fastnormalizebetaweapp?action=";

  @Test
  public void createsWithPhoneThenQueriesWithReturnedId() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"status\":0,\"taskid\":\"0001\",\"authorize_url\":\"https://example.org/private\"}")
      .when(api).post(URL + "createtask", "{\"component_phone\":\"test-phone\",\"new_version\":true}");
    doReturn("{\"errcode\":0,\"taskid\":\"0001\",\"status\":12}")
      .when(api).post(URL + "query", "{\"taskid\":\"0001\",\"new_version\":true}");
    WxOpenMaBetaUpgradeResult task = api.createBetaUpgradeTask("test-phone");
    assertEquals(task.getTaskId(), "0001");
    assertEquals(task.getStatus(), Integer.valueOf(0));
    assertEquals(task.getAuthorizeUrl(), "https://example.org/private");
    assertFalse(task.toString().contains("private"));
    assertTrue(api.isSensitiveRequest(URL + "createtask"));
    assertTrue(api.isSensitiveRequest(URL + "query"));
    WxOpenMaBetaUpgradeResult result = api.queryBetaUpgradeTask(task.getTaskId());
    assertTrue(result.isSuccess());
    assertEquals(result.getStatus(), Integer.valueOf(12));
  }

  @Test
  public void redactsPhoneFromErrorDetails() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doThrow(new WxErrorException(new WxError(1001, "test-phone"))).when(api)
      .post(eq(URL + "createtask"), anyString());
    try {
      api.createBetaUpgradeTask("test-phone");
      fail("Expected rejection");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 1001);
      assertFalse(e.getMessage().contains("test-phone"));
    }
  }
}
