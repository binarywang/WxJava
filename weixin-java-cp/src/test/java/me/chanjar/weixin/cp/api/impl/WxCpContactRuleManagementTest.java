package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.WxCpUserService;
import me.chanjar.weixin.cp.bean.user.WxCpContactRule;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpContactRuleManagementTest {
  private static final String BASE = "https://api.test/cgi-bin/contactrule/";
  private WxCpService cp;
  private WxCpUserService users;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    users = new WxCpUserServiceImpl(cp);
  }

  @Test
  public void createRetainsOrderAndOmitsOldId() throws Exception {
    WxCpContactRule first = new WxCpContactRule().setRuleId(1L).setRuleType(1)
      .setRange(new WxCpContactRule.Scope().setUserIds(Arrays.asList("a", "b")).setPartyIds(Arrays.asList(2L, 3L)))
      .setWhitelist(new WxCpContactRule.Scope().setTagIds(Collections.singletonList(4L)));
    WxCpContactRule second = new WxCpContactRule().setRuleType(3)
      .setRange(new WxCpContactRule.Scope().setTagIds(Collections.singletonList(5L)))
      .setExclude(new WxCpContactRule.Scope().setUserIds(Collections.singletonList("x")))
      .setIsAllowedSearch(false).setIsAllowedConversation(true);
    when(cp.post(eq(BASE + "create"), anyString())).thenAnswer(call -> {
      assertEquals(GsonParser.parse(call.<String>getArgument(1)), GsonParser.parse(
        "{\"rules\":[{\"rule_type\":1,\"range\":{\"userid\":[\"a\",\"b\"],\"partyid\":[2,3]},"
          + "\"whitelist\":{\"tagid\":[4]}},{\"rule_type\":3,\"range\":{\"tagid\":[5]},"
          + "\"exclude\":{\"userid\":[\"x\"]},\"is_allowed_search\":false,\"is_allowed_conversation\":true}]}"));
      return "{\"errcode\":0,\"rule_ids\":[5000000000,2]}";
    });
    assertEquals(users.createContactRules(Arrays.asList(first, second)), Arrays.asList(5000000000L, 2L));
    assertEquals(first.getRuleId(), Long.valueOf(1L));
  }

  @Test
  public void listAndUpdatePreserveRuleTypeAndScope() throws Exception {
    String response = "{\"rules\":[{\"rule_id\":5000000000,\"rule_type\":2,"
      + "\"range\":{\"partyid\":[9]},\"is_allowed_search\":true}]}";
    when(cp.post(BASE + "list", "{}")).thenReturn(response);
    List<WxCpContactRule> rules = users.listContactRules();
    assertEquals(rules.get(0).getRange().getPartyIds(), Collections.singletonList(9L));
    rules.get(0).setIsAllowedSearch(false);
    when(cp.post(eq(BASE + "update"), anyString())).thenAnswer(call -> {
      assertEquals(GsonParser.parse(call.<String>getArgument(1)), GsonParser.parse(response.replace("true", "false")));
      return response.replace("true", "false");
    }).thenReturn("{\"errcode\":0}");
    assertEquals(users.updateContactRules(rules).get(0).getIsAllowedSearch(), Boolean.FALSE);
    assertTrue(users.updateContactRules(rules).isEmpty());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void updateRequiresId() throws Exception {
    users.updateContactRules(Collections.singletonList(new WxCpContactRule().setRuleType(1)
      .setRange(new WxCpContactRule.Scope())));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void createRejectsOversizeBatch() throws Exception {
    users.createContactRules(Collections.nCopies(101, new WxCpContactRule()));
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void accessErrorsPropagate() throws Exception {
    when(cp.post(BASE + "list", "{}")).thenThrow(new WxErrorException("forbidden"));
    users.listContactRules();
  }
}
