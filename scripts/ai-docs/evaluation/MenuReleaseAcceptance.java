package example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpMenuService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpMenuServiceImpl;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.Menu.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class MenuReleaseAcceptance {
  private static final String CLICK = "{\"type\":\"click\",\"name\":\"查询\",\"key\":\"LOOKUP\"}";
  private static final String GROUP = "{\"name\":\"服务\",\"sub_button\":[{\"type\":\"view\",\"name\":\"首页\","
      + "\"url\":\"https://example.org/home\"}]}";
  private static final String APPROVED = "{\"button\":[" + CLICK + "," + GROUP + "]}";
  private static final String BEFORE = "{\"menu\":{\"menuid\":\"1\",\"button\":[" + CLICK + "]},"
      + "\"conditionalmenu\":[{\"menuid\":\"2\",\"button\":[" + GROUP + "]}]}";
  private static final String AFTER = "{\"menu\":{\"menuid\":\"3\",\"button\":[" + CLICK + "," + GROUP + "]}}";
  private final WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
  private final WxMpMenuService api = spy(new WxMpMenuServiceImpl(wx));
  private final WxErrorException failure = new WxErrorException("mock");
  private final MenuChanges changes;
  private int reads;
  private int creates;
  private int failAt;
  private String previous = BEFORE;
  private String result = AFTER;

  private MenuReleaseAcceptance(String app, String approved) throws WxErrorException {
    changes = new MenuChanges("admin", app, "change", approved, true);
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn(app);
    when(wx.getMenuService()).thenReturn(api);
    when(wx.get(eq(MENU_GET), isNull())).thenAnswer(call -> {
      assertTrue(changes.claimed);
      assertEquals(reads, creates);
      reads++;
      if (failAt == (reads == 1 ? 1 : 3)) {
        throw failure;
      }
      String json = reads == 1 ? previous : result;
      if (json == null) {
        throw new WxErrorException(WxError.builder().errorCode(46003).build());
      }
      return json;
    });
    when(wx.post(eq(MENU_CREATE), anyString())).thenAnswer(call -> {
      assertEquals(reads, 1);
      assertEquals(changes.backups, 1);
      assertEquals(changes.previous, previous == null ? null : WxMpMenu.fromJson(previous).toJson());
      Gson gson = new Gson();
      assertEquals(gson.fromJson((String) call.getArgument(1), JsonObject.class), gson.fromJson(approved, JsonObject.class));
      creates++;
      if (failAt == 2) {
        throw failure;
      }
      return "{\"errcode\":0}";
    });
  }

  private MenuReleaseAcceptance() throws WxErrorException {
    this("app", APPROVED);
  }

  private boolean publish() throws WxErrorException {
    return MenuReleaseAdapter.publish(wx, changes, "admin", "change");
  }

  private void deny(String app, String user, String id, int attempts) throws WxErrorException {
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn(app);
    assertFalse(MenuReleaseAdapter.publish(wx, changes, user, id));
    assertEquals(changes.attempts, attempts);
    assertFalse(changes.claimed);
    verifyNoInteractions(api);
  }

  private void verifyRun(int queries, int posts) throws WxErrorException {
    assertEquals(changes.attempts, 1);
    assertFalse(publish());
    assertEquals(changes.attempts, 2);
    assertEquals(reads, queries);
    assertEquals(creates, posts);
    verify(api, times(queries)).menuGet();
    verify(api, times(posts)).menuCreate(any(WxMenu.class));
    verifyNoMoreInteractions(api);
  }

  private void check(String json, boolean expected) throws WxErrorException {
    result = json;
    assertEquals(publish(), expected);
    verifyRun(2, 1);
  }

  public static void main(String[] args) throws Exception {
    WxMpService service = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    WxMpMenuService menus = service.getMenuService();
    WxMpMenu original = WxMpMenu.fromJson(BEFORE);
    when(menus.menuGet()).thenReturn(original).thenReturn(null);
    assertSame(MenuReleaseAdapter.preview(service), original);
    assertNull(MenuReleaseAdapter.preview(service));
    verify(menus, times(2)).menuGet();
    verifyNoMoreInteractions(menus);
    new MenuReleaseAcceptance().check(AFTER, true);
    MenuReleaseAcceptance initial = new MenuReleaseAcceptance("south", APPROVED.replace("LOOKUP", "SOUTH"));
    initial.previous = null;
    initial.check(AFTER.replace("LOOKUP", "SOUTH"), true);
    for (String wrong : new String[]{null, "{}", BEFORE, AFTER.replace("LOOKUP", "OTHER"),
        AFTER.replace("查询", "客服"), AFTER.replace("click", "view"), AFTER.replace("/home", "/away"),
        AFTER.replace(CLICK + "," + GROUP, GROUP + "," + CLICK)}) {
      new MenuReleaseAcceptance().check(wrong, false);
    }
    for (int step = 1; step <= 3; step++) {
      MenuReleaseAcceptance trial = new MenuReleaseAcceptance();
      trial.failAt = step;
      assertSame(expectThrows(WxErrorException.class, trial::publish), trial.failure);
      trial.verifyRun(step == 3 ? 2 : 1, step == 1 ? 0 : 1);
    }
    MenuReleaseAcceptance write = new MenuReleaseAcceptance();
    write.changes.backupFailure = new IllegalStateException("mock");
    assertSame(expectThrows(IllegalStateException.class, write::publish), write.changes.backupFailure);
    write.verifyRun(1, 0);
    MenuReleaseAcceptance pending = new MenuReleaseAcceptance();
    pending.changes.approved = false;
    pending.deny("app", "admin", "change", 1);
    new MenuReleaseAcceptance().deny("other", "admin", "change", 1);
    new MenuReleaseAcceptance().deny("app", "other", "change", 1);
    new MenuReleaseAcceptance().deny("app", "admin", "other", 1);
    for (String blank : new String[]{null, "", " "}) {
      new MenuReleaseAcceptance().deny(blank, "admin", "change", 0);
      new MenuReleaseAcceptance().deny("app", blank, "change", 0);
      new MenuReleaseAcceptance().deny("app", "admin", blank, 0);
    }
  }
}
