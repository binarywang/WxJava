package me.chanjar.weixin.open.test;

import com.google.inject.Binder;
import com.google.inject.Module;
import com.thoughtworks.xstream.XStream;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.test.MockWeixinServer;
import me.chanjar.weixin.common.util.xml.XStreamInitializer;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.api.WxOpenMpService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.api.impl.WxOpenServiceImpl;
import me.chanjar.weixin.open.bean.WxOpenAuthorizerAccessToken;
import me.chanjar.weixin.open.bean.WxOpenComponentAccessToken;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;

public class ApiTestModule implements Module {
  private final Logger log = LoggerFactory.getLogger(this.getClass());
  private static final String TEST_CONFIG_XML = "test-config.xml";

  @Override
  public void configure(Binder binder) {
    try {
      TestConfigStorage config;
      WxOpenService service;

      if (MockWeixinServer.isLiveMode()) {
        try (InputStream inputStream = ClassLoader.getSystemResourceAsStream(TEST_CONFIG_XML)) {
          if (inputStream == null) {
            throw new WxRuntimeException("测试配置文件【" + TEST_CONFIG_XML + "】未找到，请参照test-config-sample.xml文件生成");
          }
          config = this.fromXml(TestConfigStorage.class, inputStream);
        }
        service = new WxOpenServiceImpl();
      } else {
        MockWeixinServer mockServer = startMockServer();
        config = createMockConfig();
        service = new WxOpenServiceImpl() {
          private CloseableHttpClient redirectingClient;

          @Override
          public CloseableHttpClient getRequestHttpClient() {
            if (this.redirectingClient == null) {
              CloseableHttpClient delegate = super.getRequestHttpClient();
              if (delegate != null) {
                this.redirectingClient = MockWeixinServer.createRedirectingApacheClient(delegate, mockServer);
              }
            }
            return this.redirectingClient != null ? this.redirectingClient : super.getRequestHttpClient();
          }
        };
      }

      service.setWxOpenConfigStorage(config);

      binder.bind(TestConfigStorage.class).toInstance(config);
      binder.bind(WxOpenService.class).toInstance(service);
      binder.bind(WxOpenComponentService.class).toInstance(service.getWxOpenComponentService());

      if (config.getTestMpAppId() != null && !config.getTestMpAppId().isEmpty()) {
        //如果配置了测试公众号,则构建公众号服务依赖
        binder.bind(WxOpenMpService.class).toInstance(service.getWxOpenComponentService().getWxMpServiceByAppid(config.getTestMpAppId()));
      } else {
        log.warn("建议参照参照 test-config-sample.xml 配置测试公众号");
      }

      if (config.getTestMaAppId() != null && !config.getTestMaAppId().isEmpty()) {
        //如果配置了测试小程序,则构建小程序服务依赖
        binder.bind(WxOpenMaService.class).toInstance(service.getWxOpenComponentService().getWxMaServiceByAppid(config.getTestMaAppId()));
      } else {
        log.warn("建议参照参照 test-config-sample.xml 配置测试小程序");
      }

    } catch (IOException e) {
      this.log.error(e.getMessage(), e);
      throw new WxRuntimeException("初始化开放平台测试模块失败", e);
    }
  }

  private static MockWeixinServer startMockServer() throws IOException {
    MockWeixinServer mockServer = new MockWeixinServer().start();
    Runtime.getRuntime().addShutdownHook(new Thread(mockServer::close));
    mockServer.stubJson("/sns/oauth2/component/access_token",
      "{\"access_token\":\"mock_oauth_access_token\",\"expires_in\":7200,\"refresh_token\":\"mock_refresh_token\",\"openid\":\"mock_openid\",\"scope\":\"snsapi_userinfo\"}");
    return mockServer;
  }

  private static TestConfigStorage createMockConfig() {
    TestConfigStorage config = new TestConfigStorage();
    config.setWxOpenInfo("mock_component_appid", "mock_component_secret", "mock_component_token", "mock_component_aes_key");
    config.setComponentVerifyTicket("mock_component_verify_ticket");
    config.updateComponentAccessToken(
      WxOpenComponentAccessToken.fromJson("{\"component_access_token\":\"mock_component_access_token\",\"expires_in\":7200}")
    );
    config.setTestMpAppId("mock_mp_appid");
    config.setTestMaAppId("mock_ma_appid");
    WxOpenAuthorizerAccessToken mpToken = WxOpenAuthorizerAccessToken.fromJson(
      "{\"authorizer_access_token\":\"mock_mp_authorizer_token\",\"expires_in\":7200}");
    config.updateAuthorizerAccessToken("mock_mp_appid", mpToken);
    config.setAuthorizerRefreshToken("mock_mp_appid", "mock_mp_refresh_token");
    WxOpenAuthorizerAccessToken maToken = WxOpenAuthorizerAccessToken.fromJson(
      "{\"authorizer_access_token\":\"mock_ma_authorizer_token\",\"expires_in\":7200}");
    config.updateAuthorizerAccessToken("mock_ma_appid", maToken);
    config.setAuthorizerRefreshToken("mock_ma_appid", "mock_ma_refresh_token");
    return config;
  }

  @SuppressWarnings("unchecked")
  private <T> T fromXml(Class<T> clazz, InputStream is) {
    XStream xstream = XStreamInitializer.getInstance();
    xstream.alias("xml", clazz);
    xstream.processAnnotations(clazz);
    return (T) xstream.fromXML(is);
  }

}
