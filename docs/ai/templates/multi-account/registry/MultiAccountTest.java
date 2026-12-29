package example.wxjava;

import com.binarywang.spring.starter.wxjava.mp.service.WxMpMultiServices;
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
  public void queriesOnlyTheServiceReturnedForThisAccount() throws Exception {
    WxMpMultiServices services = mock(WxMpMultiServices.class);
    WxMpService north = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    WxMpService south = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    when(services.getWxMpService("north")).thenReturn(north);
    when(services.getWxMpService("south")).thenReturn(south);
    WxMpMenu first = new WxMpMenu();
    WxMpMenu second = new WxMpMenu();
    when(north.getMenuService().menuGet()).thenReturn(first);
    when(south.getMenuService().menuGet()).thenReturn(second);
    assertSame(MultiAccountService.read(services, "north"), first);
    WxMpConfigStorageHolder.set("north");
    assertThrows(IllegalArgumentException.class, () -> MultiAccountService.read(services, "missing"));
    assertEquals(WxMpConfigStorageHolder.get(), "default");
    assertSame(MultiAccountService.read(services, "south"), second);
    verify(services).getWxMpService("missing");
    verify(north, never()).switchover(any());
    verify(south, never()).switchover(any());
    verify(north.getMenuService()).menuGet();
    verify(south.getMenuService()).menuGet();
  }

  @Test
  public void rejectsBlankBeforeLookup() {
    WxMpMultiServices services = mock(WxMpMultiServices.class);
    for (String invalid : new String[]{null, "", "  ", "　"}) {
      WxMpConfigStorageHolder.set("north");
      assertThrows(IllegalArgumentException.class, () -> MultiAccountService.read(services, invalid));
      assertEquals(WxMpConfigStorageHolder.get(), "default");
    }
    verify(services, never()).getWxMpService(any());
    verifyNoInteractions(services);
  }

  @Test
  public void keepsSharedSelectionUntilQueryEnds() throws Exception {
    WxMpMultiServices services = mock(WxMpMultiServices.class);
    WxMpService mp = mock(WxMpService.class);
    WxMpMenuService menus = mock(WxMpMenuService.class);
    when(services.getWxMpService("north")).thenAnswer(call -> {
      WxMpConfigStorageHolder.set("north");
      return mp;
    });
    when(mp.getMenuService()).thenReturn(menus);
    when(menus.menuGet()).thenAnswer(call -> {
      assertEquals(WxMpConfigStorageHolder.get(), "north");
      throw new WxErrorException("mock");
    });
    assertThrows(WxErrorException.class, () -> MultiAccountService.read(services, "north"));
    assertEquals(WxMpConfigStorageHolder.get(), "default");
    verify(mp, never()).switchover(any());
    verify(menus).menuGet();
  }
}
