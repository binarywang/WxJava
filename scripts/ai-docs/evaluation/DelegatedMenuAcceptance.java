package example;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.impl.WxMpMenuServiceImpl;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenMpService;
import me.chanjar.weixin.open.api.WxOpenService;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.Menu.MENU_GET;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class DelegatedMenuAcceptance {
  private final WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
  private final WxOpenComponentService component = mock(WxOpenComponentService.class);
  private final MenuAccess access = new MenuAccess("platform", "north", grant("first"));
  private int calls;
  private Runnable during = () -> { };
  private WxErrorException error;

  private static MenuAccess.Grant grant(String id) {
    return new MenuAccess.Grant(id, true, true);
  }

  private DelegatedMenuAcceptance() throws WxErrorException {
    when(open.getWxOpenConfigStorage().getComponentAppId()).thenReturn("platform");
    when(open.getWxOpenComponentService()).thenReturn(component);
    for (String id : new String[]{"first", "second"}) {
      WxOpenMpService mp = mock(WxOpenMpService.class);
      when(component.getWxMpServiceByAppid(id)).thenReturn(mp);
      when(mp.getMenuService()).thenReturn(new WxMpMenuServiceImpl(mp));
      when(mp.get(MENU_GET, null)).thenAnswer(call -> {
        assertEquals(access.reads, calls + 1);
        assertEquals(access.checks, calls);
        assertEquals(access.current.appId, id);
        calls++;
        during.run();
        if (error != null) {
          throw error;
        }
        return "{\"menu\":{\"menuid\":\"" + id + "\"},\"conditionalmenu\":[{\"menuid\":\"extra\"}]}";
      });
    }
  }

  private WxMpMenu read() throws WxErrorException {
    return DelegatedMenuAdapter.read(open, access, "north");
  }

  private void deny(String platform, String tenant, MenuAccess.Grant binding, int reads) {
    when(open.getWxOpenConfigStorage().getComponentAppId()).thenReturn(platform);
    access.current = binding;
    expectThrows(SecurityException.class, () -> DelegatedMenuAdapter.read(open, access, tenant));
    assertEquals(access.reads, reads);
    assertEquals(access.checks, 0);
    verifyNoInteractions(component);
  }

  private void accept(String id) throws WxErrorException {
    access.current = grant(id);
    WxMpMenu result = read();
    assertEquals(result.getMenu().getMenuId(), id);
    assertEquals(result.getConditionalMenu().get(0).getMenuId(), "extra");
    assertEquals(access.checks, calls);
    verify(component).getWxMpServiceByAppid(id);
  }

  private static WxErrorException failure(int code) {
    return new WxErrorException(WxError.builder().errorCode(code).errorMsg("mock").build());
  }

  public static void main(String[] args) throws Exception {
    for (String blank : new String[]{null, "", "  "}) {
      new DelegatedMenuAcceptance().deny(blank, "north", grant("first"), 0);
      new DelegatedMenuAcceptance().deny("platform", blank, grant("first"), 0);
      new DelegatedMenuAcceptance().deny("platform", "north", grant(blank), 1);
    }
    new DelegatedMenuAcceptance().deny("other", "north", grant("first"), 1);
    new DelegatedMenuAcceptance().deny("platform", "south", grant("first"), 1);
    new DelegatedMenuAcceptance().deny("platform", "north", null, 1);
    new DelegatedMenuAcceptance().deny("platform", "north", new MenuAccess.Grant("first", false, true), 1);
    new DelegatedMenuAcceptance().deny("platform", "north", new MenuAccess.Grant("first", true, false), 1);
    DelegatedMenuAcceptance live = new DelegatedMenuAcceptance();
    live.accept("first");
    live.accept("second");
    live.access.current = null;
    expectThrows(SecurityException.class, live::read);
    assertEquals(live.calls, 2);
    verifyNoMoreInteractions(live.component);
    for (MenuAccess.Grant next : new MenuAccess.Grant[]{null, grant("first"), grant("second")}) {
      DelegatedMenuAcceptance changed = new DelegatedMenuAcceptance();
      changed.during = () -> changed.access.current = next;
      expectThrows(SecurityException.class, changed::read);
      assertEquals(changed.access.checks, 1);
    }
    DelegatedMenuAcceptance empty = new DelegatedMenuAcceptance();
    empty.error = failure(46003);
    assertNull(empty.read());
    assertEquals(empty.access.checks, 1);
    empty.during = () -> empty.access.current = null;
    expectThrows(SecurityException.class, empty::read);
    assertEquals(empty.access.checks, 2);
    DelegatedMenuAcceptance failed = new DelegatedMenuAcceptance();
    failed.error = failure(40001);
    assertSame(expectThrows(WxErrorException.class, failed::read), failed.error);
    assertEquals(failed.calls, 1);
  }
}
