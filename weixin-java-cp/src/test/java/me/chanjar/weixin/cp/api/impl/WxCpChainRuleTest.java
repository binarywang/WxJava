package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpChainRuleTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void listsRuleIdsWithoutTruncatingNumbers() throws Exception {
    when(cp.post("https://api.test/cgi-bin/corpgroup/rule/list_ids", "{\"chain_id\":\"one\"}"))
      .thenReturn("{\"errcode\":0,\"rule_ids\":[1,3000000000]}");
    assertEquals(new WxCpCorpGroupServiceImpl(cp).listChainRuleIds("one").getRuleIds().get(1).longValue(), 3000000000L);
  }
}
