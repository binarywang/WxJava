package com.binarywang.spring.starter.wxjava.miniapp;

import cn.binarywang.wx.miniapp.api.WxMaService;
import com.binarywang.spring.starter.wxjava.miniapp.autoconfigure.WxMaMultiAutoConfiguration;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 小程序多账号自动装配测试.
 */
public class WxMaMultiAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxMaMultiAutoConfiguration.class));

  @Test
  public void testMultiTenantAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.ma.apps.app1.app-id=ma1",
        "wx.ma.apps.app1.app-secret=sec1",
        "wx.ma.apps.app2.app-id=ma2",
        "wx.ma.apps.app2.app-secret=sec2"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxMaMultiServices.class);
        WxMaMultiServices services = context.getBean(WxMaMultiServices.class);
        WxMaService s1 = services.getWxMaService("app1");
        WxMaService s2 = services.getWxMaService("app2");
        assertThat(s1).isNotNull();
        assertThat(s2).isNotNull();
        assertThat(s1.getWxMaConfig().getAppid()).isEqualTo("ma1");
        assertThat(s2.getWxMaConfig().getAppid()).isEqualTo("ma2");
        assertThat(services.getWxMaService("missing")).isNull();

        services.removeWxMaService("app1");
        assertThat(services.getWxMaService("app1")).isNull();
      });
  }
}
