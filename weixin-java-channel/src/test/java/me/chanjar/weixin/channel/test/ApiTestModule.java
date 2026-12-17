package me.chanjar.weixin.channel.test;

import com.google.inject.Binder;
import com.google.inject.Module;
import java.io.IOException;
import java.io.InputStream;
import me.chanjar.weixin.channel.api.WxChannelService;
import me.chanjar.weixin.channel.api.impl.WxChannelServiceImpl;
import me.chanjar.weixin.channel.util.XmlUtils;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.test.MockWeixinServer;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 测试模块
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
public class ApiTestModule implements Module {

  private final Logger log = LoggerFactory.getLogger(this.getClass());
  private static final String TEST_CONFIG_XML = "test-config.xml";
  private static volatile MockWeixinServer sharedMockServer;

  @Override
  public void configure(Binder binder) {
    try {
      TestConfig config;
      WxChannelService service;

      if (MockWeixinServer.isLiveMode()) {
        try (InputStream inputStream = ClassLoader.getSystemResourceAsStream(TEST_CONFIG_XML)) {
          if (inputStream == null) {
            throw new WxRuntimeException(
              "测试配置文件【" + TEST_CONFIG_XML + "】未找到，请参照test-config-sample.xml文件生成");
          }
          config = this.fromXml(TestConfig.class, inputStream);
        }
        service = new WxChannelServiceImpl();
      } else {
        MockWeixinServer mockServer = getOrStartMockServer();
        config = createMockConfig(mockServer.getBaseUrl());
        service = new WxChannelServiceImpl() {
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

      service.setConfig(config);

      binder.bind(TestConfig.class).toInstance(config);
      binder.bind(WxChannelService.class).toInstance(service);
    } catch (IOException e) {
      this.log.error(e.getMessage(), e);
      throw new WxRuntimeException("初始化视频号小店测试模块失败", e);
    }
  }

  private static synchronized MockWeixinServer getOrStartMockServer() throws IOException {
    if (sharedMockServer != null) {
      return sharedMockServer;
    }
    MockWeixinServer mockServer = new MockWeixinServer().start();
    Runtime.getRuntime().addShutdownHook(new Thread(mockServer::close));

    mockServer.stubJson("/channels/ec/basics/info/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"info\":{\"nickname\":\"MockShop\",\"headimg_url\":\"https://localhost/head.png\",\"subject_type\":\"企业\",\"status\":\"opening\",\"username\":\"mock_user\"}}");
    mockServer.stubJson("/shop/ec/basics/img/upload",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"pic_file\":{\"media_id\":\"mock_media_id\",\"img_url\":\"https://localhost/mock.png\",\"pay_media_id\":\"mock_pay_media_id\"}}");
    mockServer.stubJson("/shop/ec/basics/qualification/upload",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"file_id\":\"mock_file_id\"}}");
    mockServer.stubBytes("/channels/ec/basics/media/get", "image/png",
      new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A});
    mockServer.stubJson("/shop/ec/brand/all",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"brands\":[{\"brand_id\":\"10001\",\"ch_name\":\"MockBrand\",\"en_name\":\"MockBrand\"}],\"continue_flag\":false}");
    mockServer.stubJson("/shop/ec/category/all",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"cats\":[],\"cats_v2\":[{\"cat_and_qua\":[{\"cat\":{\"cat_id\":\"7231\",\"name\":\"瑜伽服上衣\"}}]}]}");
    mockServer.stubJson("/channels/ec/category/availablesoncategories/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"cat_list\":[{\"cat_id\":\"1001\",\"name\":\"MockCat1\"}],\"cat_list_v2\":[{\"cat_id\":\"2001\",\"name\":\"MockCat2\"}]}");
    mockServer.stubJson("/channels/finderlive/get_finder_live_leads_data",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"item\":[{\"component_type\":0,\"leads_count\":1}]}");
    String leadUserDataJson = "{\"errcode\":0,\"errmsg\":\"ok\",\"user_data\":[\"{\\\"leads_data\\\":\\\"[]\\\"}\"]}";
    mockServer.stubJson("/channels/leads/get_leads_info_by_component_id", leadUserDataJson);
    mockServer.stubJson("/channels/leads/get_leads_info_by_request_id", leadUserDataJson);
    sharedMockServer = mockServer;
    return mockServer;
  }

  private static TestConfig createMockConfig(String baseUrl) {
    TestConfig config = new TestConfig();
    config.setAppid("mock_channel_appid");
    config.setSecret("mock_channel_secret");
    config.setToken("mock_channel_token");
    config.setAesKey("mock_channel_aes_key");
    config.setApiHostUrl(baseUrl);
    return config;
  }

  private <T> T fromXml(Class<T> clazz, InputStream is) {
    return XmlUtils.decode(is, clazz);
  }

}
