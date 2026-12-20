package com.binarywang.spring.starter.wxjava.store;

import com.binarywang.spring.starter.wxjava.store.config.WxStoreAutoConfiguration;
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.config.WxStoreConfig;
import com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 微信小店单账号自动装配测试.
 */
public class WxStoreAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxStoreAutoConfiguration.class));

  @Test
  public void testDefaultMemoryAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.store.appid=st_app_123",
        "wx.store.secret=st_secret_123"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxStoreConfig.class);
        assertThat(context).hasSingleBean(WxStoreService.class);
        WxStoreConfig config = context.getBean(WxStoreConfig.class);
        assertThat(config.getAppid()).isEqualTo("st_app_123");
        assertThat(config.getSecret()).isEqualTo("st_secret_123");
        assertThat(context.getBean(WxStoreService.class).getConfig()).isSameAs(config);
      });
  }

  @Test
  public void testBackOffWhenCustomConfigProvided() {
    WxStoreDefaultConfigImpl customConfig = new WxStoreDefaultConfigImpl();
    customConfig.setAppid("custom_st_app");
    this.contextRunner
      .withBean(WxStoreConfig.class, () -> customConfig)
      .withPropertyValues("wx.store.appid=st_app_123")
      .run(context -> {
        assertThat(context).hasSingleBean(WxStoreConfig.class);
        assertThat(context.getBean(WxStoreConfig.class)).isSameAs(customConfig);
        assertThat(context.getBean(WxStoreService.class).getConfig().getAppid()).isEqualTo("custom_st_app");
      });
  }
}
