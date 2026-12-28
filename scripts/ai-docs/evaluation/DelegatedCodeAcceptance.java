package example;

import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaQrcodeServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxaCodeUnlimit;
import cn.binarywang.wx.miniapp.executor.QrcodeBytesRequestExecutor;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Qrcode.GET_WXACODE_UNLIMIT_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class DelegatedCodeAcceptance {
  private final WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
  private final WxOpenComponentService component = mock(WxOpenComponentService.class);
  private final CodeGrants grants = new CodeGrants();
  private final WxErrorException failure = new WxErrorException("mock");
  private String page = "pages/item_1/detail";
  private String scene = "s-2";
  private String app = "first";
  private byte[] image = {1, 2};
  private int calls;
  private Runnable during = () -> { };
  private boolean fail;

  private DelegatedCodeAcceptance() throws WxErrorException {
    when(open.getWxOpenConfigStorage().getComponentAppId()).thenReturn("platform");
    when(open.getWxOpenComponentService()).thenReturn(component);
    register("first");
    register("second");
    bind();
  }

  private void register(String id) throws WxErrorException {
    WxOpenMaService wx = mock(WxOpenMaService.class, RETURNS_DEEP_STUBS);
    when(component.getWxMaServiceByAppid(id)).thenReturn(wx);
    when(wx.getQrcodeService()).thenReturn(new WxMaQrcodeServiceImpl(wx));
    when(wx.getRequestHttp().getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(wx.execute(any(), anyString(), any())).thenAnswer(call -> {
      calls++;
      assertEquals(id, app);
      assertEquals(grants.reads, grants.lookups);
      assertEquals(grants.writes, calls - 1);
      assertTrue(call.getArgument(0) instanceof QrcodeBytesRequestExecutor);
      assertEquals((String) call.getArgument(1), GET_WXACODE_UNLIMIT_URL);
      WxaCodeUnlimit request = call.getArgument(2);
      JsonObject json = new Gson().fromJson(request.toJson(), JsonObject.class);
      assertEquals(json.get("scene").getAsString(), scene);
      assertEquals(json.get("page").getAsString(), page);
      assertTrue(json.get("check_path").getAsBoolean());
      assertEquals(json.get("env_version").getAsString(), "release");
      assertEquals(json.get("width").getAsInt(), 430);
      assertTrue(json.get("auto_color").getAsBoolean());
      assertFalse(json.get("is_hyaline").getAsBoolean());
      assertNull(request.getLineColor());
      during.run();
      if (fail) {
        throw failure;
      }
      return image;
    });
  }

  private void bind() {
    grants.bind("platform", "north", "link", app, page, scene);
  }

  private void revoke() {
    grants.revoke("platform", "north", "link");
  }

  private byte[] generate() throws WxErrorException {
    return DelegatedCodeAdapter.generate(open, grants, "north", "link");
  }

  private void invalid(String platform, String tenant, String link, int reads) {
    when(open.getWxOpenConfigStorage().getComponentAppId()).thenReturn(platform);
    expectThrows(IllegalArgumentException.class, () -> DelegatedCodeAdapter.generate(open, grants, tenant, link));
    assertEquals(grants.lookups, reads);
    assertEquals(grants.reads + grants.writes, 0);
    verifyNoInteractions(component);
  }

  private void denied(String platform, String tenant, String link) {
    when(open.getWxOpenConfigStorage().getComponentAppId()).thenReturn(platform);
    expectThrows(SecurityException.class, () -> DelegatedCodeAdapter.generate(open, grants, tenant, link));
    assertEquals(grants.lookups, 1);
    assertEquals(grants.reads + grants.writes, 0);
    verifyNoInteractions(component);
  }

  private void roundTrip(int count) throws WxErrorException {
    bind();
    byte[] expected = image.clone();
    byte[] actual = generate();
    assertEquals(actual, expected);
    actual[0]++;
    assertEquals(generate(), expected);
    assertEquals(calls, count);
    assertEquals(grants.lookups, count * 2);
    assertEquals(grants.reads, count * 2);
    assertEquals(grants.writes, count);
  }

  public static void main(String[] args) throws Exception {
    for (String blank : new String[]{null, "", "  "}) {
      new DelegatedCodeAcceptance().invalid(blank, "north", "link", 0);
      new DelegatedCodeAcceptance().invalid("platform", blank, "link", 0);
      new DelegatedCodeAcceptance().invalid("platform", "north", blank, 0);
      DelegatedCodeAcceptance missing = new DelegatedCodeAcceptance();
      missing.app = blank;
      missing.bind();
      missing.invalid("platform", "north", "link", 1);
    }
    for (String bad : new String[]{null, "", "/page", "a//b", "page/", "page?q", "a.b"}) {
      DelegatedCodeAcceptance invalid = new DelegatedCodeAcceptance();
      invalid.page = bad;
      invalid.bind();
      invalid.invalid("platform", "north", "link", 1);
    }
    for (String bad : new String[]{null, "", "%20", "123456789012345678901234567890123"}) {
      DelegatedCodeAcceptance invalid = new DelegatedCodeAcceptance();
      invalid.scene = bad;
      invalid.bind();
      invalid.invalid("platform", "north", "link", 1);
    }
    new DelegatedCodeAcceptance().denied("other", "north", "link");
    new DelegatedCodeAcceptance().denied("platform", "south", "link");
    new DelegatedCodeAcceptance().denied("platform", "north", "other");
    DelegatedCodeAcceptance live = new DelegatedCodeAcceptance();
    live.roundTrip(1);
    live.app = "second";
    live.image = new byte[]{4, 5};
    live.roundTrip(2);
    live.page = "home";
    live.scene = "12345678901234567890123456789012";
    live.image = new byte[]{7};
    live.roundTrip(3);
    live.revoke();
    expectThrows(SecurityException.class, live::generate);
    assertEquals(live.grants.reads, 6);
    verify(live.component).getWxMaServiceByAppid("first");
    verify(live.component, times(2)).getWxMaServiceByAppid("second");
    verifyNoMoreInteractions(live.component);
    for (boolean revoke : new boolean[]{true, false}) {
      DelegatedCodeAcceptance changed = new DelegatedCodeAcceptance();
      changed.during = revoke ? changed::revoke : changed::bind;
      expectThrows(SecurityException.class, changed::generate);
      assertEquals(changed.grants.writes, 1);
    }
    for (byte[] bad : new byte[][]{null, new byte[0]}) {
      DelegatedCodeAcceptance empty = new DelegatedCodeAcceptance();
      empty.image = bad;
      expectThrows(IllegalStateException.class, empty::generate);
      assertEquals(empty.grants.writes, 0);
      assertEquals(empty.calls, 1);
    }
    DelegatedCodeAcceptance failed = new DelegatedCodeAcceptance();
    failed.fail = true;
    assertSame(expectThrows(WxErrorException.class, failed::generate), failed.failure);
    assertEquals(failed.grants.writes, 0);
    assertEquals(failed.calls, 1);
  }
}
