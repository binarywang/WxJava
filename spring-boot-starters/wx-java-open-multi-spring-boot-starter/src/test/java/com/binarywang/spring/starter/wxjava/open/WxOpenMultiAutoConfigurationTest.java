package com.binarywang.spring.starter.wxjava.open;

import com.binarywang.spring.starter.wxjava.open.autoconfigure.WxOpenMultiAutoConfiguration;
import com.binarywang.spring.starter.wxjava.open.service.WxOpenMultiServices;
import me.chanjar.weixin.open.api.WxOpenService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 微信开放平台多账号自动装配测试.
 */
public class WxOpenMultiAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxOpenMultiAutoConfiguration.class));

  @Test
  public void testMultiTenantAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.open.apps.app1.app-id=op1",
        "wx.open.apps.app1.secret=sec1",
        "wx.open.apps.app2.app-id=op2",
        "wx.open.apps.app2.secret=sec2"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxOpenMultiServices.class);
        WxOpenMultiServices services = context.getBean(WxOpenMultiServices.class);
        WxOpenService s1 = services.getWxOpenService("app1");
        WxOpenService s2 = services.getWxOpenService("app2");
        assertThat(s1).isNotNull();
        assertThat(s2).isNotNull();
        assertThat(s1.getWxOpenConfigStorage().getComponentAppId()).isEqualTo("op1");
        assertThat(s2.getWxOpenConfigStorage().getComponentAppId()).isEqualTo("op2");
        assertThat(services.getWxOpenService("missing")).isNull();

        services.removeWxOpenService("app1");
        assertThat(services.getWxOpenService("app1")).isNull();
      });
  }
}
