package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.api.WxOpenConfigStorage;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.minishop.MinishopCategories;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

/**
 * 小商店类目响应解析的单元测试，不依赖微信凭据.
 */
public class WxOpenMinishopCategoriesTest {

  @Test
  public void returnsResultWhenCatListIsMissing() throws Exception {
    MinishopCategories categories = getCategories("{\"errcode\":0,\"errmsg\":\"ok\"}");

    assertEquals(categories.getErrcode(), Integer.valueOf(0));
    assertNull(categories.getCatList());
  }

  @Test
  public void keepsEmptyCatList() throws Exception {
    assertTrue(getCategories("{\"errcode\":0,\"cat_list\":[]}").getCatList().isEmpty());
  }

  @Test
  public void parsesCatList() throws Exception {
    MinishopCategories categories =
      getCategories("{\"errcode\":0,\"cat_list\":[{\"cat_id\":2,\"f_cat_id\":1,\"name\":\"类目\"}]}");

    assertEquals(categories.getCatList().size(), 1);
    assertEquals(categories.getCatList().get(0).getName(), "类目");
  }

  private static MinishopCategories getCategories(String response) throws Exception {
    WxOpenConfigStorage config = mock(WxOpenConfigStorage.class);
    when(config.getAuthorizerAccessToken("appid")).thenReturn("FAKE_TOKEN");
    WxOpenService service = mock(WxOpenService.class);
    when(service.getWxOpenConfigStorage()).thenReturn(config);
    when(service.post(anyString(), anyString())).thenReturn(response);
    return new WxOpenComponentServiceImpl(service).getMinishopCategories("appid", 1);
  }
}
