package com.binarywang.spring.starter.wxjava.cp;

import com.binarywang.spring.starter.wxjava.cp.autoconfigure.WxCpMultiAutoConfiguration;
import com.binarywang.spring.starter.wxjava.cp.service.WxCpMultiServices;
import me.chanjar.weixin.cp.api.WxCpService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 企业微信多账号自动装配测试.
 */
public class WxCpMultiAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxCpMultiAutoConfiguration.class));

  @Test
  public void testMultiTenantAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.cp.corps.corp1.corp-id=cp1",
        "wx.cp.corps.corp1.corp-secret=sec1",
        "wx.cp.corps.corp1.agent-id=1000001",
        "wx.cp.corps.corp2.corp-id=cp2",
        "wx.cp.corps.corp2.corp-secret=sec2",
        "wx.cp.corps.corp2.agent-id=1000002"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxCpMultiServices.class);
        WxCpMultiServices services = context.getBean(WxCpMultiServices.class);
        WxCpService s1 = services.getWxCpService("corp1");
        WxCpService s2 = services.getWxCpService("corp2");
        assertThat(s1).isNotNull();
        assertThat(s2).isNotNull();
        assertThat(s1.getWxCpConfigStorage().getCorpId()).isEqualTo("cp1");
        assertThat(s2.getWxCpConfigStorage().getCorpId()).isEqualTo("cp2");
        assertThat(services.getWxCpService("missing")).isNull();

        services.removeWxCpService("corp1");
        assertThat(services.getWxCpService("corp1")).isNull();
      });
  }
}
