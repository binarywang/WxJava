package example;

import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class PageSignAcceptance {
  private static final String URL = "https://example.org/view?b=%23&a=+&b=%2f&empty=";
  private final WxMpService mp = mock(WxMpService.class);
  private final WxJsapiSignature result = new WxJsapiSignature();

  private PageSignAcceptance(String app, String url) throws WxErrorException {
    WxMpConfigStorage config = mock(WxMpConfigStorage.class);
    when(config.getAppId()).thenReturn(app);
    when(mp.getWxMpConfigStorage()).thenReturn(config);
    result.setAppId(app);
    result.setUrl(url);
    result.setTimestamp(1700000001L);
    result.setNonceStr("nonce");
    result.setSignature("sample");
    when(mp.createJsapiSignature(url)).thenReturn(result);
  }

  private void verifyCalls(String url) throws WxErrorException {
    verify(mp, atLeastOnce()).getWxMpConfigStorage();
    if (url != null) {
      verify(mp).createJsapiSignature(url);
    }
    verifyNoMoreInteractions(mp);
  }

  private static void deny(String app, String page) throws WxErrorException {
    PageSignAcceptance test = new PageSignAcceptance(app, URL);
    assertNull(PageSignAdapter.sign(test.mp, page));
    verify(test.mp, atLeast(0)).getWxMpConfigStorage();
    verifyNoMoreInteractions(test.mp);
  }

  private static void accept(String app, String url, String fragment) throws WxErrorException {
    PageSignAcceptance test = new PageSignAcceptance(app, url);
    PageConfig page = PageSignAdapter.sign(test.mp, url + fragment);
    test.verifyCalls(url);
    assertNotNull(page);
    assertEquals(page.appId, app);
    assertEquals(page.timestamp, test.result.getTimestamp());
    assertEquals(page.nonceStr, test.result.getNonceStr());
    assertEquals(page.signature, test.result.getSignature());
  }

  private static void invalid(java.util.function.Consumer<WxJsapiSignature> change) throws WxErrorException {
    PageSignAcceptance test = new PageSignAcceptance("north", URL);
    change.accept(test.result);
    assertNull(PageSignAdapter.sign(test.mp, URL));
    test.verifyCalls(URL);
  }

  public static void main(String[] args) throws Exception {
    accept("north", URL, "#section#next");
    accept("north", "HTTPS://EXAMPLE.org:443/a/../b?x=1", "#bad %");
    accept("south", "https://shop.example.org", "");
    accept("north", "https://example.org/?", "#");
    for (String url : new String[]{null, "", " ", "/view", "//example.org/", "https://example.org/%",
        "http://example.org", "https://shop.example.org", "https://example.org.invalid",
        "https://example.org:", "https://example.org:0443", "https://example.org:8080",
        "https://name@example.org", "https://example.org@other.org", "https://example.org./"}) {
      deny("north", url);
    }
    for (String app : new String[]{null, "", "unknown", "south"}) {
      deny(app, URL);
    }
    invalid(r -> r.setAppId("south"));
    invalid(r -> r.setUrl(URL + "&more"));
    invalid(r -> r.setTimestamp(0));
    for (String blank : new String[]{null, "", "  "}) {
      invalid(r -> r.setNonceStr(blank));
      invalid(r -> r.setSignature(blank));
    }
    PageSignAcceptance missing = new PageSignAcceptance("north", URL);
    when(missing.mp.createJsapiSignature(URL)).thenReturn(null);
    assertNull(PageSignAdapter.sign(missing.mp, URL));
    missing.verifyCalls(URL);
    PageSignAcceptance failed = new PageSignAcceptance("north", URL);
    WxErrorException error = new WxErrorException("mock");
    when(failed.mp.createJsapiSignature(URL)).thenThrow(error);
    assertSame(expectThrows(WxErrorException.class, () -> PageSignAdapter.sign(failed.mp, URL)), error);
    failed.verifyCalls(URL);
  }
}
