package com.binarywang.spring.starter.wxjava.miniapp;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import com.binarywang.spring.starter.wxjava.miniapp.config.WxMaAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 小程序单账号自动装配测试.
 */
public class WxMaAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxMaAutoConfiguration.class));

  @Test
  public void testDefaultMemoryAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.miniapp.appid=ma_app_123",
        "wx.miniapp.secret=ma_secret_123"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxMaConfig.class);
        assertThat(context).hasSingleBean(WxMaService.class);
        WxMaConfig config = context.getBean(WxMaConfig.class);
        assertThat(config.getAppid()).isEqualTo("ma_app_123");
        assertThat(config.getSecret()).isEqualTo("ma_secret_123");
        assertThat(context.getBean(WxMaService.class).getWxMaConfig()).isSameAs(config);
      });
  }

  @Test
  public void testBackOffWhenCustomConfigProvided() {
    WxMaDefaultConfigImpl customConfig = new WxMaDefaultConfigImpl();
    customConfig.setAppid("custom_ma_app");
    this.contextRunner
      .withBean(WxMaConfig.class, () -> customConfig)
      .withPropertyValues("wx.miniapp.appid=ma_app_123")
      .run(context -> {
        assertThat(context).hasSingleBean(WxMaConfig.class);
        assertThat(context.getBean(WxMaConfig.class)).isSameAs(customConfig);
        assertThat(context.getBean(WxMaService.class).getWxMaConfig().getAppid()).isEqualTo("custom_ma_app");
      });
  }
}
