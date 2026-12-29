package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.result.WxOpenAmsResult;
import me.chanjar.weixin.open.bean.result.WxOpenAmsShareRatioResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

/**
 * 开放平台广告变现默认分账比例设置与查询单元测试.
 */
public class WxOpenAmsShareRatioTest {
  private static final String SET_URL =
    "https://api.weixin.qq.com/wxa/setdefaultamsinfo?action=set_share_ratio&access_token=component-token";
  private static final String GET_URL =
    "https://api.weixin.qq.com/wxa/getdefaultamsinfo?action=get_share_ratio&access_token=component-token";

  private WxOpenComponentServiceImpl createService(WxOpenService openService) {
    WxOpenInMemoryConfigStorage storage = new WxOpenInMemoryConfigStorage();
    storage.updateComponentAccessToken("component-token", 7200);
    when(openService.getWxOpenConfigStorage()).thenReturn(storage);
    return new WxOpenComponentServiceImpl(openService);
  }

  @Test
  public void testSetDefaultAmsShareRatioSuccess() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentServiceImpl service = createService(openService);
    when(openService.post(SET_URL, "{\"share_ratio\":50}")).thenReturn("{\"ret\":0,\"err_msg\":\"\"}");

    WxOpenAmsResult result = service.setDefaultAmsShareRatio(50);
    assertTrue(result.isSuccess());
    assertEquals(result.getRet(), Integer.valueOf(0));
    assertEquals(result.getErrMsg(), "");
    verify(openService).post(SET_URL, "{\"share_ratio\":50}");
    assertTrue(WxOpenComponentService.class.getMethod("setDefaultAmsShareRatio", Integer.class).isDefault());
  }

  @Test
  public void testSetDefaultAmsShareRatioBusinessFailure() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentServiceImpl service = createService(openService);
    when(openService.post(SET_URL, "{\"share_ratio\":40}"))
      .thenReturn("{\"ret\":2056,\"err_msg\":\"服务商未在变现专区开通账户\"}");

    WxOpenAmsResult result = service.setDefaultAmsShareRatio(40);
    assertFalse(result.isSuccess());
    assertEquals(result.getRet(), Integer.valueOf(2056));
    assertEquals(result.getErrMsg(), "服务商未在变现专区开通账户");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testSetDefaultAmsShareRatioRejectsNegative() throws Exception {
    createService(mock(WxOpenService.class)).setDefaultAmsShareRatio(-1);
  }

  @Test
  public void testGetDefaultAmsShareRatioSuccess() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentServiceImpl service = createService(openService);
    when(openService.post(GET_URL, "{\"appid\":\"wxf3dsfsfsdf13d\"}"))
      .thenReturn("{\"ret\":0,\"err_msg\":\"\",\"share_ratio\":50}");
    when(openService.post(GET_URL, "{\"appid\":\"wxf3dsfsfsdf478\"}"))
      .thenReturn("{\"ret\":0,\"err_msg\":\"\",\"share_ratio\":40}");

    WxOpenAmsShareRatioResult spResult = service.getDefaultAmsShareRatio("wxf3dsfsfsdf13d");
    assertTrue(spResult.isSuccess());
    assertEquals(spResult.getShareRatio(), Integer.valueOf(50));

    WxOpenAmsShareRatioResult maResult = service.getDefaultAmsShareRatio("wxf3dsfsfsdf478");
    assertTrue(maResult.isSuccess());
    assertEquals(maResult.getShareRatio(), Integer.valueOf(40));
    assertTrue(WxOpenComponentService.class.getMethod("getDefaultAmsShareRatio", String.class).isDefault());
  }

  @Test
  public void testGetDefaultAmsShareRatioBusinessFailure() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentServiceImpl service = createService(openService);
    when(openService.post(GET_URL, "{\"appid\":\"wx123\"}"))
      .thenReturn("{\"ret\":1735,\"err_msg\":\"商户未完成协议签署流程\"}");

    WxOpenAmsShareRatioResult result = service.getDefaultAmsShareRatio("wx123");
    assertFalse(result.isSuccess());
    assertEquals(result.getRet(), Integer.valueOf(1735));
    assertNull(result.getShareRatio());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetDefaultAmsShareRatioRejectsBlankAppId() throws Exception {
    createService(mock(WxOpenService.class)).getDefaultAmsShareRatio("  ");
  }
}
