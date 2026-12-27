package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainGroupResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainListResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpChainDirectoryTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void readsVisibleChainsAndSanitizesWechatFailures() throws Exception {
    String url = "https://api.test/cgi-bin/corpgroup/corp/get_chain_list";
    when(cp.get(url, null)).thenReturn("{\"errcode\":0,\"chains\":[{\"chain_id\":\"chain\",\"chain_name\":\"供应商\"}]}")
      .thenReturn("{\"errcode\":48002,\"errmsg\":\"private-company\"}");
    WxCpCorpGroupServiceImpl service = new WxCpCorpGroupServiceImpl(cp);
    WxCpChainListResult.Chain item = service.getChainList().getChains().get(0);
    assertEquals(item.getChainId(), "chain");
    assertEquals(item.getChainName(), "供应商");
    try {
      service.getChainList();
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 48002);
      assertFalse(e.getMessage().contains("private-company"));
    }
  }

  @Test
  public void handlesOptionalGroupAndUnsignedOrder() throws Exception {
    String url = "https://api.test/cgi-bin/corpgroup/corp/get_chain_group";
    when(cp.post(url, "{\"chain_id\":\"one\"}")).thenReturn("{\"errcode\":0,\"groups\":[]}");
    when(cp.post(url, "{\"chain_id\":\"one\",\"groupid\":2}"))
      .thenReturn("{\"errcode\":0,\"groups\":[{\"groupid\":2,\"parentid\":1,\"order\":4294967295}]}");
    WxCpCorpGroupServiceImpl service = new WxCpCorpGroupServiceImpl(cp);
    assertTrue(service.getChainGroup("one", null).getGroups().isEmpty());
    WxCpChainGroupResult.Group group = service.getChainGroup("one", 2L).getGroups().get(0);
    assertEquals(group.getParentId().longValue(), 1L);
    assertEquals(group.getOrder().longValue(), 4294967295L);
  }
}
