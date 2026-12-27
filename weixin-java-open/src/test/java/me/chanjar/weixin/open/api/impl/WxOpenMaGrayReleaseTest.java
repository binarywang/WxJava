package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.bean.result.WxOpenMaGrayReleasePlanResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

public class WxOpenMaGrayReleaseTest {
  private static final String RELEASE = "https://api.weixin.qq.com/wxa/grayrelease";
  private static final String PLAN = "https://api.weixin.qq.com/wxa/getgrayreleaseplan";

  @Test
  public void preservesOriginalPercentageOnlyRequest() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0}").when(api).post(RELEASE, "{\"gray_percentage\":20}");
    assertTrue(api.grayRelease(20).isSuccess());
    assertTrue(WxOpenMaService.class.getMethod("grayRelease", Integer.class, Boolean.class, Boolean.class).isDefault());
  }

  @Test
  public void supportsMembersWithoutPercentageAndDistinguishesFalseFromMissing() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0}").when(api).post(RELEASE,
      "{\"gray_percentage\":0,\"support_debuger_first\":true}");
    doReturn("{\"errcode\":0}").when(api).post(RELEASE,
      "{\"gray_percentage\":1,\"support_debuger_first\":false,\"support_experiencer_first\":true}");
    assertTrue(api.grayRelease(0, true, null).isSuccess());
    assertTrue(api.grayRelease(1, false, true).isSuccess());
  }

  @Test
  public void readsMemberFlagsAndOlderResponses() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"gray_release_plan\":{\"status\":1,\"create_timestamp\":3000000000,"
      + "\"gray_percentage\":8,\"support_debuger_first\":true,\"support_experiencer_first\":false}}",
      "{\"errcode\":0,\"gray_release_plan\":{\"status\":0}}").when(api).get(PLAN, null);
    WxOpenMaGrayReleasePlanResult.GrayReleasePlanBean plan = api.getGrayReleasePlan().getGrayReleasePlan();
    assertTrue(plan.getSupportDebuggerFirst());
    assertFalse(plan.getSupportExperiencerFirst());
    assertEquals(plan.getGrayPercentage().intValue(), 8);
    assertEquals(plan.getCreateTimestamp().longValue(), 3000000000L);
    assertNull(api.getGrayReleasePlan().getGrayReleasePlan().getSupportDebuggerFirst());
  }

  @Test
  public void cancelsWithoutRequestParameters() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0}").when(api).get("https://api.weixin.qq.com/wxa/revertgrayrelease", null);
    assertTrue(api.revertGrayRelease().isSuccess());
  }
}
