package me.chanjar.weixin.cp.api.impl;

import java.util.Collections;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainRule;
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

  @Test
  public void readsBothSidesOfTheRule() throws Exception {
    when(cp.post("https://api.test/cgi-bin/corpgroup/rule/get_rule_info", "{\"chain_id\":\"one\",\"rule_id\":1}"))
      .thenReturn("{\"errcode\":0,\"rule_info\":{\"owner_corp_range\":{\"departmentids\":[\"02\"],"
        + "\"userids\":[\"user\"]},\"member_corp_range\":{\"groupids\":[\"03\"],\"corpids\":[\"corp\"]}}}");
    WxCpChainRule rule = new WxCpCorpGroupServiceImpl(cp).getChainRuleInfo("one", 1L).getRuleInfo();
    assertEquals(rule.getOwnerCorpRange().getDepartmentIds().get(0), "02");
    assertEquals(rule.getOwnerCorpRange().getUserIds().get(0), "user");
    assertEquals(rule.getMemberCorpRange().getGroupIds().get(0), "03");
    assertEquals(rule.getMemberCorpRange().getCorpIds().get(0), "corp");
  }

  @Test
  public void createsRuleWithOnlySpecifiedRanges() throws Exception {
    when(cp.post("https://api.test/cgi-bin/corpgroup/rule/add_rule", "{\"chain_id\":\"one\","
      + "\"rule_info\":{\"owner_corp_range\":{\"userids\":[\"user\"]},\"member_corp_range\":{\"corpids\":[\"corp\"]}}}"))
      .thenReturn("{\"errcode\":0,\"rule_id\":10}");
    WxCpChainRule rule = new WxCpChainRule()
      .setOwnerCorpRange(new WxCpChainRule.OwnerRange().setUserIds(Collections.singletonList("user")))
      .setMemberCorpRange(new WxCpChainRule.MemberRange().setCorpIds(Collections.singletonList("corp")));
    assertEquals(new WxCpCorpGroupServiceImpl(cp).addChainRule("one", rule).getRuleId().longValue(), 10L);
  }

  @Test
  public void updatesRuleWithDepartmentAndGroupRanges() throws Exception {
    when(cp.post("https://api.test/cgi-bin/corpgroup/rule/modify_rule", "{\"chain_id\":\"one\",\"rule_id\":10,"
      + "\"rule_info\":{\"owner_corp_range\":{\"departmentids\":[\"01\"]},\"member_corp_range\":{\"groupids\":[\"02\"]}}}"))
      .thenReturn("{\"errcode\":0}");
    WxCpChainRule rule = new WxCpChainRule()
      .setOwnerCorpRange(new WxCpChainRule.OwnerRange().setDepartmentIds(Collections.singletonList("01")))
      .setMemberCorpRange(new WxCpChainRule.MemberRange().setGroupIds(Collections.singletonList("02")));
    assertTrue(new WxCpCorpGroupServiceImpl(cp).modifyChainRule("one", 10L, rule).success());
  }

  @Test
  public void deletesOnlyTheSelectedRule() throws Exception {
    when(cp.post("https://api.test/cgi-bin/corpgroup/rule/delete_rule", "{\"chain_id\":\"one\",\"rule_id\":10}"))
      .thenReturn("{\"errcode\":0}");
    assertTrue(new WxCpCorpGroupServiceImpl(cp).deleteChainRule("one", 10L).success());
  }
}
