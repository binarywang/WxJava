package example.wxjava;

import example.wxjava.OpenMiniappService.Grants;
import example.wxjava.OpenMiniappService.Route;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.api.WxOpenService;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class OpenMiniappTest {
  private static final String URL = "/wechat/open/miniapp/links/item/code";
  private static final String PAGE = "pages/shop/index";
  private static final String SCENE = "product_1";
  private static final Route NORTH = new Route("platform", "north", "item", "first", PAGE, SCENE, "v1");
  private static final Route SOUTH = new Route("platform", "south", "item", "second", PAGE, SCENE, "v2");

  private static MockMvc mvc(WxOpenService open, Grants grants) {
    when(open.getWxOpenConfigStorage().getComponentAppId()).thenReturn("platform");
    return MockMvcBuilders.standaloneSetup(new OpenMiniappController(new OpenMiniappService(open, grants))).build();
  }

  @Test
  public void separatesAuthorizersAndIgnoresClientDestinations() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Grants grants = mock(Grants.class);
    MockMvc mvc = mvc(open, grants);
    MockHttpSession north = new MockHttpSession();
    MockHttpSession south = new MockHttpSession();
    when(grants.resolve("platform", north.getId(), "item")).thenReturn(NORTH);
    when(grants.resolve("platform", south.getId(), "item")).thenReturn(SOUTH);
    WxOpenMaService first = mock(WxOpenMaService.class, RETURNS_DEEP_STUBS);
    WxOpenMaService second = mock(WxOpenMaService.class, RETURNS_DEEP_STUBS);
    when(open.getWxOpenComponentService().getWxMaServiceByAppid("first")).thenReturn(first);
    when(open.getWxOpenComponentService().getWxMaServiceByAppid("second")).thenReturn(second);
    byte[] a = {1, 2};
    byte[] b = {3, 4};
    when(first.getQrcodeService().createWxaCodeUnlimitBytes(SCENE, PAGE, true, "release", 430, true, null, false))
        .thenReturn(a);
    when(second.getQrcodeService().createWxaCodeUnlimitBytes(SCENE, PAGE, true, "release", 430, true, null, false))
        .thenReturn(b);
    when(grants.publish(north.getId(), NORTH, a)).thenReturn(true);
    when(grants.publish(south.getId(), SOUTH, b)).thenReturn(true);
    mvc.perform(post(URL).session(north).param("appId", "second").param("scene", "other").param("page", "other"))
        .andExpect(status().isOk()).andExpect(content().bytes(a)).andExpect(header().string("Cache-Control", "no-store"));
    mvc.perform(post(URL).session(south)).andExpect(status().isOk()).andExpect(content().bytes(b));
    when(grants.cached(north.getId(), NORTH)).thenReturn(a);
    mvc.perform(post(URL).session(north)).andExpect(status().isOk()).andExpect(content().bytes(a));
    verify(open.getWxOpenComponentService()).getWxMaServiceByAppid("first");
    verify(open.getWxOpenComponentService()).getWxMaServiceByAppid("second");
  }

  @Test
  public void rejectsWrongOrMalformedMappingsBeforeCacheRead() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Grants grants = mock(Grants.class);
    MockMvc mvc = mvc(open, grants);
    for (Route invalid : new Route[]{null, new Route("other", "north", "item", "first", PAGE, SCENE, "v1"),
        new Route("platform", "north", "other", "first", PAGE, SCENE, "v1"),
        new Route("platform", "north", "item", "first", PAGE, SCENE, " "),
        new Route("platform", "north", "item", "", PAGE, SCENE, "v1")}) {
      when(grants.resolve(eq("platform"), anyString(), eq("item"))).thenReturn(invalid);
      mvc.perform(post(URL)).andExpect(status().isForbidden());
    }
    for (Route invalid : new Route[]{new Route("platform", "north", "item", "first", PAGE + "?x=1", SCENE, "v1"),
        new Route("platform", "north", "item", "first", PAGE, "123456789012345678901234567890123", "v1")}) {
      when(grants.resolve(eq("platform"), anyString(), eq("item"))).thenReturn(invalid);
      mvc.perform(post(URL)).andExpect(status().isBadRequest());
    }
    verify(grants, never()).cached(any(), any());
    verify(open.getWxOpenComponentService(), never()).getWxMaServiceByAppid(any());
  }

  @Test
  public void refusesRevokedCacheEntry() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Grants grants = mock(Grants.class);
    MockMvc mvc = mvc(open, grants);
    MockHttpSession session = new MockHttpSession();
    when(grants.resolve("platform", session.getId(), "item")).thenReturn(NORTH);
    when(grants.cached(session.getId(), NORTH)).thenThrow(new SecurityException());
    mvc.perform(post(URL).session(session)).andExpect(status().isForbidden()).andExpect(content().string(""));
    verify(open.getWxOpenComponentService(), never()).getWxMaServiceByAppid(any());
  }

  @Test
  public void dropsStaleGenerationAndDoesNotPublishEmptyOrFailedResults() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Grants grants = mock(Grants.class);
    MockMvc mvc = mvc(open, grants);
    MockHttpSession session = new MockHttpSession();
    when(grants.resolve("platform", session.getId(), "item")).thenReturn(NORTH);
    WxOpenMaService first = mock(WxOpenMaService.class, RETURNS_DEEP_STUBS);
    when(open.getWxOpenComponentService().getWxMaServiceByAppid("first")).thenReturn(first);
    when(first.getQrcodeService().createWxaCodeUnlimitBytes(SCENE, PAGE, true, "release", 430, true, null, false))
        .thenReturn(new byte[]{1}).thenReturn(new byte[0]).thenReturn(null).thenThrow(new WxErrorException("private"));
    when(grants.publish(session.getId(), NORTH, new byte[]{1})).thenReturn(false);
    mvc.perform(post(URL).session(session)).andExpect(status().isForbidden()).andExpect(content().string(""));
    for (int i = 0; i < 3; i++) {
      mvc.perform(post(URL).session(session)).andExpect(status().isBadGateway()).andExpect(content().string(""));
    }
    verify(grants).publish(any(), any(), any());
  }
}
