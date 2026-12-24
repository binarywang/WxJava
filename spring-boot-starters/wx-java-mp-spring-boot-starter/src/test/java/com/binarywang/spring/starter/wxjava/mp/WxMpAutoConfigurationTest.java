package com.binarywang.spring.starter.wxjava.mp;

import com.binarywang.spring.starter.wxjava.mp.config.WxMpAutoConfiguration;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 公众号单账号自动装配测试.
 */
public class WxMpAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxMpAutoConfiguration.class));

  @Test
  public void testDefaultMemoryAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.mp.app-id=mp_app_123",
        "wx.mp.secret=mp_secret_123",
        "wx.mp.token=mp_token"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxMpConfigStorage.class);
        assertThat(context).hasSingleBean(WxMpService.class);
        WxMpConfigStorage config = context.getBean(WxMpConfigStorage.class);
        assertThat(config.getAppId()).isEqualTo("mp_app_123");
        assertThat(config.getSecret()).isEqualTo("mp_secret_123");
        assertThat(context.getBean(WxMpService.class).getWxMpConfigStorage()).isSameAs(config);
      });
  }

  @Test
  public void testBackOffWhenCustomConfigProvided() {
    WxMpDefaultConfigImpl customConfig = new WxMpDefaultConfigImpl();
    customConfig.setAppId("custom_mp_app");
    this.contextRunner
      .withBean(WxMpConfigStorage.class, () -> customConfig)
      .withPropertyValues("wx.mp.app-id=mp_app_123")
      .run(context -> {
        assertThat(context).hasSingleBean(WxMpConfigStorage.class);
        assertThat(context.getBean(WxMpConfigStorage.class)).isSameAs(customConfig);
        assertThat(context.getBean(WxMpService.class).getWxMpConfigStorage().getAppId()).isEqualTo("custom_mp_app");
      });
  }
}
