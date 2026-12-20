package com.binarywang.spring.starter.wxjava.store;

import com.binarywang.spring.starter.wxjava.store.autoconfigure.WxStoreMultiAutoConfiguration;
import com.binarywang.spring.starter.wxjava.store.service.WxStoreMultiServices;
import com.binarywang.wxjava.store.api.WxStoreService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 微信小店多账号自动装配测试.
 */
public class WxStoreMultiAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxStoreMultiAutoConfiguration.class));

  @Test
  public void testMultiTenantAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.store.apps.app1.app-id=st1",
        "wx.store.apps.app1.secret=sec1",
        "wx.store.apps.app2.app-id=st2",
        "wx.store.apps.app2.secret=sec2"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxStoreMultiServices.class);
        WxStoreMultiServices services = context.getBean(WxStoreMultiServices.class);
        WxStoreService s1 = services.getWxStoreService("app1");
        WxStoreService s2 = services.getWxStoreService("app2");
        assertThat(s1).isNotNull();
        assertThat(s2).isNotNull();
        assertThat(s1.getConfig().getAppid()).isEqualTo("st1");
        assertThat(s2.getConfig().getAppid()).isEqualTo("st2");
        assertThat(services.getWxStoreService("missing")).isNull();

        services.removeWxStoreService("app1");
        assertThat(services.getWxStoreService("app1")).isNull();
      });
  }
}
