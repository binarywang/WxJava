package me.chanjar.weixin.mp.api;

import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import org.testng.annotations.Test;

import java.util.regex.PatternSyntaxException;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class WxMpMessageRouterRuleRegexTest {
  @Test
  public void testRuleChanges() {
    WxMpMessageRouterRule rule = new WxMpMessageRouterRule(null);
    WxMpXmlMessage message = new WxMpXmlMessage();
    rule.setrContent("^$");
    assertTrue(rule.test(message));
    message.setContent(" abc ");
    assertFalse(rule.test(message));
    rule.setrContent("ab");
    assertFalse(rule.test(message));
    rule.setrContent("ab.");
    assertTrue(rule.test(message));
    assertTrue(rule.test(message));
    rule.setrContent(null);
    rule.eventKeyRegex("key.*");
    assertFalse(rule.test(message));
    message.setEventKey(" key1 ");
    assertTrue(rule.test(message));
    rule.eventRegex("click");
    assertFalse(rule.test(message));
    message.setEvent(" click ");
    assertTrue(rule.test(message));
    assertTrue(rule.test(message));
  }

  @Test(expectedExceptions = PatternSyntaxException.class)
  public void testInvalidPatternOnMatch() {
    WxMpMessageRouterRule rule = new WxMpMessageRouterRule(null);
    rule.setrContent("[");
    rule.test(new WxMpXmlMessage());
  }
}
