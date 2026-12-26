package me.chanjar.weixin.cp.tp.message;

import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import org.testng.annotations.Test;

import java.util.regex.PatternSyntaxException;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class WxCpTpMessageRouterRuleRegexTest {
  @Test
  public void testRuleChanges() {
    WxCpTpMessageRouterRule rule = new WxCpTpMessageRouterRule(null);
    WxCpTpXmlMessage message = new WxCpTpXmlMessage();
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
    WxCpTpMessageRouterRule rule = new WxCpTpMessageRouterRule(null);
    rule.setRContent("[");
    rule.test(new WxCpTpXmlMessage());
  }
}
