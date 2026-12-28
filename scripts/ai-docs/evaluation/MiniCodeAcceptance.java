package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaQrcodeServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxaCodeUnlimit;
import cn.binarywang.wx.miniapp.executor.QrcodeBytesRequestExecutor;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;

import java.util.Arrays;
import java.util.List;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Qrcode.GET_WXACODE_UNLIMIT_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class MiniCodeAcceptance {
  private final WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
  private final CodeStore store = new CodeStore();
  private final WxErrorException failure = new WxErrorException("mock");
  private CodeStore.Link target;
  private List<String> key;
  private byte[] response;
  private boolean fail;
  private int requests;

  private MiniCodeAcceptance() throws WxErrorException {
    when(wx.getQrcodeService()).thenReturn(new WxMaQrcodeServiceImpl(wx));
    when(wx.getRequestHttp().getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(wx.execute(any(), anyString(), any())).thenAnswer(call -> {
      requests++;
      assertEquals(store.lastRead, key);
      assertTrue(call.getArgument(0) instanceof QrcodeBytesRequestExecutor);
      assertEquals((String) call.getArgument(1), GET_WXACODE_UNLIMIT_URL);
      WxaCodeUnlimit request = call.getArgument(2);
      JsonObject json = new Gson().fromJson(request.toJson(), JsonObject.class);
      assertEquals(json.get("scene").getAsString(), target.scene);
      assertEquals(json.get("page").getAsString(), target.page);
      assertTrue(json.get("check_path").getAsBoolean());
      assertEquals(json.get("env_version").getAsString(), "release");
      assertEquals(json.get("width").getAsInt(), 430);
      assertTrue(json.get("auto_color").getAsBoolean());
      assertFalse(json.get("is_hyaline").getAsBoolean());
      assertNull(request.getLineColor());
      if (fail) {
        throw failure;
      }
      return response;
    });
  }

  private void select(String app, String page, String scene) {
    when(wx.getWxMaConfig().getAppid()).thenReturn(app);
    target = new CodeStore.Link(page, scene);
    store.links.put(Arrays.asList("user", app, "link"), target);
    key = Arrays.asList(app, "release", page, scene);
  }

  private byte[] generate() throws WxErrorException {
    return MiniCodeAdapter.generate(wx, store, "user", "link");
  }

  private void success(String app, String page, String scene) throws WxErrorException {
    select(app, page, scene);
    store.images.put(Arrays.asList(app, "trial", page, scene), new byte[]{99});
    int before = requests;
    int checks = store.checks;
    int reads = store.reads;
    int writes = store.writes;
    byte[] expected = new byte[]{0, (byte) (before + 1), -1};
    response = expected.clone();
    assertEquals(generate(), expected);
    assertEquals(store.images.get(key), expected);
    response = null;
    assertEquals(generate(), expected);
    assertEquals(store.checks, checks + 2);
    assertEquals(store.reads, reads + 2);
    assertEquals(store.writes, writes + 1);
    assertEquals(requests, before + 1);
    assertNull(MiniCodeAdapter.generate(wx, store, "other", "link"));
    assertNull(MiniCodeAdapter.generate(wx, store, "user", "other"));
    store.links.remove(Arrays.asList("user", app, "link"));
    assertNull(generate());
    assertEquals(store.checks, checks + 5);
    assertEquals(store.reads, reads + 2);
    assertEquals(store.writes, writes + 1);
    assertEquals(requests, before + 1);
  }

  private void run() throws Exception {
    for (String blank : new String[]{null, "", "  "}) {
      select(blank, "home", "a");
      assertThrows(IllegalArgumentException.class, this::generate);
      select("app", "home", "a");
      assertThrows(IllegalArgumentException.class, () -> MiniCodeAdapter.generate(wx, store, blank, "link"));
      assertThrows(IllegalArgumentException.class, () -> MiniCodeAdapter.generate(wx, store, "user", blank));
    }
    assertEquals(store.checks, 0);
    for (String scene : new String[]{null, "", " ", "中文", "a+b", "%20", "123456789012345678901234567890123"}) {
      select("app", "pages/item", scene);
      assertThrows(IllegalArgumentException.class, this::generate);
    }
    for (String page : new String[]{null, "", " ", "/home", "home/", "a//b", "a/../b", "home?a=1", "home#f"}) {
      select("app", page, "A");
      assertThrows(IllegalArgumentException.class, this::generate);
    }
    assertEquals(store.reads + store.writes + requests, 0);
    select("north", "home", "cached");
    store.links.put(Arrays.asList("staff", "north", "shared"), target);
    store.images.put(key, new byte[]{42});
    assertEquals(MiniCodeAdapter.generate(wx, store, "staff", "shared"), new byte[]{42});
    assertEquals(store.writes + requests, 0);
    success("north", "pages/item_1/detail-A", "X");
    success("north", "pages/item_1/detail-A", "Ab_0123456789012345678901234567-");
    success("north", "home", "X");
    success("south", "home", "X");
    select("south", "home", "retry");
    int writes = store.writes;
    int before = requests;
    assertThrows(IllegalStateException.class, this::generate);
    response = new byte[0];
    assertThrows(IllegalStateException.class, this::generate);
    fail = true;
    assertSame(expectThrows(WxErrorException.class, this::generate), failure);
    assertEquals(requests, before + 3);
    assertEquals(store.writes, writes);
    assertFalse(store.images.containsKey(key));
    fail = false;
    success("south", "home", "retry");
  }

  public static void main(String[] args) throws Exception {
    new MiniCodeAcceptance().run();
  }
}
