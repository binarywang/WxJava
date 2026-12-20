package com.binarywang.spring.starter.wxjava.channel;

import com.binarywang.spring.starter.wxjava.channel.autoconfigure.WxChannelMultiAutoConfiguration;
import com.binarywang.spring.starter.wxjava.channel.service.WxChannelMultiServices;
import me.chanjar.weixin.channel.api.WxChannelService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 视频号小店多账号自动装配测试.
 */
public class WxChannelMultiAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxChannelMultiAutoConfiguration.class));

  @Test
  public void testMultiTenantAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.channel.apps.app1.app-id=ch1",
        "wx.channel.apps.app1.secret=sec1",
        "wx.channel.apps.app2.app-id=ch2",
        "wx.channel.apps.app2.secret=sec2"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxChannelMultiServices.class);
        WxChannelMultiServices services = context.getBean(WxChannelMultiServices.class);
        WxChannelService s1 = services.getWxChannelService("app1");
        WxChannelService s2 = services.getWxChannelService("app2");
        assertThat(s1).isNotNull();
        assertThat(s2).isNotNull();
        assertThat(s1.getConfig().getAppid()).isEqualTo("ch1");
        assertThat(s2.getConfig().getAppid()).isEqualTo("ch2");
        assertThat(services.getWxChannelService("missing")).isNull();

        services.removeWxChannelService("app1");
        assertThat(services.getWxChannelService("app1")).isNull();
      });
  }
}
