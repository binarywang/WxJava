package me.chanjar.weixin.cp.api.impl;

import java.util.Collections;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.external.WxCpUserExternalTagGroupList;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpTagStrategyTest {
  private WxCpService cp;
  private WxCpExternalContactStrategyServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    service = new WxCpExternalContactStrategyServiceImpl(cp);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void filtersByGroupBeforeTagAndKeepsUnsignedOrder() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/get_strategy_tag_list";
    when(cp.post(url, "{\"group_id\":[\"group\"],\"strategy_id\":6}")).thenReturn("{\"errcode\":0,\"tag_group\":["
      + "{\"strategy_id\":6,\"group_id\":\"group\",\"group_name\":\"regions\",\"order\":4294967295,"
      + "\"tag\":[{\"id\":\"t\",\"name\":\"north\",\"order\":4000000000}]}]}");
    WxCpUserExternalTagGroupList result = service.getStrategyTagList(6L, Collections.singletonList("ignored"),
      Collections.singletonList("group"));
    WxCpUserExternalTagGroupList.TagGroup group = result.getTagGroupList().get(0);
    assertEquals(group.getStrategyId().longValue(), 6L);
    assertEquals(group.getOrder().longValue(), 4294967295L);
    assertEquals(group.getTag().get(0).getOrder().longValue(), 4000000000L);
    assertEquals(group.getTag().get(0).getId(), "t");
  }

  @Test
  public void acceptsEmptyOrTagOnlyFilters() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/get_strategy_tag_list";
    when(cp.post(url, "{}")).thenReturn("{\"errcode\":0,\"tag_group\":[]}");
    when(cp.post(url, "{\"tag_id\":[\"t\"]}")).thenReturn("{\"errcode\":0,\"tag_group\":[{\"group_id\":\"g\"}]}");
    assertTrue(service.getStrategyTagList(null, null, Collections.emptyList()).getTagGroupList().isEmpty());
    WxCpUserExternalTagGroupList result = service.getStrategyTagList(null, Collections.singletonList("t"), null);
    assertEquals(result.getTagGroupList().get(0).getGroupId(), "g");
    assertNull(result.getTagGroupList().get(0).getStrategyId());
  }
}
