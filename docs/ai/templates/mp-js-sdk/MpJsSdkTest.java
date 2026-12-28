package example.wxjava;

import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MpJsSdkTest {
  private static final String URL = "https://Example.org:443/view?b=%23&a=+&b=2";

  private static MockMvc endpoint(WxMpService mp) {
    when(mp.getWxMpConfigStorage().getAppId()).thenReturn("app");
    MpJsSdkService.Hosts hosts = appId -> "app".equals(appId) ? "example.org" : null;
    return MockMvcBuilders.standaloneSetup(new MpJsSdkController(new MpJsSdkService(mp, hosts))).build();
  }

  private static ResultActions sign(MockMvc mvc, String url) throws Exception {
    return mvc.perform(post("/wechat/mp/js-sdk").contentType(MediaType.APPLICATION_JSON)
        .content("{\"pageUrl\":\"" + url + "\"}"));
  }

  @Test
  public void preservesQueryAndOnlyReturnsBrowserFields() throws Exception {
    WxMpService mp = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    MockMvc mvc = endpoint(mp);
    WxJsapiSignature result = new WxJsapiSignature();
    result.setAppId("app");
    result.setUrl(URL);
    result.setTimestamp(1700000000L);
    result.setNonceStr("nonce");
    result.setSignature("mock");
    when(mp.createJsapiSignature(URL)).thenReturn(result);
    String page = URL + "#section#two";
    sign(mvc, page).andExpect(status().isOk())
        .andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(content().string("{\"appId\":\"app\",\"nonceStr\":\"nonce\",\"timestamp\":1700000000,\"signature\":\"mock\"}"));
    verify(mp).createJsapiSignature(page.substring(0, page.indexOf('#')));
  }

  @Test
  public void refusesOtherHostsPortsAndAccountsBeforeSigning() throws Exception {
    WxMpService mp = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    MockMvc mvc = endpoint(mp);
    for (String url : new String[]{"http://example.org", "https://example.org.invalid/", "https://user@example.org",
        "https://example.org:", "https://example.org:8443", "https://example.org/%zz", "/relative"}) {
      sign(mvc, url).andExpect(status().isBadRequest());
    }
    when(mp.getWxMpConfigStorage().getAppId()).thenReturn("other");
    sign(mvc, URL).andExpect(status().isBadRequest());
    verify(mp, never()).createJsapiSignature(anyString());
  }

  @Test
  public void rejectsMismatchedResultsAndDoesNotExposeErrors() throws Exception {
    WxMpService mp = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    MockMvc mvc = endpoint(mp);
    WxJsapiSignature result = new WxJsapiSignature();
    result.setAppId("other");
    result.setUrl(URL);
    result.setTimestamp(1700000000L);
    result.setNonceStr("nonce");
    result.setSignature("mock");
    when(mp.createJsapiSignature(URL)).thenReturn(result, result, null).thenThrow(new WxErrorException("private"));
    sign(mvc, URL).andExpect(status().isBadGateway()).andExpect(content().string(""));
    result.setAppId("app");
    result.setUrl(URL + "&extra");
    sign(mvc, URL).andExpect(status().isBadGateway()).andExpect(content().string(""));
    sign(mvc, URL).andExpect(status().isBadGateway()).andExpect(content().string(""));
    sign(mvc, URL).andExpect(status().isBadGateway()).andExpect(content().string(""));
    verify(mp, times(4)).createJsapiSignature(URL);
  }
}
