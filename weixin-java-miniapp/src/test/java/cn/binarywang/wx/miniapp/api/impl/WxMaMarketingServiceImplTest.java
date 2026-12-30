package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.marketing.WxMaUserActionSet;
import java.util.List;
import org.testng.annotations.Test;

/** {@link WxMaMarketingServiceImpl} 单元测试. */
public class WxMaMarketingServiceImplTest {

  private static final String USER_ACTION_SETS_GET =
      "https://api.weixin.qq.com/marketing/user_action_sets/get";

  @Test
  public void testGetUserActionSets() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.get(USER_ACTION_SETS_GET, "version=v1.0&user_action_set_id=123456"))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"list\":[{"
                + "\"user_action_set_id\":123456,\"description\":\"miniapp actions\","
                + "\"activate_status\":true,\"created_time\":\"2026-01-01 00:00:00\"}]}}");
    when(service.get(USER_ACTION_SETS_GET, "version=v1.0"))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"list\":[]}}");

    WxMaMarketingServiceImpl marketingService = new WxMaMarketingServiceImpl(service);
    List<WxMaUserActionSet> sets = marketingService.getUserActionSets(123456L);
    assertEquals(sets.size(), 1);
    assertEquals(sets.get(0).getUserActionSetId(), Long.valueOf(123456L));
    assertEquals(sets.get(0).getDescription(), "miniapp actions");
    assertEquals(sets.get(0).getActivateStatus(), Boolean.TRUE);
    assertEquals(sets.get(0).getCreatedTime(), "2026-01-01 00:00:00");

    List<WxMaUserActionSet> emptySets = marketingService.getUserActionSets(null);
    assertTrue(emptySets.isEmpty());
    verify(service).get(USER_ACTION_SETS_GET, "version=v1.0&user_action_set_id=123456");
    verify(service).get(USER_ACTION_SETS_GET, "version=v1.0");
  }

  @Test
  public void testFromJsonWithNullDataOrNullList() {
    assertTrue(WxMaUserActionSet.fromJson("{\"errcode\":0,\"errmsg\":\"ok\",\"data\":null}").isEmpty());
    assertTrue(WxMaUserActionSet.fromJson("{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"list\":null}}").isEmpty());
  }
}
