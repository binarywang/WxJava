package com.binarywang.spring.starter.wxjava.channel;

import com.binarywang.spring.starter.wxjava.channel.config.WxChannelAutoConfiguration;
import me.chanjar.weixin.channel.api.WxChannelService;
import me.chanjar.weixin.channel.config.WxChannelConfig;
import me.chanjar.weixin.channel.config.impl.WxChannelDefaultConfigImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 视频号小店单账号自动装配测试.
 */
public class WxChannelAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxChannelAutoConfiguration.class));

  @Test
  public void testDefaultMemoryAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.channel.appid=ch_app_123",
        "wx.channel.secret=ch_secret_123",
        "wx.channel.token=ch_token",
        "wx.channel.aes-key=ch_aes_key"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxChannelConfig.class);
        assertThat(context).hasSingleBean(WxChannelService.class);
        WxChannelConfig config = context.getBean(WxChannelConfig.class);
        assertThat(config.getAppid()).isEqualTo("ch_app_123");
        assertThat(config.getSecret()).isEqualTo("ch_secret_123");
        assertThat(context.getBean(WxChannelService.class).getConfig()).isSameAs(config);
      });
  }

  @Test
  public void testBackOffWhenCustomConfigProvided() {
    WxChannelDefaultConfigImpl customConfig = new WxChannelDefaultConfigImpl();
    customConfig.setAppid("custom_ch_app");
    this.contextRunner
      .withBean(WxChannelConfig.class, () -> customConfig)
      .withPropertyValues("wx.channel.appid=ch_app_123")
      .run(context -> {
        assertThat(context).hasSingleBean(WxChannelConfig.class);
        assertThat(context.getBean(WxChannelConfig.class)).isSameAs(customConfig);
        assertThat(context.getBean(WxChannelService.class).getConfig().getAppid()).isEqualTo("custom_ch_app");
      });
  }
}
