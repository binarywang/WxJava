package example.wxjava;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import example.wxjava.OpenMpService.Directory;
import example.wxjava.OpenMpService.Grant;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.open.api.WxOpenMpService;
import me.chanjar.weixin.open.api.WxOpenService;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class OpenMpTest {
  private static final String URL = "/wechat/open/mp/menu";
  private static final Grant NORTH = new Grant("platform", "north", "first", 1, true, true);
  private static final Grant SOUTH = new Grant("platform", "south", "second", 2, true, true);

  private static MockMvc mvc(WxOpenService open, Directory directory) {
    when(open.getWxOpenConfigStorage().getComponentAppId()).thenReturn("platform");
    return MockMvcBuilders.standaloneSetup(new OpenMpController(new OpenMpService(open, directory))).build();
  }

  private static WxMpMenu menu(String name) {
    return WxMpMenu.fromJson("{\"menu\":{\"button\":[{\"name\":\"" + name + "\",\"sub_button\":["
        + "{\"name\":\"child\",\"url\":\"https://example.org/private\"}]}]},"
        + "\"conditionalmenu\":[{\"button\":[{\"name\":\"variant\",\"key\":\"private\"}],"
        + "\"matchrule\":{\"tag_id\":\"private\"}}]}");
  }

  @Test
  public void selectsFromSessionAndReturnsOnlyButtonNames() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Directory directory = mock(Directory.class);
    MockMvc mvc = mvc(open, directory);
    MockHttpSession north = new MockHttpSession();
    MockHttpSession south = new MockHttpSession();
    when(directory.find("platform", north.getId())).thenReturn(NORTH);
    when(directory.find("platform", south.getId())).thenReturn(SOUTH);
    WxOpenMpService first = mock(WxOpenMpService.class, RETURNS_DEEP_STUBS);
    WxOpenMpService second = mock(WxOpenMpService.class, RETURNS_DEEP_STUBS);
    when(open.getWxOpenComponentService().getWxMpServiceByAppid("first")).thenReturn(first);
    when(open.getWxOpenComponentService().getWxMpServiceByAppid("second")).thenReturn(second);
    when(first.getMenuService().menuGet()).thenReturn(menu("A"));
    when(second.getMenuService().menuGet()).thenReturn(menu("B"));
    for (MockHttpSession session : new MockHttpSession[]{north, south, north}) {
      byte[] body = mvc.perform(get(URL).session(session).param("tenant", "south").param("appId", "second"))
          .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
          .andReturn().getResponse().getContentAsByteArray();
      JsonNode view = new ObjectMapper().readTree(body);
      String expected = session == north ? "A" : "B";
      assertEquals(view.at("/ordinary/0/name").asText(), expected);
      assertEquals(view.at("/ordinary/0/children/0").asText(), "child");
      assertEquals(view.at("/conditional/0/0/name").asText(), "variant");
      assertFalse(view.toString().contains("private"));
    }
    verify(first.getMenuService(), times(2)).menuGet();
    verify(second.getMenuService()).menuGet();
  }

  @Test
  public void rejectsInvalidOrUnauthorizedBindingsBeforeSelectingService() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Directory directory = mock(Directory.class);
    MockMvc mvc = mvc(open, directory);
    for (Grant invalid : new Grant[]{null, new Grant("other", "north", "first", 1, true, true),
        new Grant("platform", " ", "first", 1, true, true), new Grant("platform", "north", "", 1, true, true),
        new Grant("platform", "north", "first", 1, false, true), new Grant("platform", "north", "first", 1, true, false)}) {
      when(directory.find(eq("platform"), anyString())).thenReturn(invalid);
      mvc.perform(get(URL)).andExpect(status().isForbidden()).andExpect(content().string(""));
    }
    verify(open.getWxOpenComponentService(), never()).getWxMpServiceByAppid(any());
  }

  @Test
  public void discardsResultAfterRevocationRebindingOrTenantSwitch() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Directory directory = mock(Directory.class);
    MockMvc mvc = mvc(open, directory);
    WxOpenMpService first = mock(WxOpenMpService.class, RETURNS_DEEP_STUBS);
    when(open.getWxOpenComponentService().getWxMpServiceByAppid("first")).thenReturn(first);
    when(first.getMenuService().menuGet()).thenReturn(menu("old"));
    for (Grant changed : new Grant[]{null, new Grant("platform", "north", "first", 2, true, true),
        new Grant("platform", "south", "first", 1, true, true), new Grant("platform", "north", "second", 1, true, true),
        new Grant("platform", "north", "first", 1, true, false)}) {
      when(directory.find(eq("platform"), anyString())).thenReturn(NORTH).thenReturn(changed);
      mvc.perform(get(URL)).andExpect(status().isForbidden()).andExpect(content().string(""));
    }
    verify(first.getMenuService(), times(5)).menuGet();
  }

  @Test
  public void distinguishesMissingMenuFromUpstreamFailure() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Directory directory = mock(Directory.class);
    MockMvc mvc = mvc(open, directory);
    when(directory.find(eq("platform"), anyString())).thenReturn(NORTH);
    WxOpenMpService first = mock(WxOpenMpService.class, RETURNS_DEEP_STUBS);
    when(open.getWxOpenComponentService().getWxMpServiceByAppid("first")).thenReturn(first);
    when(first.getMenuService().menuGet()).thenReturn(null).thenThrow(new WxErrorException("private"));
    mvc.perform(get(URL)).andExpect(status().isNoContent());
    mvc.perform(get(URL)).andExpect(status().isBadGateway()).andExpect(content().string(""));
    verify(open.getWxOpenComponentService(), times(2)).getWxMpServiceByAppid("first");
  }
}
