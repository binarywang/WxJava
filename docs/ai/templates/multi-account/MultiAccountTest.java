package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpMenuService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class MultiAccountTest {
  @Test
  public void switchesOnEveryTaskAndStopsOnUnknownAccount() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    WxMpMenuService menus = mock(WxMpMenuService.class);
    WxMpMenu north = new WxMpMenu();
    WxMpMenu south = new WxMpMenu();
    when(mp.getMenuService()).thenReturn(menus);
    when(mp.switchover(anyString())).thenAnswer(call -> {
      String account = call.getArgument(0);
      if (!"north".equals(account) && !"south".equals(account)) {
        return false;
      }
      WxMpConfigStorageHolder.set(account);
      return true;
    });
    when(menus.menuGet()).thenAnswer(call -> {
      switch (WxMpConfigStorageHolder.get()) {
        case "north": return north;
        case "south": return south;
        default: throw new AssertionError("未选择公众号");
      }
    });
    assertSame(MultiAccountService.read(mp, "north"), north);
    assertEquals(WxMpConfigStorageHolder.get(), "default");
    WxMpConfigStorageHolder.set("north");
    assertThrows(IllegalArgumentException.class, () -> MultiAccountService.read(mp, "missing"));
    assertEquals(WxMpConfigStorageHolder.get(), "default");
    assertSame(MultiAccountService.read(mp, "south"), south);
    assertEquals(WxMpConfigStorageHolder.get(), "default");
    verify(mp).switchover("missing");
    verify(menus, times(2)).menuGet();
  }

  @Test
  public void rejectsBlankBeforeSwitching() {
    WxMpService mp = mock(WxMpService.class);
    for (String invalid : new String[]{null, "", "  ", "　"}) {
      WxMpConfigStorageHolder.set("north");
      assertThrows(IllegalArgumentException.class, () -> MultiAccountService.read(mp, invalid));
      assertEquals(WxMpConfigStorageHolder.get(), "default");
    }
    verify(mp, never()).switchover(any());
    verifyNoInteractions(mp);
  }

  @Test
  public void clearsOnSelectionAndQueryFailure() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    WxMpMenuService menus = mock(WxMpMenuService.class);
    when(mp.switchover("north")).thenThrow(IllegalStateException.class);
    when(mp.switchover("south")).thenReturn(true);
    when(mp.getMenuService()).thenReturn(menus);
    when(menus.menuGet()).thenThrow(new WxErrorException("mock"));
    WxMpConfigStorageHolder.set("south");
    assertThrows(IllegalStateException.class, () -> MultiAccountService.read(mp, "north"));
    assertEquals(WxMpConfigStorageHolder.get(), "default");
    WxMpConfigStorageHolder.set("north");
    assertThrows(WxErrorException.class, () -> MultiAccountService.read(mp, "south"));
    assertEquals(WxMpConfigStorageHolder.get(), "default");
    verify(menus).menuGet();
  }
}
