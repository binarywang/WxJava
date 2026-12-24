package com.binarywang.spring.starter.wxjava.pay;

import com.binarywang.spring.starter.wxjava.pay.config.WxPayAutoConfiguration;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 微信支付单账号自动装配测试.
 */
public class WxPayAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(WxPayAutoConfiguration.class));

  @Test
  public void testDefaultAutoConfiguration() {
    this.contextRunner
      .withPropertyValues(
        "wx.pay.app-id=wx_pay_123",
        "wx.pay.mch-id=1900000109",
        "wx.pay.mch-key=0123456789abcdef0123456789abcdef",
        "wx.pay.notify-url=https://localhost/pay/notify"
      )
      .run(context -> {
        assertThat(context).hasSingleBean(WxPayService.class);
        WxPayService service = context.getBean(WxPayService.class);
        assertThat(service.getConfig().getAppId()).isEqualTo("wx_pay_123");
        assertThat(service.getConfig().getMchId()).isEqualTo("1900000109");
        assertThat(service.getConfig().getNotifyUrl()).isEqualTo("https://localhost/pay/notify");
      });
  }

  @Test
  public void testDisabledByPropertyAndCustomBeanBackOff() {
    this.contextRunner
      .withPropertyValues("wx.pay.enabled=false")
      .run(context -> assertThat(context).doesNotHaveBean(WxPayService.class));

    WxPayService customService = new WxPayServiceImpl();
    this.contextRunner
      .withBean(WxPayService.class, () -> customService)
      .withPropertyValues("wx.pay.app-id=wx_pay_123")
      .run(context -> {
        assertThat(context).hasSingleBean(WxPayService.class);
        assertThat(context.getBean(WxPayService.class)).isSameAs(customService);
      });
  }
}
