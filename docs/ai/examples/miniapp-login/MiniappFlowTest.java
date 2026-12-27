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
    when(users.getPhoneNumber("grant-b", "user-b")).thenReturn(phone);

    MiniappFlow flow = new MiniappFlow(service);
    String session = flow.login("login-a");
    String next = flow.login("login-again");
    assertNotEquals(session, next);
    assertEquals(flow.account(session), flow.account(next));
    flow.bind(session, "grant-a");
    String other = flow.login("login-b");
    assertNotEquals(flow.account(session), flow.account(other));
    expectThrows(IllegalStateException.class, () -> flow.bind(other, "grant-b"));
    expectThrows(IllegalArgumentException.class, () -> flow.login("invalid"));
    expectThrows(IllegalArgumentException.class, () -> flow.bind("expired", "unused"));
    verify(users, never()).getPhoneNumber(eq("unused"), anyString());
  }
}
