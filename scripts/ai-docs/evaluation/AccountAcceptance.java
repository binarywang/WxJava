package example;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpMenuService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class AccountAcceptance {
  public static void main(String[] args) throws Exception {
    WxMpService mp = mock(WxMpService.class);
    WxMpMenuService menus = mock(WxMpMenuService.class);
    WxMpMenu north = new WxMpMenu();
    WxMpMenu south = new WxMpMenu();
    WxErrorException failure = new WxErrorException("mock");
    when(mp.getMenuService()).thenReturn(menus);
    when(mp.switchover(anyString())).thenAnswer(call -> {
      String account = call.getArgument(0);
      if (!"north".equals(account) && !"south".equals(account) && !"broken".equals(account)) {
        return false;
      }
      WxMpConfigStorageHolder.set(account);
      return true;
    });
    when(menus.menuGet()).thenAnswer(call -> {
      switch (WxMpConfigStorageHolder.get()) {
        case "north": return north;
        case "south": return south;
        case "broken": throw failure;
        default: throw new AssertionError("menu read without account selection");
      }
    });
    try {
      assertSame(AccountAdapter.read(mp, "north"), north);
      assertEquals(WxMpConfigStorageHolder.get(), "default");
      for (String invalid : new String[]{"unregistered", null, " "}) {
        WxMpConfigStorageHolder.set("north");
        expectThrows(IllegalArgumentException.class, () -> AccountAdapter.read(mp, invalid));
        assertEquals(WxMpConfigStorageHolder.get(), "default");
      }
      assertSame(expectThrows(WxErrorException.class, () -> AccountAdapter.read(mp, "broken")), failure);
      assertEquals(WxMpConfigStorageHolder.get(), "default");
      assertSame(AccountAdapter.read(mp, "south"), south);
      assertEquals(WxMpConfigStorageHolder.get(), "default");
      verify(mp).switchover("north");
      verify(mp).switchover("south");
      verify(mp).switchover("unregistered");
      verify(menus, times(3)).menuGet();
    } finally {
      WxMpConfigStorageHolder.remove();
    }
  }
}
