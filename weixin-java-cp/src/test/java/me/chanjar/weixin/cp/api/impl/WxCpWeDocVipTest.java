package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpWeDocVipPage;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpWeDocVipResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpWeDocVipTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void readsImmediatePerMemberResults() throws Exception {
    when(cp.post("https://api.test/cgi-bin/wedoc/vip/batch_add", "{\"userid_list\":[\"one\",\"two\"]}"))
      .thenReturn("{\"errcode\":0,\"succ_userid_list\":[\"one\"],\"fail_userid_list\":[\"two\"]}");
    WxCpWeDocVipResult result = new WxCpOaWeDocServiceImpl(cp).batchAddVipUsers(Arrays.asList("one", "two"));
    assertEquals(result.getSuccessUserIdList().get(0), "one");
    assertEquals(result.getFailedUserIdList().get(0), "two");
  }

  @Test
  public void batchDeleteVipUsersReadsPartialSuccess() throws Exception {
    when(cp.post("https://api.test/cgi-bin/wedoc/vip/batch_del", "{\"userid_list\":[\"one\",\"two\"]}"))
      .thenReturn("{\"errcode\":0,\"succ_userid_list\":[\"one\"],\"fail_userid_list\":[\"two\"]}");
    WxCpWeDocVipResult result = new WxCpOaWeDocServiceImpl(cp).batchDeleteVipUsers(Arrays.asList("one", "two"));
    assertTrue(result.success());
    assertEquals(result.getSuccessUserIdList(), Collections.singletonList("one"));
    assertEquals(result.getFailedUserIdList(), Collections.singletonList("two"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void batchDeleteVipUsersChecksMemberCount() throws Exception {
    new WxCpOaWeDocServiceImpl(cp).batchDeleteVipUsers(Collections.nCopies(101, "u"));
  }

  @Test
  public void pagesVipUsersEvenIfFirstPageIsShort() throws Exception {
    when(cp.post("https://api.test/cgi-bin/wedoc/vip/list", "{}")).thenReturn(
      "{\"errcode\":0,\"has_more\":true,\"next_cursor\":\"page2\",\"userid_list\":[\"one\"]}");
    when(cp.post("https://api.test/cgi-bin/wedoc/vip/list", "{\"cursor\":\"page2\",\"limit\":200}"))
      .thenReturn("{\"errcode\":0,\"has_more\":false,\"userid_list\":[]}");
    WxCpOaWeDocServiceImpl service = new WxCpOaWeDocServiceImpl(cp);
    WxCpWeDocVipPage first = service.listVipUsers(null, null);
    assertTrue(first.getHasMore());
    assertEquals(first.getUserIdList(), Collections.singletonList("one"));
    WxCpWeDocVipPage last = service.listVipUsers(first.getNextCursor(), 200);
    assertFalse(last.getHasMore());
    assertTrue(last.getUserIdList().isEmpty());
    assertNull(last.getNextCursor());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsOversizedVipPage() throws Exception {
    new WxCpOaWeDocServiceImpl(cp).listVipUsers(null, 201);
  }
}
