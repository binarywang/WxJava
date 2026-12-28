package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import example.wxjava.MiniappCodeService.Link;
import example.wxjava.MiniappCodeService.Store;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MiniappCodeTest {
  private static final String URL = "/wechat/miniapp/links/item/code";
  private static final String PAGE = "pages/item/detail";

  private static MockMvc endpoint(WxMaService wx, Store store) {
    when(wx.getWxMaConfig().getAppid()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(new MiniappCodeController(new MiniappCodeService(wx, store))).build();
  }

  @Test
  public void usesAuthorizedTargetAndRechecksBeforeCacheHits() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Store store = mock(Store.class);
    MockMvc mvc = endpoint(wx, store);
    Link link = new Link(PAGE, "item_7");
    byte[] image = {1, 2, 3};
    when(store.resolve("user", "app", "item")).thenReturn(link, link, null);
    when(store.get("app", "release", PAGE, link.scene)).thenReturn(null, image);
    when(wx.getQrcodeService().createWxaCodeUnlimitBytes(link.scene, PAGE, true, "release", 430, true, null, false))
        .thenReturn(image);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    verifyNoInteractions(store);
    for (int i = 0; i < 2; i++) {
      mvc.perform(post(URL).principal(() -> "user").param("page", "other").param("scene", "other"))
          .andExpect(status().isOk()).andExpect(content().bytes(image))
          .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
          .andExpect(header().string("Cache-Control", "no-store"));
    }
    mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isNotFound()).andExpect(content().bytes(new byte[0]));
    verify(store, times(3)).resolve("user", "app", "item");
    verify(store, times(2)).get("app", "release", link.page, link.scene);
    verify(store).put("app", "release", link.page, link.scene, image);
    verify(wx.getQrcodeService()).createWxaCodeUnlimitBytes(link.scene, link.page, true, "release", 430, true, null, false);
  }

  @Test
  public void rejectsMalformedLinksBeforeCacheOrSdk() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Store store = mock(Store.class);
    MockMvc mvc = endpoint(wx, store);
    for (Link link : new Link[]{new Link("pages/item?x=1", "ok"), new Link("/page", "ok"),
        new Link("page//item", "ok"), new Link(PAGE, "%23"), new Link(PAGE, "123456789012345678901234567890123")}) {
      when(store.resolve("user", "app", "item")).thenReturn(link);
      mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isBadRequest());
    }
    verify(store, never()).get(anyString(), anyString(), anyString(), anyString());
    verify(wx.getQrcodeService(), never()).createWxaCodeUnlimitBytes(any(), any(), anyBoolean(), any(),
        anyInt(), anyBoolean(), any(), anyBoolean());
  }

  @Test
  public void keepsCacheEntriesSeparateAcrossAppsPagesAndScenes() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Store store = mock(Store.class);
    MockMvc mvc = endpoint(wx, store);
    when(store.resolve("user", "app", "item")).thenReturn(new Link(PAGE, "first"),
        new Link("pages/list", "first"), new Link(PAGE, "second"));
    when(store.resolve("user", "other", "item")).thenReturn(new Link(PAGE, "first"));
    when(store.get("app", "release", PAGE, "first")).thenReturn(new byte[]{1});
    when(store.get("app", "release", "pages/list", "first")).thenReturn(new byte[]{2});
    when(store.get("app", "release", PAGE, "second")).thenReturn(new byte[]{3});
    when(store.get("other", "release", PAGE, "first")).thenReturn(new byte[]{4});
    for (byte expected = 1; expected <= 4; expected++) {
      if (expected == 4) {
        when(wx.getWxMaConfig().getAppid()).thenReturn("other");
      }
      mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isOk())
          .andExpect(content().bytes(new byte[]{expected}));
    }
    verify(wx.getQrcodeService(), never()).createWxaCodeUnlimitBytes(any(), any(), anyBoolean(), any(),
        anyInt(), anyBoolean(), any(), anyBoolean());
  }

  @Test
  public void neverCachesEmptyOrFailedResponses() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Store store = mock(Store.class);
    MockMvc mvc = endpoint(wx, store);
    Link link = new Link(PAGE, "item_8");
    when(store.resolve("user", "app", "item")).thenReturn(link);
    when(wx.getQrcodeService().createWxaCodeUnlimitBytes(link.scene, PAGE, true, "release", 430, true, null, false))
        .thenReturn(null, new byte[0]).thenThrow(new WxErrorException("private"));
    for (int i = 0; i < 3; i++) {
      mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isBadGateway())
          .andExpect(content().bytes(new byte[0]));
    }
    verify(wx.getQrcodeService(), times(3)).createWxaCodeUnlimitBytes(link.scene, PAGE, true, "release", 430, true, null, false);
    verify(store, never()).put(anyString(), anyString(), anyString(), anyString(), any());
  }
}
