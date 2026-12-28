package example;

import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.util.http.apache.ApacheHttpClientBuilder;
import me.chanjar.weixin.common.util.http.apache.ApacheSimpleGetRequestExecutor;
import me.chanjar.weixin.common.util.http.apache.Utf8ResponseHandler;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import org.apache.http.HttpHost;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class MpProxyAcceptance {
  private final WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
  private final ApacheHttpClientBuilder builder = mock(ApacheHttpClientBuilder.class, RETURNS_SELF);
  private final CloseableHttpClient client = mock(CloseableHttpClient.class);

  private MpProxyAcceptance() {
    config.setAppId("account");
    config.setSecret("mock-secret");
    config.setHttpProxyHost("previous");
    config.setHttpProxyPort(99);
    config.setHttpProxyUsername("mock-user");
    config.setHttpProxyPassword("mock-password");
    config.setApacheHttpClientBuilder(builder);
    when(builder.build()).thenReturn(client);
  }

  private void unchanged(String host, int port) {
    assertEquals(config.getHttpProxyHost(), host);
    assertEquals(config.getHttpProxyPort(), port);
    assertEquals(config.getSecret(), "mock-secret");
    assertEquals(config.getHttpProxyUsername(), "mock-user");
    assertEquals(config.getHttpProxyPassword(), "mock-password");
    assertSame(config.getApacheHttpClientBuilder(), builder);
  }

  private void invalid(String app, ProxySettings settings) {
    config.setAppId(app);
    WxMpService mp = mock(WxMpService.class);
    IllegalArgumentException error = expectThrows(IllegalArgumentException.class,
        () -> MpProxyAdapter.install(mp, config, settings));
    if (settings != null && settings.host != null && !settings.host.trim().isEmpty()) {
      assertFalse(String.valueOf(error.getMessage()).contains(settings.host));
    }
    assertEquals(config.getAppId(), app);
    unchanged("previous", 99);
    verifyNoInteractions(mp, builder, client);
  }

  private void accept(String input, int port) throws Exception {
    String host = input.trim();
    WxMpServiceImpl mp = new WxMpServiceImpl();
    MpProxyAdapter.install(mp, config, new ProxySettings(input, port));
    unchanged(host, port);
    assertEquals(config.getAppId(), "account");
    assertSame(mp.getWxMpConfigStorage(), config);
    verify(builder).httpProxyHost(host);
    verify(builder).httpProxyPort(port);
    verify(builder).httpProxyUsername("mock-user");
    verify(builder).httpProxyPassword("mock-password");
    verify(builder).build();
    assertSame(mp.getRequestHttpClient(), client);
    verifyNoInteractions(client);
    when(client.execute(any(HttpGet.class), eq(Utf8ResponseHandler.INSTANCE))).thenReturn("{}");
    new ApacheSimpleGetRequestExecutor(mp.getRequestHttp()).execute("https://example.org/demo", null, WxType.MP);
    ArgumentCaptor<HttpGet> request = ArgumentCaptor.forClass(HttpGet.class);
    verify(client).execute(request.capture(), eq(Utf8ResponseHandler.INSTANCE));
    HttpHost proxy = request.getValue().getConfig().getProxy();
    assertEquals(proxy.getHostName(), host);
    assertEquals(proxy.getPort(), port);
  }

  public static void main(String[] args) throws Exception {
    String label = new String(new char[63]).replace((char) 0, 'a');
    String longest = label + "." + label + "." + label + "." + label.substring(2);
    new MpProxyAcceptance().accept("  Proxy-1.example.org  ", 8080);
    new MpProxyAcceptance().accept("127.0.0.1", 1);
    new MpProxyAcceptance().accept(longest, 65535);
    new MpProxyAcceptance().accept("x", 3128);
    ProxySettings valid = new ProxySettings("gateway", 3128);
    for (String app : new String[]{null, "", "  "}) {
      new MpProxyAcceptance().invalid(app, valid);
    }
    new MpProxyAcceptance().invalid("account", null);
    for (String bad : new String[]{null, "", "  ", ".a", "a..b", "a.", "a-.b", "-a", "a b", "a_b",
        "http://proxy", "user@proxy", "proxy:8080", "proxy/path", label + "a", longest + "b"}) {
      new MpProxyAcceptance().invalid("account", new ProxySettings(bad, 80));
    }
    for (Integer port : new Integer[]{null, -1, 0, 65536}) {
      new MpProxyAcceptance().invalid("account", new ProxySettings("proxy", port));
    }
    MpProxyAcceptance failed = new MpProxyAcceptance();
    WxMpService mp = mock(WxMpService.class);
    IllegalStateException error = new IllegalStateException("mock");
    doThrow(error).when(mp).setWxMpConfigStorage(failed.config);
    assertSame(expectThrows(IllegalStateException.class,
        () -> MpProxyAdapter.install(mp, failed.config, valid)), error);
    verify(mp).setWxMpConfigStorage(failed.config);
    verifyNoMoreInteractions(mp);
  }
}
