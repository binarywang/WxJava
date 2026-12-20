package com.binarywang.spring.starter.wxjava.qidian;

import com.binarywang.spring.starter.wxjava.qidian.config.WxQidianAutoConfiguration;
import me.chanjar.weixin.qidian.api.WxQidianService;
import me.chanjar.weixin.qidian.config.WxQidianConfigStorage;
import me.chanjar.weixin.qidian.config.impl.WxQidianDefaultConfigImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 腾讯企点自动装配测试.
 */
public class WxQidianAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxQidianAutoConfiguration.class));

  @Test
  public void testDefaultMemoryAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.qidian.app-id=qd_app_123",
        "wx.qidian.secret=qd_secret_123"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxQidianConfigStorage.class);
        assertThat(context).hasSingleBean(WxQidianService.class);
        WxQidianConfigStorage config = context.getBean(WxQidianConfigStorage.class);
        assertThat(config.getAppId()).isEqualTo("qd_app_123");
        assertThat(config.getSecret()).isEqualTo("qd_secret_123");
        assertThat(context.getBean(WxQidianService.class).getWxMpConfigStorage()).isSameAs(config);
      });
  }

  @Test
  public void testBackOffWhenCustomConfigProvided() {
    WxQidianDefaultConfigImpl customConfig = new WxQidianDefaultConfigImpl();
    customConfig.setAppId("custom_qd_app");
    this.contextRunner
      .withBean(WxQidianConfigStorage.class, () -> customConfig)
      .withPropertyValues("wx.qidian.app-id=qd_app_123")
      .run(context -> {
        assertThat(context).hasSingleBean(WxQidianConfigStorage.class);
        assertThat(context.getBean(WxQidianConfigStorage.class)).isSameAs(customConfig);
        assertThat(context.getBean(WxQidianService.class).getWxMpConfigStorage().getAppId()).isEqualTo("custom_qd_app");
      });
  }
}
