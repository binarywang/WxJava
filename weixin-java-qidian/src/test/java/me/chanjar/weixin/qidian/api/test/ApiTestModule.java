package me.chanjar.weixin.qidian.api.test;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.locks.ReentrantLock;

import com.google.inject.Binder;
import com.google.inject.Module;
import com.thoughtworks.xstream.XStream;

import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.test.MockWeixinServer;
import me.chanjar.weixin.common.util.xml.XStreamInitializer;
import me.chanjar.weixin.qidian.api.WxQidianService;
import me.chanjar.weixin.qidian.api.impl.WxQidianServiceHttpClientImpl;
import me.chanjar.weixin.qidian.bean.WxQidianHostConfig;
import me.chanjar.weixin.qidian.config.WxQidianConfigStorage;

@Slf4j
public class ApiTestModule implements Module {
  private static final String TEST_CONFIG_XML = "test-config.xml";

  @Override
  public void configure(Binder binder) {
    try {
      TestConfigStorage config;
      if (MockWeixinServer.isLiveMode()) {
        try (InputStream inputStream = ClassLoader.getSystemResourceAsStream(TEST_CONFIG_XML)) {
          if (inputStream == null) {
            throw new WxRuntimeException("测试配置文件【" + TEST_CONFIG_XML + "】未找到，请参照test-config-sample.xml文件生成");
          }
          config = this.fromXml(TestConfigStorage.class, inputStream);
        }
      } else {
        MockWeixinServer mockServer = startMockServer();
        config = createMockConfig(mockServer.getBaseUrl());
      }
      config.setAccessTokenLock(new ReentrantLock());
      WxQidianService mpService = new WxQidianServiceHttpClientImpl();

      mpService.setWxMpConfigStorage(config);
      mpService.addConfigStorage("another", config);

      binder.bind(WxQidianConfigStorage.class).toInstance(config);
      binder.bind(WxQidianService.class).toInstance(mpService);
    } catch (IOException e) {
      log.error(e.getMessage(), e);
      throw new WxRuntimeException("初始化测试模块失败", e);
    }
  }

  private static MockWeixinServer startMockServer() throws IOException {
    MockWeixinServer mockServer = new MockWeixinServer().start();
    Runtime.getRuntime().addShutdownHook(new Thread(mockServer::close));

    mockServer.stubJson("/cgi-bin/callback/check",
      "{\"dns\":[{\"ip\":\"127.0.0.1\",\"real_operator\":\"MOCK\"}],\"ping\":[{\"ip\":\"127.0.0.1\",\"from_operator\":\"MOCK\",\"package_loss\":\"0%\",\"time\":\"1ms\"}]}");
    mockServer.stubJson("/cgi-bin/getcallbackip",
      "{\"ip_list\":[\"127.0.0.1\",\"127.0.0.2\"]}");
    mockServer.stubHandler("/cgi-bin/shorturl", req -> {
      if (req.getBody() != null && req.getBody().contains("redirect_count=1")) {
        return MockWeixinServer.MockResponse.json(200, "{\"errcode\":40007,\"errmsg\":\"invalid redirect_count\"}");
      }
      return MockWeixinServer.MockResponse.json(200, "{\"errcode\":0,\"errmsg\":\"ok\",\"short_url\":\"https://w.url.cn/s/mock\"}");
    });
    mockServer.stubJson("/cgi-bin/call/dial/getivrlist",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"node\":[{\"ivr_id\":\"ivr_001\",\"ivr_name\":\"自动接听需求测试\"}]}");
    mockServer.stubJson("/cgi-bin/call/callData/getswitchboardlist",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"records\":[{\"switchboard\":\"4001234567\",\"createTime\":\"2026-01-01 00:00:00\",\"callinStatus\":true,\"calloutStatus\":true,\"spName\":\"MockSP\",\"cityName\":\"Beijing\"}]}}");
    mockServer.stubJson("/cgi-bin/call/dial/ivrdial",
      "{\"code\":0,\"errcode\":0,\"errmsg\":\"ok\",\"callid\":\"mock_callid_001\"}");
    return mockServer;
  }

  private static TestConfigStorage createMockConfig(String baseUrl) {
    TestConfigStorage config = new TestConfigStorage();
    config.setAppId("mock_qidian_appid");
    config.setSecret("mock_qidian_secret");
    config.setToken("mock_qidian_token");
    config.setAesKey("mock_qidian_aes_key");
    config.setOpenid("mock_openid");
    config.setKfAccount("mock_kf@mock");
    config.setQrconnectRedirectUrl("https://localhost/callback");
    config.setTemplateId("mock_template_id");
    config.setHostConfig(WxQidianHostConfig.builder()
      .apiHost(baseUrl)
      .openHost(baseUrl)
      .qidianHost(baseUrl)
      .build());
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
