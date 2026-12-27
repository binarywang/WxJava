package me.chanjar.weixin.common.util;

import org.testng.annotations.Test;

import java.lang.reflect.Field;

import static org.testng.Assert.*;

public class RulePatternTest {
  private final RulePattern shared = new RulePattern();

  @Test
  public void testReuse() throws ReflectiveOperationException {
    RulePattern pattern = new RulePattern();
    Field field = RulePattern.class.getDeclaredField("lastPattern");
    field.setAccessible(true);
    assertTrue(pattern.matches("a+", "a"));
    Object compiled = field.get(pattern);
    assertFalse(pattern.matches(new String("a+"), "ab"));
    assertSame(field.get(pattern), compiled);
    assertTrue(pattern.matches("b+", "bb"));
    assertNotSame(field.get(pattern), compiled);
  }

  @Test(invocationCount = 4, threadPoolSize = 4)
  public void testConcurrentMatches() {
    for (int i = 0; i < 500; i++) {
      assertTrue(shared.matches("a+", "aa"));
      assertFalse(shared.matches("b+", "aa"));
    }
  }
}
