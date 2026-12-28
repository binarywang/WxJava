package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpWeDriveVipResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpWeDriveVipTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void exposesDriveService() {
    assertNotNull(new WxCpServiceImpl().getOaWeDriveService());
  }

  @Test
  public void batchAddVipUsersReadsPartialSuccess() throws Exception {
    when(cp.post("https://api.test/cgi-bin/wedrive/vip/batch_add", "{\"userid_list\":[\"one\",\"two\"]}"))
      .thenReturn("{\"errcode\":0,\"succ_userid_list\":[\"one\"],\"fail_userid_list\":[\"two\"]}");
    WxCpWeDriveVipResult result = new WxCpOaWeDriveServiceImpl(cp).batchAddVipUsers(Arrays.asList("one", "two"));
    assertTrue(result.success());
    assertEquals(result.getSuccessUserIdList(), Collections.singletonList("one"));
    assertEquals(result.getFailedUserIdList(), Collections.singletonList("two"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void batchAddVipUsersChecksMemberCount() throws Exception {
    new WxCpOaWeDriveServiceImpl(cp).batchAddVipUsers(Collections.nCopies(101, "u"));
  }

  @Test
  public void batchDeleteVipUsersReadsPartialSuccess() throws Exception {
    when(cp.post("https://api.test/cgi-bin/wedrive/vip/batch_del", "{\"userid_list\":[\"one\",\"two\"]}"))
      .thenReturn("{\"errcode\":0,\"succ_userid_list\":[\"one\"],\"fail_userid_list\":[\"two\"]}");
    WxCpWeDriveVipResult result = new WxCpOaWeDriveServiceImpl(cp).batchDeleteVipUsers(Arrays.asList("one", "two"));
    assertTrue(result.success());
    assertEquals(result.getSuccessUserIdList(), Collections.singletonList("one"));
    assertEquals(result.getFailedUserIdList(), Collections.singletonList("two"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void batchDeleteVipUsersChecksMemberCount() throws Exception {
    new WxCpOaWeDriveServiceImpl(cp).batchDeleteVipUsers(Collections.nCopies(101, "u"));
  }
}
