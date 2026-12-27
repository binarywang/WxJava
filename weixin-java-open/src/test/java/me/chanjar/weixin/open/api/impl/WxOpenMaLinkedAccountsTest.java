package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.bean.result.*;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxOpenMaLinkedAccountsTest {
  @Test
  public void readsFalseWithoutConfusingItWithMissingField() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"same_entity\":false}")
      .when(api).get("https://api.weixin.qq.com/cgi-bin/open/sameentity", null);
    assertEquals(api.getBindOpenAccountEntity().getSameEntity(), Boolean.FALSE);
  }

  @Test
  public void getsFirstPageUsingQueryString() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"total_num\":21,\"biz_info_list\":[{\"appid\":\"app\","
      + "\"nickname\":\"公众号\",\"headimg\":\"https://example.org/avatar\"}]}")
      .when(api).get("https://api.weixin.qq.com/wxa/getwxamplinkforshow", "page=0&num=20");
    WxOpenMaMpLinkResult result = api.getMpLinksForShow(0, 20);
    assertEquals(result.getTotalNum(), Integer.valueOf(21));
    WxOpenMaMpLinkResult.Account account = result.getBizInfoList().get(0);
    assertEquals(account.getAppId(), "app");
    assertEquals(account.getNickname(), "公众号");
    assertEquals(account.getHeadImg(), "https://example.org/avatar");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void refusesOversizedPage() throws Exception {
    mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS).getMpLinksForShow(0, 21);
  }
}
