package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaUserServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Arrays;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.User.GET_PHONE_NUMBER_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class IdentityAcceptance {
  private final SdkCalls sdk = new SdkCalls();
  private final Bindings accounts = new Bindings();
  private final WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
  private final WxErrorException failure = new WxErrorException("mock");
  private int exchanges;
  private int requests;
  private String expectedCode;
  private String expectedOpenId;
  private String response;
  private String expireDuringRequest;

  private IdentityAcceptance() throws WxErrorException {
    when(wx.getUserService()).thenReturn(sdk.observe(new WxMaUserServiceImpl(wx)));
    when(wx.jsCode2SessionInfo(any())).thenAnswer(call -> {
      exchanges++;
      String code = call.getArgument(0);
      if ("error".equals(code)) {
        throw failure;
      }
      if ("missing".equals(code)) {
        return null;
      }
      WxMaJscode2SessionResult identity = new WxMaJscode2SessionResult();
      identity.setOpenid("empty".equals(code) ? " " : "user-" + code);
      return identity;
    });
    when(wx.post(eq(GET_PHONE_NUMBER_URL), anyString())).thenAnswer(call -> {
      requests++;
      JsonObject body = new Gson().fromJson((String) call.getArgument(1), JsonObject.class);
      assertEquals(body.get("code").getAsString(), expectedCode);
      assertEquals(body.get("openid").getAsString(), expectedOpenId);
      if (expireDuringRequest != null) {
        accounts.expire(expireDuringRequest);
      }
      if (response == null) {
        throw failure;
      }
      return response;
    });
  }

  private void useApp(String app) {
    when(wx.getWxMaConfig().getAppid()).thenReturn(app);
  }

  private String login(String code) throws Exception {
    int before = exchanges;
    int issued = accounts.issued();
    String token = IdentityAdapter.login(wx, accounts, code);
    assertEquals(exchanges, before + 1);
    assertEquals(accounts.issued(), issued + 1);
    assertEquals(accounts.openId(token, "north"), "user-" + code);
    return token;
  }

  private static String phone(String country, String number) {
    JsonObject data = new JsonObject();
    data.addProperty("countryCode", country);
    data.addProperty("purePhoneNumber", number);
    data.addProperty("phoneNumber", "+" + country + number);
    JsonObject body = new JsonObject();
    body.add("phone_info", data);
    return body.toString();
  }

  private void bind(String token, String result, boolean write, boolean accepted) throws Exception {
    expectedCode = "grant-" + requests;
    expectedOpenId = accounts.openId(token, "north");
    response = result;
    int before = requests;
    int attempts = accounts.attempts();
    int logins = exchanges;
    if (result == null) {
      assertSame(expectThrows(WxErrorException.class,
          () -> IdentityAdapter.bind(wx, accounts, token, expectedCode)), sdk.failure());
    } else {
      assertEquals(IdentityAdapter.bind(wx, accounts, token, expectedCode), accepted);
    }
    assertEquals(requests, before + 1);
    assertEquals(accounts.attempts(), attempts + (write ? 1 : 0));
    assertEquals(exchanges, logins);
  }

  private void rejectBeforeExchange(String token) throws Exception {
    int before = exchanges;
    for (String invalid : new String[]{null, "", "  "}) {
      useApp(invalid);
      expectThrows(IllegalArgumentException.class, () -> IdentityAdapter.login(wx, accounts, "unused"));
      assertFalse(IdentityAdapter.bind(wx, accounts, token, "unused"));
      useApp("north");
      expectThrows(IllegalArgumentException.class, () -> IdentityAdapter.login(wx, accounts, invalid));
      assertFalse(IdentityAdapter.bind(wx, accounts, token, invalid));
      assertFalse(IdentityAdapter.bind(wx, accounts, invalid, "unused"));
    }
    assertFalse(IdentityAdapter.bind(wx, accounts, "expired", "unused"));
    useApp("south");
    assertFalse(IdentityAdapter.bind(wx, accounts, token, "unused"));
    useApp("north");
    assertEquals(exchanges, before);
    assertEquals(requests, 0);
    assertEquals(accounts.attempts(), 0);
  }

  private void run() throws Exception {
    useApp("north");
    String first = login("a");
    String second = login("b");
    rejectBeforeExchange(first);
    for (String invalid : new String[]{"empty", "missing"}) {
      expectThrows(IllegalArgumentException.class, () -> IdentityAdapter.login(wx, accounts, invalid));
    }
    assertSame(expectThrows(WxErrorException.class, () -> IdentityAdapter.login(wx, accounts, "error")), failure);
    assertEquals(exchanges, 5);
    assertEquals(accounts.issued(), 2);
    for (String invalid : new String[]{"{}", phone(null, "001"), phone("86", null), phone("", "001"),
        phone("86", ""), phone("+86", "001"), phone("86", "00A"), phone("86", "００１")}) {
      bind(first, invalid, false, false);
    }
    bind(first, null, false, false);
    String valid = phone("86", "00000000001");
    bind(first, valid, true, true);
    bind(first, valid, true, true);
    bind(second, valid, true, false);
    assertNull(accounts.phone(second));
    bind(first, phone("86", "00000000002"), true, false);
    assertEquals(accounts.phone(first), Arrays.asList("86", "00000000001"));
    bind(second, phone("44", "00000000001"), true, true);
    assertEquals(accounts.phone(second), Arrays.asList("44", "00000000001"));
    expireDuringRequest = second;
    bind(second, phone("44", "00000000001"), true, false);
    assertNull(accounts.openId(second, "north"));
    assertEquals(accounts.issued(), 1);
  }

  public static void main(String[] args) throws Exception {
    new IdentityAcceptance().run();
  }
}
