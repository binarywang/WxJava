package cn.binarywang.wx.miniapp.message;

import cn.binarywang.wx.miniapp.bean.WxMaMessage;
import org.testng.annotations.Test;

import java.util.regex.PatternSyntaxException;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class WxMaMessageRouterRuleRegexTest {
  @Test
  public void testRuleChanges() {
    WxMaMessageRouterRule rule = new WxMaMessageRouterRule(null);
    WxMaMessage message = new WxMaMessage();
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
    assertTrue(rule.test(message));
  }

  @Test(expectedExceptions = PatternSyntaxException.class)
  public void testInvalidPatternOnMatch() {
    WxMaMessageRouterRule rule = new WxMaMessageRouterRule(null);
    rule.setrContent("[");
    rule.test(new WxMaMessage());
  }
}
