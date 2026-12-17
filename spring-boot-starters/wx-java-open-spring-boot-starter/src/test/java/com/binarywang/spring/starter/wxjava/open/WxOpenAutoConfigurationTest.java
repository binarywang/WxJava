package com.binarywang.spring.starter.wxjava.open;

import com.binarywang.spring.starter.wxjava.open.config.WxOpenAutoConfiguration;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenConfigStorage;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.api.impl.WxOpenInMemoryConfigStorage;
import me.chanjar.weixin.open.api.impl.WxOpenMessageRouter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 微信开放平台单账号自动装配测试.
 */
public class WxOpenAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxOpenAutoConfiguration.class));

  @Test
  public void testDefaultMemoryAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.open.app-id=open_app_123",
        "wx.open.secret=open_secret_123",
        "wx.open.token=open_token",
        "wx.open.aes-key=open_aes_key"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxOpenConfigStorage.class);
        assertThat(context).hasSingleBean(WxOpenService.class);
        assertThat(context).hasSingleBean(WxOpenComponentService.class);
        assertThat(context).hasSingleBean(WxOpenMessageRouter.class);
        WxOpenConfigStorage config = context.getBean(WxOpenConfigStorage.class);
        assertThat(config.getComponentAppId()).isEqualTo("open_app_123");
        assertThat(context.getBean(WxOpenService.class).getWxOpenConfigStorage()).isSameAs(config);
      });
  }

  @Test
  public void testBackOffWhenCustomConfigProvided() {
    WxOpenInMemoryConfigStorage customConfig = new WxOpenInMemoryConfigStorage();
    customConfig.setComponentAppId("custom_open_app");
    this.contextRunner
      .withBean(WxOpenConfigStorage.class, () -> customConfig)
      .withPropertyValues("wx.open.app-id=open_app_123")
      .run(context -> {
        assertThat(context).hasSingleBean(WxOpenConfigStorage.class);
        assertThat(context.getBean(WxOpenConfigStorage.class)).isSameAs(customConfig);
        assertThat(context.getBean(WxOpenService.class).getWxOpenConfigStorage().getComponentAppId())
          .isEqualTo("custom_open_app");
      });
  }
}
