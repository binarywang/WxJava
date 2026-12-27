package me.chanjar.weixin.cp.api.impl;

import java.util.Collections;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.external.WxCpUserExternalTagGroupInfo;
import me.chanjar.weixin.cp.bean.external.WxCpUserExternalTagGroupList;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyTagAddRequest;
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

  @Test
  public void createsTagsAndReadsSingleGroup() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/add_strategy_tag";
    when(cp.post(url, "{\"strategy_id\":1,\"group_name\":\"area\",\"order\":4000000000,"
      + "\"tag\":[{\"name\":\"east\",\"order\":0}]}")).thenReturn("{\"errcode\":0,\"tag_group\":{"
      + "\"group_id\":\"g\",\"create_time\":123,\"tag\":[{\"id\":\"t\",\"name\":\"east\"}]}}");
    WxCpStrategyTagAddRequest request = new WxCpStrategyTagAddRequest()
      .setStrategyId(1L).setGroupName("area").setOrder(4000000000L)
      .setTag(Collections.singletonList(new WxCpStrategyTagAddRequest.Tag().setName("east").setOrder(0L)));
    WxCpUserExternalTagGroupInfo.TagGroup group = service.addStrategyTag(request).getTagGroup();
    assertEquals(group.getGroupId(), "g");
    assertEquals(group.getCreateTime().longValue(), 123L);
    assertEquals(group.getTag().get(0).getId(), "t");
  }

  @Test
  public void editsNameOrOrderIndependently() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/edit_strategy_tag";
    when(cp.post(url, "{\"id\":\"tag\",\"name\":\"south\"}")).thenReturn("{\"errcode\":0}");
    when(cp.post(url, "{\"id\":\"group\",\"order\":4294967295}")).thenReturn("{\"errcode\":0}");
    assertTrue(service.editStrategyTag("tag", "south", null).success());
    assertTrue(service.editStrategyTag("group", null, 4294967295L).success());
  }

  @Test
  public void deletesTagsAndGroupsTogether() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/del_strategy_tag";
    when(cp.post(url, "{\"tag_id\":[\"t\"],\"group_id\":[\"g\"]}")).thenReturn("{\"errcode\":0}");
    assertTrue(service.deleteStrategyTag(Collections.singletonList("t"), Collections.singletonList("g")).success());
  }

  @Test
  public void rejectsEmptyDeletionLocally() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/del_strategy_tag";
    try {
      service.deleteStrategyTag(null, Collections.emptyList());
      fail("Expected empty deletion to fail");
    } catch (IllegalArgumentException e) {
      verify(cp, never()).post(eq(url), anyString());
    }
  }
}
