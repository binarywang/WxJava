package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import me.chanjar.weixin.cp.api.WxCpService;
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
}
