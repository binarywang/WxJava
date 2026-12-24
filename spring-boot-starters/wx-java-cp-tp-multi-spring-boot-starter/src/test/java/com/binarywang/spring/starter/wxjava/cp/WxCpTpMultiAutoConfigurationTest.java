package com.binarywang.spring.starter.wxjava.cp;

import com.binarywang.spring.starter.wxjava.cp.autoconfigure.WxCpTpMultiAutoConfiguration;
import com.binarywang.spring.starter.wxjava.cp.service.WxCpTpMultiServices;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 企业微信第三方多账号自动装配测试.
 */
public class WxCpTpMultiAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxCpTpMultiAutoConfiguration.class));

  @Test
  public void testMultiTenantAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.cp.tp.corps.corp1.corp-id=cptp1",
        "wx.cp.tp.corps.corp1.suite-id=suite1",
        "wx.cp.tp.corps.corp1.suite-secret=sec1",
        "wx.cp.tp.corps.corp2.corp-id=cptp2",
        "wx.cp.tp.corps.corp2.suite-id=suite2",
        "wx.cp.tp.corps.corp2.suite-secret=sec2"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxCpTpMultiServices.class);
        WxCpTpMultiServices services = context.getBean(WxCpTpMultiServices.class);
        WxCpTpService s1 = services.getWxCpTpService("corp1");
        WxCpTpService s2 = services.getWxCpTpService("corp2");
        assertThat(s1).isNotNull();
        assertThat(s2).isNotNull();
        assertThat(s1.getWxCpTpConfigStorage().getCorpId()).isEqualTo("cptp1");
        assertThat(s1.getWxCpTpConfigStorage().getSuiteId()).isEqualTo("suite1");
        assertThat(s2.getWxCpTpConfigStorage().getCorpId()).isEqualTo("cptp2");
        assertThat(services.getWxCpTpService("missing")).isNull();

        services.removeWxCpTpService("corp1");
        assertThat(services.getWxCpTpService("corp1")).isNull();
      });
  }
}
