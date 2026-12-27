package me.chanjar.weixin.cp.message;

import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import org.testng.annotations.Test;

import java.util.regex.PatternSyntaxException;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class WxCpMessageRouterRuleRegexTest {
  @Test
  public void testRuleChanges() {
    WxCpMessageRouterRule rule = new WxCpMessageRouterRule(null);
    WxCpXmlMessage message = new WxCpXmlMessage();
    rule.setRContent("^$");
    assertTrue(rule.test(message));
    message.setContent(" abc ");
    assertFalse(rule.test(message));
    rule.setRContent("ab");
    assertFalse(rule.test(message));
    rule.setRContent("ab.");
    assertTrue(rule.test(message));
    assertTrue(rule.test(message));
    rule.setRContent(null);
    rule.setEventKeyRegex("key.*");
    assertFalse(rule.test(message));
    message.setEventKey(" key1 ");
    assertTrue(rule.test(message));
    assertTrue(rule.test(message));
  }

  @Test(expectedExceptions = PatternSyntaxException.class)
  public void testInvalidPatternOnMatch() {
    WxCpMessageRouterRule rule = new WxCpMessageRouterRule(null);
    rule.setRContent("[");
    rule.test(new WxCpXmlMessage());
  }
}
