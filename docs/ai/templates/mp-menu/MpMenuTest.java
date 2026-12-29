package example.wxjava;

import example.wxjava.MpMenuService.Change;
import example.wxjava.MpMenuService.Changes;
import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.bean.menu.WxMenuRule;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import org.mockito.InOrder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class MpMenuTest {
  private static final String PREVIEW = "/wechat/mp/menu/rev/preview";
  private static final String PUBLISH = "/wechat/mp/menu/rev/publish";
  private static final String OLD = "{\"type\":\"click\",\"name\":\"Old\",\"key\":\"OLD\"}";
  private static final String GROUP = "{\"name\":\"Shop\",\"sub_button\":[{\"type\":\"click\",\"name\":\"Buy\",\"key\":\"BUY\"}]}";
  private static final String MENU = "{\"button\":[" + GROUP + "," + OLD + "]}";
  private static final String AFTER = "{\"menu\":" + MENU + "}";

  private static MockMvc endpoint(WxMpService wx, Changes changes) {
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(new MpMenuController(new MpMenuService(wx, changes))).build();
  }

  @Test
  public void backUpBeforePublishingAndReadBackDespiteNullId() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Changes changes = mock(Changes.class);
    MockMvc mvc = endpoint(wx, changes);
    Change change = new Change("app", "rev", WxMenu.fromJson(MENU));
    WxMpMenu before = WxMpMenu.fromJson("{\"menu\":{\"button\":[" + OLD + "]},\"conditionalmenu\":[{\"menuid\":\"12\"}]}");
    when(changes.claim("admin", "app", "rev")).thenReturn(change).thenReturn(null);
    when(changes.backup(change, before.toJson())).thenReturn(true);
    when(wx.getMenuService().menuGet()).thenReturn(before, WxMpMenu.fromJson(AFTER));
    when(wx.getMenuService().menuCreate(change.menu)).thenReturn(null);
    mvc.perform(post(PUBLISH).principal(() -> "admin").param("menu", "untrusted")).andExpect(status().isNoContent());
    mvc.perform(post(PUBLISH).principal(() -> "admin")).andExpect(status().isConflict());
    InOrder order = inOrder(changes, wx.getMenuService());
    order.verify(wx.getMenuService()).menuGet();
    order.verify(changes).backup(change, before.toJson());
    order.verify(wx.getMenuService()).menuCreate(change.menu);
    order.verify(wx.getMenuService()).menuGet();
    order.verify(changes).complete(change);
    verify(wx.getMenuService(), never()).menuDelete();
  }

  @Test
  public void previewIsReadOnlyAndInvalidClaimsCannotPublish() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Changes changes = mock(Changes.class);
    MockMvc mvc = endpoint(wx, changes);
    mvc.perform(get(PREVIEW)).andExpect(status().isUnauthorized());
    mvc.perform(post(PUBLISH)).andExpect(status().isUnauthorized());
    verifyNoInteractions(changes);
    mvc.perform(get(PREVIEW).principal(() -> "denied")).andExpect(status().isNotFound());
    when(changes.preview("admin", "app", "rev")).thenReturn(new Change("app", "rev", WxMenu.fromJson(MENU)));
    when(wx.getMenuService().menuGet()).thenReturn(WxMpMenu.fromJson(
        "{\"menu\":{\"button\":[" + OLD + "]},\"conditionalmenu\":[{\"menuid\":\"PRIVATE\"}]}"));
    String body = mvc.perform(get(PREVIEW).principal(() -> "admin")).andExpect(status().isOk())
        .andExpect(header().string("Cache-Control", "no-store")).andReturn().getResponse().getContentAsString();
    assertTrue(body.contains("BUY") && body.contains("OLD"));
    assertFalse(body.contains("PRIVATE"));
    verify(changes, never()).claim(anyString(), anyString(), anyString());
    WxMenu conditional = WxMenu.fromJson(MENU);
    conditional.setMatchRule(new WxMenuRule());
    for (Change invalid : new Change[]{null, new Change("other", "rev", WxMenu.fromJson(MENU)),
        new Change("app", "wrong", WxMenu.fromJson(MENU)), new Change("app", "rev", conditional),
        new Change("app", "rev", new WxMenu())}) {
      when(changes.claim("admin", "app", "rev")).thenReturn(invalid);
      mvc.perform(post(PUBLISH).principal(() -> "admin")).andExpect(status().isConflict());
    }
    verify(wx.getMenuService()).menuGet();
    verify(wx.getMenuService(), never()).menuCreate(any(WxMenu.class));
  }

  @Test
  public void failedBackupBlocksWritesAndUnverifiedChangesStayClaimed() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Changes changes = mock(Changes.class);
    MockMvc mvc = endpoint(wx, changes);
    Change change = new Change("app", "rev", WxMenu.fromJson(MENU));
    when(changes.claim("admin", "app", "rev")).thenReturn(change);
    when(changes.backup(change, null)).thenReturn(false, true);
    when(wx.getMenuService().menuGet()).thenReturn(null, null, WxMpMenu.fromJson(AFTER.replace("BUY", "OTHER")), null);
    when(wx.getMenuService().menuCreate(change.menu)).thenReturn(null).thenThrow(new WxErrorException("timeout"));
    mvc.perform(post(PUBLISH).principal(() -> "admin")).andExpect(status().isConflict());
    verify(wx.getMenuService(), never()).menuCreate(any(WxMenu.class));
    mvc.perform(post(PUBLISH).principal(() -> "admin")).andExpect(status().isConflict());
    mvc.perform(post(PUBLISH).principal(() -> "admin")).andExpect(status().isBadGateway());
    verify(wx.getMenuService(), times(2)).menuCreate(change.menu);
    verify(wx.getMenuService(), never()).menuDelete();
    verify(changes, never()).complete(change);
  }
}
