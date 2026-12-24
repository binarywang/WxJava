package com.binarywang.spring.starter.wxjava.cp;

import com.binarywang.spring.starter.wxjava.cp.config.WxCpAutoConfiguration;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 企业微信单账号自动装配测试.
 */
public class WxCpAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxCpAutoConfiguration.class));

  @Test
  public void testDefaultMemoryAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.cp.corp-id=cp_corp_123",
        "wx.cp.corp-secret=cp_secret_123",
        "wx.cp.agent-id=1000001"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxCpConfigStorage.class);
        assertThat(context).hasSingleBean(WxCpService.class);
        WxCpConfigStorage config = context.getBean(WxCpConfigStorage.class);
        assertThat(config.getCorpId()).isEqualTo("cp_corp_123");
        assertThat(config.getAgentId()).isEqualTo(1000001);
        assertThat(context.getBean(WxCpService.class).getWxCpConfigStorage()).isSameAs(config);
      });
  }

  @Test
  public void testBackOffWhenCustomConfigProvided() {
    WxCpDefaultConfigImpl customConfig = new WxCpDefaultConfigImpl();
    customConfig.setCorpId("custom_cp_corp");
    this.contextRunner
      .withBean(WxCpConfigStorage.class, () -> customConfig)
      .withPropertyValues("wx.cp.corp-id=cp_corp_123")
      .run(context -> {
        assertThat(context).hasSingleBean(WxCpConfigStorage.class);
        assertThat(context.getBean(WxCpConfigStorage.class)).isSameAs(customConfig);
        assertThat(context.getBean(WxCpService.class).getWxCpConfigStorage().getCorpId()).isEqualTo("custom_cp_corp");
      });
  }
}
