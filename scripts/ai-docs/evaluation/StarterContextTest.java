package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceHttpClientImpl;
import example.wxjava.MiniappLoginController;
import example.wxjava.MpMessageController;
import example.wxjava.MpMessageService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceHttpClientImpl;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.testng.Assert.*;

public class StarterContextTest {
  @Configuration
  public static class BusinessComponents {
    @Bean
    public MpMessageService.Inbox inbox() {
      return mock(MpMessageService.Inbox.class);
    }
  }

  @Test
  public void loadExportedConfigurationWithRealStarters() {
    SpringApplication app = new SpringApplication(ShopApplication.class, BusinessComponents.class);
    app.setWebApplicationType(WebApplicationType.NONE);
    try (ConfigurableApplicationContext context = app.run("--spring.profiles.active=wxjava",
        "--WX_MA_APP_ID=mock-miniapp", "--WX_MA_SECRET=mock-only", "--WX_MP_APP_ID=mock-mp",
        "--WX_MP_SECRET=mock-only", "--WX_MP_TOKEN=mock-only")) {
      WxMaService ma = context.getBean(WxMaService.class);
      WxMpService mp = context.getBean(WxMpService.class);
      assertTrue(ma instanceof WxMaServiceHttpClientImpl);
      assertTrue(mp instanceof WxMpServiceHttpClientImpl);
      assertEquals(ma.getWxMaConfig().getAppid(), "mock-miniapp");
      assertEquals(mp.getWxMpConfigStorage().getAppId(), "mock-mp");
      assertNotNull(context.getBean(MiniappLoginController.class));
      assertNotNull(context.getBean(MpMessageController.class));
    }
  }
}
