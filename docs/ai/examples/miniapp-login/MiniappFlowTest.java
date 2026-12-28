import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class MiniappFlowTest {
  @Test
  public void loginAndBind() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaUserService users = mock(WxMaUserService.class);
    when(service.getUserService()).thenReturn(users);
    WxMaJscode2SessionResult first = new WxMaJscode2SessionResult();
    first.setOpenid("user-a");
    WxMaJscode2SessionResult second = new WxMaJscode2SessionResult();
    second.setOpenid("user-b");
    when(users.getSessionInfo(anyString())).thenReturn(first, first, second, new WxMaJscode2SessionResult());
    WxMaPhoneNumberInfo phone = new WxMaPhoneNumberInfo();
    phone.setCountryCode("86");
    phone.setPurePhoneNumber("00000000000");
    when(users.getPhoneNumber("grant-a", "user-a")).thenReturn(phone);
    when(users.getPhoneNumber("confirm", "user-a")).thenReturn(phone);
    when(users.getPhoneNumber("grant-b", "user-b")).thenReturn(phone);
    WxMaPhoneNumberInfo otherPhone = new WxMaPhoneNumberInfo();
    otherPhone.setCountryCode("44");
    otherPhone.setPurePhoneNumber(phone.getPurePhoneNumber());
    when(users.getPhoneNumber("replace", "user-a")).thenReturn(otherPhone);
    when(users.getPhoneNumber("unused-number", "user-b")).thenReturn(otherPhone);

    MiniappFlow flow = new MiniappFlow(service);
    String session = flow.login("login-a");
    String next = flow.login("login-again");
    assertNotEquals(session, next);
    assertEquals(flow.account(session), flow.account(next));
    flow.bind(session, "grant-a");
    flow.bind(next, "confirm");
    expectThrows(IllegalStateException.class, () -> flow.bind(next, "replace"));
    String other = flow.login("login-b");
    assertNotEquals(flow.account(session), flow.account(other));
    expectThrows(IllegalStateException.class, () -> flow.bind(other, "grant-b"));
    flow.bind(other, "unused-number");
    expectThrows(IllegalArgumentException.class, () -> flow.login("invalid"));
    expectThrows(IllegalArgumentException.class, () -> flow.bind("expired", "unused"));
    verify(users, never()).getPhoneNumber(eq("unused"), anyString());
  }

  @Test
  public void rejectMissingCredentialsAndIdentity() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaUserService users = mock(WxMaUserService.class);
    when(service.getUserService()).thenReturn(users);
    MiniappFlow flow = new MiniappFlow(service);
    for (String blank : new String[]{null, "", "  "}) {
      expectThrows(IllegalArgumentException.class, () -> flow.login(blank));
      expectThrows(IllegalArgumentException.class, () -> MiniappPhone.resolve(service, blank, "bound"));
      expectThrows(IllegalArgumentException.class, () -> MiniappPhone.resolve(service, "unused", blank));
    }
    verify(users, never()).getSessionInfo(any());
    verify(users, never()).getPhoneNumber(any(), any());
    expectThrows(IllegalArgumentException.class, () -> flow.login("missing-result"));
    WxMaJscode2SessionResult identity = new WxMaJscode2SessionResult();
    identity.setOpenid(" ");
    when(users.getSessionInfo("missing-id")).thenReturn(identity);
    expectThrows(IllegalArgumentException.class, () -> flow.login("missing-id"));
  }
}
