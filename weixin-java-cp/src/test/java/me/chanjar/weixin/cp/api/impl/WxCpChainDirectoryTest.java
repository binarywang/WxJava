package me.chanjar.weixin.cp.api.impl;

import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainContact;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainCorpInfoResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainCorpListResult;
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

  @Test
  public void keepsPendingAndJoinedCompaniesAndPaginates() throws Exception {
    String url = "https://api.test/cgi-bin/corpgroup/corp/get_chain_corpinfo_list";
    when(cp.post(url, "{\"chain_id\":\"one\",\"groupid\":2,\"need_pending\":true,\"limit\":10}"))
      .thenReturn("{\"errcode\":0,\"has_more\":true,\"next_cursor\":\"next\",\"group_corps\":["
        + "{\"corpid\":\"corp\",\"is_joined\":1,\"invite_userid\":\"member\"},"
        + "{\"pending_corpid\":\"pending\",\"is_joined\":false}]}");
    when(cp.post(url, "{\"chain_id\":\"one\",\"groupid\":2,\"need_pending\":true,\"cursor\":\"next\",\"limit\":10}"))
      .thenReturn("{\"errcode\":0,\"has_more\":false,\"group_corps\":[]}");
    WxCpCorpGroupServiceImpl service = new WxCpCorpGroupServiceImpl(cp);
    WxCpChainCorpListResult result = service.getChainCorpInfoList("one", 2L, true, null, 10);
    assertTrue(result.getHasMore());
    assertTrue(result.getGroupCorps().get(0).getJoined());
    assertEquals(result.getGroupCorps().get(0).getInviteUserId(), "member");
    assertFalse(result.getGroupCorps().get(1).getJoined());
    assertEquals(result.getGroupCorps().get(1).getPendingCorpId(), "pending");
    assertFalse(service.getChainCorpInfoList("one", 2L, true, result.getNextCursor(), 10).getHasMore());
  }

  @Test
  public void readsDetailsForBothCompanyIdentifiers() throws Exception {
    String url = "https://api.test/cgi-bin/corpgroup/corp/get_chain_corpinfo";
    when(cp.post(url, "{\"chain_id\":\"one\",\"corpid\":\"corp\"}"))
      .thenReturn("{\"errcode\":0,\"qualification_status\":3,\"is_joined\":true}");
    when(cp.post(url, "{\"chain_id\":\"one\",\"pending_corpid\":\"pending\"}"))
      .thenReturn("{\"errcode\":0,\"groupid\":2,\"custom_id\":\"custom\",\"is_joined\":false}");
    WxCpCorpGroupServiceImpl service = new WxCpCorpGroupServiceImpl(cp);
    assertTrue(service.getChainCorpInfo("one", "corp", null).getJoined());
    WxCpChainCorpInfoResult pending = service.getChainCorpInfo("one", null, "pending");
    assertNull(pending.getQualificationStatus());
    assertEquals(pending.getCustomId(), "custom");
    assertFalse(pending.getJoined());
  }

  @Test
  public void preservesUnsignedUserIdentifierAsText() throws Exception {
    when(cp.post("https://api.test/cgi-bin/corpgroup/corp/get_chain_user_custom_id",
      "{\"chain_id\":\"one\",\"corpid\":\"corp\",\"userid\":\"member\"}"))
      .thenReturn("{\"errcode\":0,\"user_custom_id\":\"18446744073709551614\"}");
    assertEquals(new WxCpCorpGroupServiceImpl(cp).getChainUserCustomId("one", "corp", "member").getUserCustomId(),
      "18446744073709551614");
  }

  @Test
  public void sharedChainsUsePostEvenWhenCompanyIdIsOmitted() throws Exception {
    String url = "https://api.test/cgi-bin/corpgroup/get_corp_shared_chain_list";
    when(cp.post(url, "{}")).thenReturn("{\"errcode\":0,\"chains\":[]}");
    when(cp.post(url, "{\"corpid\":\"corp\"}")).thenReturn("{\"errcode\":0,\"chains\":[{\"chain_id\":\"shared\"}]}");
    WxCpCorpGroupServiceImpl service = new WxCpCorpGroupServiceImpl(cp);
    assertTrue(service.getCorpSharedChainList(null).getChains().isEmpty());
    assertEquals(service.getCorpSharedChainList("corp").getChains().get(0).getChainId(), "shared");
  }

  @Test
  public void removesOnlyTheSpecifiedCompany() throws Exception {
    String url = "https://api.test/cgi-bin/corpgroup/corp/remove_corp";
    when(cp.post(url, "{\"chain_id\":\"one\",\"pending_corpid\":\"pending\"}")).thenReturn("{\"errcode\":0}");
    when(cp.post(url, "{\"chain_id\":\"one\",\"corpid\":\"corp\"}")).thenReturn("{\"errcode\":0}");
    WxCpCorpGroupServiceImpl service = new WxCpCorpGroupServiceImpl(cp);
    assertTrue(service.removeChainCorp("one", null, "pending").success());
    assertTrue(service.removeChainCorp("one", "corp", null).success());
  }

  @Test
  public void importSubmitsNestedContactsAndReturnsAnAsyncJobId() throws Exception {
    WxCpChainContact.Contact person = new WxCpChainContact.Contact().setName("测试成员")
      .setIdentityType(2).setMobile("+000000000").setUserCustomId("18446744073709551614");
    WxCpChainContact company = new WxCpChainContact().setCorpName("测试企业").setGroupPath("一级/二级")
      .setCustomId("custom").setContactInfoList(Collections.singletonList(person));
    when(cp.post("https://api.test/cgi-bin/corpgroup/import_chain_contact",
      "{\"chain_id\":\"one\",\"contact_list\":[{\"corp_name\":\"测试企业\",\"group_path\":\"一级/二级\","
        + "\"custom_id\":\"custom\",\"contact_info_list\":[{\"name\":\"测试成员\",\"identity_type\":2,"
        + "\"mobile\":\"+000000000\",\"user_custom_id\":\"18446744073709551614\"}]}]}"))
      .thenReturn("{\"errcode\":0,\"jobid\":\"job\"}");
    String jobId = new WxCpCorpGroupServiceImpl(cp).importChainContact("one", Collections.singletonList(company))
      .getJobId();
    assertEquals(jobId, "job");
  }
}
