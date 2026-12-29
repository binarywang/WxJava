package example.wxjava;

import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.util.http.apache.ApacheHttpClientBuilder;
import me.chanjar.weixin.common.util.http.apache.ApacheSimpleGetRequestExecutor;
import me.chanjar.weixin.common.util.http.apache.Utf8ResponseHandler;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
import org.apache.http.HttpHost;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class HttpProxyTest {
  @Test
  public void installsBeforeClientCreationAndRoutesTheRequest() throws Exception {
    String host = "Proxy-1.example.org";
    int port = 8080;
    WxMpDefaultConfigImpl config = spy(new WxMpDefaultConfigImpl());
    config.setAppId("mock-account");
    config.setSecret("mock-secret");
    config.setHttpProxyUsername("mock-user");
    config.setHttpProxyPassword("mock-password");
    ApacheHttpClientBuilder builder = mock(ApacheHttpClientBuilder.class, RETURNS_SELF);
    CloseableHttpClient client = mock(CloseableHttpClient.class);
    when(builder.build()).thenReturn(client);
    config.setApacheHttpClientBuilder(builder);
    WxMpServiceImpl mp = new WxMpServiceImpl();
    try {
      HttpProxyService.install(mp, config, "  " + host + "  ", port);
      verify(config).setHttpProxyHost(host);
      verify(config).setHttpProxyPort(port);
      verify(builder).httpProxyHost(host);
      verify(builder).httpProxyPort(port);
      verify(builder).httpProxyUsername("mock-user");
      verify(builder).httpProxyPassword("mock-password");
      verify(builder).build();
      assertSame(mp.getWxMpConfigStorage(), config);
      assertEquals(config.getSecret(), "mock-secret");
      assertSame(config.getApacheHttpClientBuilder(), builder);
      assertSame(mp.getRequestHttpClient(), client);
      verifyNoInteractions(client);
      when(client.execute(any(HttpGet.class), eq(Utf8ResponseHandler.INSTANCE))).thenReturn("{}");
      new ApacheSimpleGetRequestExecutor(mp.getRequestHttp()).execute("https://example.org/demo", null, WxType.MP);
      ArgumentCaptor<HttpGet> request = ArgumentCaptor.forClass(HttpGet.class);
      verify(client).execute(request.capture(), eq(Utf8ResponseHandler.INSTANCE));
      HttpHost proxy = request.getValue().getConfig().getProxy();
      assertEquals(proxy.getHostName(), host);
      assertEquals(proxy.getPort(), port);
    } finally {
      WxMpConfigStorageHolder.remove();
    }
  }

  @Test
  public void validatesEverythingBeforeMutatingConfiguration() {
    WxMpService mp = mock(WxMpService.class);
    WxMpDefaultConfigImpl config = mock(WxMpDefaultConfigImpl.class);
    when(config.getAppId()).thenReturn("mock-account");
    String label = new String(new char[63]).replace((char) 0, 'a');
    String longest = label + "." + label + "." + label + "." + label.substring(2);
    for (String bad : new String[]{null, "", "  ", ".a", "a..b", "a.", "-a", "a-.b", "a b", "a_b",
        "http://proxy", "user@proxy", "proxy:8080", "proxy/path", label + "a", longest + "b"}) {
      assertThrows(IllegalArgumentException.class, () -> HttpProxyService.install(mp, config, bad, 8080));
    }
    for (Integer port : new Integer[]{null, -1, 0, 65536}) {
      assertThrows(IllegalArgumentException.class, () -> HttpProxyService.install(mp, config, "proxy", port));
    }
    assertThrows(IllegalArgumentException.class, () -> HttpProxyService.install(null, config, "proxy", 80));
    assertThrows(IllegalArgumentException.class, () -> HttpProxyService.install(mp, null, "proxy", 80));
    for (String missing : new String[]{null, "", "  "}) {
      when(config.getAppId()).thenReturn(missing);
      assertThrows(IllegalArgumentException.class, () -> HttpProxyService.install(mp, config, "proxy", 80));
    }
    verify(config, never()).setHttpProxyHost(any());
    verify(config, never()).setHttpProxyPort(anyInt());
    verifyNoInteractions(mp);
  }

  @Test
  public void acceptsBoundaryPortsAndPropagatesInitializationFailure() {
    for (int port : new int[]{1, 65535}) {
      WxMpService mp = mock(WxMpService.class);
      WxMpDefaultConfigImpl config = spy(new WxMpDefaultConfigImpl());
      config.setAppId("mock-account");
      doThrow(IllegalStateException.class).when(mp).setWxMpConfigStorage(config);
      assertThrows(IllegalStateException.class, () -> HttpProxyService.install(mp, config, "127.0.0.1", port));
      verify(config).setHttpProxyHost("127.0.0.1");
      verify(config).setHttpProxyPort(port);
      verify(mp).setWxMpConfigStorage(config);
      verifyNoMoreInteractions(mp);
    }
  }
}
