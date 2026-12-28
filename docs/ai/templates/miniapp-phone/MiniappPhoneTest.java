package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MiniappPhoneTest {
  private static final String URL = "/wechat/miniapp/phone";
  private static final String REQUEST = "{\"phoneCode\":\"phone-ticket\",\"openId\":\"ignored\"}";

  private static MockMvc endpoint(WxMaService wx, MiniappPhoneService.Phones phones) {
    when(wx.getWxMaConfig().getAppid()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(new MiniappPhoneController(new MiniappPhoneService(wx, phones))).build();
  }

  private static WxMaPhoneNumberInfo phone(String country, String number) {
    WxMaPhoneNumberInfo info = new WxMaPhoneNumberInfo();
    info.setCountryCode(country);
    info.setPurePhoneNumber(number);
    return info;
  }

  @Test
  public void useCurrentBindingAndReturnNoNumber() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    MiniappPhoneService.Phones phones = mock(MiniappPhoneService.Phones.class);
    MockMvc mvc = endpoint(wx, phones);
    String openId = "bound";
    when(phones.openId("user", "app")).thenReturn(openId);
    WxMaPhoneNumberInfo info = phone("86", "00000000000");
    info.setPhoneNumber("+8600000000000");
    when(wx.getUserService().getPhoneNumber("phone-ticket", openId)).thenReturn(info);
    when(phones.bind("user", "app", openId, "86", "00000000000")).thenReturn(true);
    mvc.perform(post(URL).principal(() -> "user").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
        .andExpect(status().isNoContent()).andExpect(content().string(""));
    verify(wx.getUserService()).getPhoneNumber("phone-ticket", openId);
    verify(phones).bind("user", "app", openId, "86", "00000000000");
    when(wx.getUserService().getPhoneNumber("other-ticket", openId)).thenReturn(info);
    when(phones.bind("user", "app", openId, "86", "00000000000")).thenReturn(false);
    mvc.perform(post(URL).principal(() -> "user").contentType(MediaType.APPLICATION_JSON)
        .content("{\"phoneCode\":\"other-ticket\"}")).andExpect(status().isConflict());
  }

  @Test
  public void rejectMalformedNumbersBeforeBinding() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    MiniappPhoneService.Phones phones = mock(MiniappPhoneService.Phones.class);
    MockMvc mvc = endpoint(wx, phones);
    when(phones.openId("user", "app")).thenReturn("bound");
    for (WxMaPhoneNumberInfo invalid : new WxMaPhoneNumberInfo[]{null, phone(null, "001"), phone("86", null),
        phone("", "001"), phone("86", ""), phone("+86", "001"), phone("86", "00A"), phone("86", " 001"),
        phone("86", "００１")}) {
      when(wx.getUserService().getPhoneNumber("phone-ticket", "bound")).thenReturn(invalid);
      mvc.perform(post(URL).principal(() -> "user").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
          .andExpect(status().isConflict()).andExpect(content().string(""));
    }
    verify(phones, never()).bind(any(), any(), any(), any(), any());
  }

  @Test
  public void requireLoginAndStopOnExpiredCode() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    MiniappPhoneService.Phones phones = mock(MiniappPhoneService.Phones.class);
    MockMvc mvc = endpoint(wx, phones);
    mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(REQUEST)).andExpect(status().isUnauthorized());
    mvc.perform(post(URL).principal(() -> "other").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
        .andExpect(status().isConflict());
    verify(wx, never()).getUserService();
    when(phones.openId("user", "app")).thenReturn("bound");
    when(wx.getUserService().getPhoneNumber("phone-ticket", "bound")).thenThrow(new WxErrorException("mock"));
    mvc.perform(post(URL).principal(() -> "user").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
        .andExpect(status().isBadRequest()).andExpect(content().string(""));
    verify(phones, never()).bind(anyString(), anyString(), anyString(), anyString(), anyString());
  }
}
