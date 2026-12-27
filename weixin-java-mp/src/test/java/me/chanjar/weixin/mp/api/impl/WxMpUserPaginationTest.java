package me.chanjar.weixin.mp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.result.WxMpUserList;
import org.testng.annotations.Test;

import java.util.Arrays;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.User.USER_GET_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxMpUserPaginationTest {
  @Test
  public void testCursorCycleStopsBeforeDuplicateRequest() throws WxErrorException {
    WxMpService service = mock(WxMpService.class);
    when(service.get(USER_GET_URL, null)).thenReturn(page("a", "first"));
    when(service.get(USER_GET_URL, "next_openid=first")).thenReturn(page("b", "next"), page("d", ""));
    when(service.get(USER_GET_URL, "next_openid=next")).thenReturn(page("c", "first"));
    try {
      new WxMpUserServiceImpl(service).userList();
      fail("重复游标应中止全量请求");
    } catch (WxErrorException expected) {
      assertFalse(expected.getMessage().contains("first"));
    }
    verify(service).get(USER_GET_URL, "next_openid=first");
    verify(service).get(USER_GET_URL, "next_openid=next");
  }

  @Test
  public void testMergeInOrder() throws WxErrorException {
    WxMpService service = mock(WxMpService.class);
    when(service.get(USER_GET_URL, null)).thenReturn(page("a", "first"));
    when(service.get(USER_GET_URL, "next_openid=first")).thenReturn(page("b", "next"));
    when(service.get(USER_GET_URL, "next_openid=next")).thenReturn(page("c", ""));
    WxMpUserList users = new WxMpUserServiceImpl(service).userList();
    assertEquals(users.getCount(), 3);
    assertEquals(users.getTotal(), 3L);
    assertEquals(users.getOpenids(), Arrays.asList("a", "b", "c"));
  }

  private String page(String id, String next) {
    return "{\"total\":3,\"count\":1,\"data\":{\"openid\":[\"" + id + "\"]},\"next_openid\":\"" + next + "\"}";
  }
}
