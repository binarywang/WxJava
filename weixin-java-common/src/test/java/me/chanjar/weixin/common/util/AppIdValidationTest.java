package me.chanjar.weixin.common.util;

import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.function.Function;

import static org.testng.Assert.*;

public class AppIdValidationTest {
  @Test
  public void testDuplicateAppIds() {
    assertFalse(DataUtils.hasDuplicateAppId(Collections.singletonList("a"), Function.identity()));
    assertFalse(DataUtils.hasDuplicateAppId(Arrays.asList(null, "0", "__NULL_APP_ID__"), Function.identity()));
    assertTrue(DataUtils.hasDuplicateAppId(Arrays.asList(null, "a", null), Function.identity()));
    assertTrue(DataUtils.hasDuplicateAppId(Arrays.asList("a", "a", null), String::trim));
  }
}
