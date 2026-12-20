package com.binarywang.spring.starter.wxjava.mp;

import com.binarywang.spring.starter.wxjava.mp.autoconfigure.WxMpMultiAutoConfiguration;
import com.binarywang.spring.starter.wxjava.mp.service.WxMpMultiServices;
import me.chanjar.weixin.mp.api.WxMpService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 公众号多账号自动装配测试.
 */
public class WxMpMultiAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxMpMultiAutoConfiguration.class));

  @Test
  public void testMultiTenantAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.mp.apps.app1.app-id=mp1",
        "wx.mp.apps.app1.app-secret=sec1",
        "wx.mp.apps.app2.app-id=mp2",
        "wx.mp.apps.app2.app-secret=sec2"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxMpMultiServices.class);
        WxMpMultiServices services = context.getBean(WxMpMultiServices.class);
        WxMpService s1 = services.getWxMpService("app1");
        WxMpService s2 = services.getWxMpService("app2");
        assertThat(s1).isNotNull();
        assertThat(s2).isNotNull();
        assertThat(s1.getWxMpConfigStorage().getAppId()).isEqualTo("mp1");
        assertThat(s2.getWxMpConfigStorage().getAppId()).isEqualTo("mp2");
        assertThat(services.getWxMpService("missing")).isNull();

        services.removeWxMpService("app1");
        assertThat(services.getWxMpService("app1")).isNull();
      });
  }
}
