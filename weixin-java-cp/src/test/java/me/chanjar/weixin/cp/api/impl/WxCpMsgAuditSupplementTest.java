package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.msgaudit.WxCpMsgAuditRobotInfoResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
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

public class WxCpMsgAuditSupplementTest {
  private WxCpService cp;
  private WxCpMsgAuditServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpMsgAuditServiceImpl(cp);
  }

  @Test
  public void shouldGetRobotInfoUsingMsgAuditToken() throws Exception {
    when(cp.getForMsgAudit("https://api.test/cgi-bin/msgaudit/get_robot_info", "robot_id=wb_123"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{"
        + "\"robot_id\":\"wb_123\",\"name\":\"机器人A\",\"creator_userid\":\"zhangsan\"}}");

    WxCpMsgAuditRobotInfoResult result = service.getRobotInfo("wb_123");
    assertTrue(result.success());
    assertEquals(result.getData().getRobotId(), "wb_123");
    assertEquals(result.getData().getName(), "机器人A");
    assertEquals(result.getData().getCreatorUserId(), "zhangsan");
    verify(cp).getForMsgAudit("https://api.test/cgi-bin/msgaudit/get_robot_info", "robot_id=wb_123");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankRobotId() throws Exception {
    service.getRobotInfo(" ");
  }

  @Test
  public void shouldSanitizeMsgAuditRobotException() throws Exception {
    when(cp.getForMsgAudit(eq("https://api.test/cgi-bin/msgaudit/get_robot_info"), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40058).errorMsg("secret-robot-err").build()));
    try {
      service.getRobotInfo("wb_123");
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40058);
      assertFalse(e.getMessage().contains("secret-robot-err"));
    }
  }
}
