package cn.binarywang.wx.miniapp.config.impl;

import lombok.SneakyThrows;
import me.chanjar.weixin.common.test.MockRedisSupport;
import me.chanjar.weixin.common.test.MockWeixinServer;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.TransportMode;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * @author yqx
 * created on  2020/5/3
 */
public class WxMaRedissonConfigImplTest {

  WxMaDefaultConfigImpl wxMaConfig;
  private RedissonClient redisson;

  @BeforeMethod
  public void setUp() {
    if (MockWeixinServer.isLiveMode()) {
      Config config = new Config();
      config.useSingleServer().setAddress("redis://127.0.0.1:6379")
        .setDatabase(0);
      config.setTransportMode(TransportMode.NIO);
      redisson = Redisson.create(config);
    } else {
      redisson = MockRedisSupport.mockRedissonClient();
    }
    wxMaConfig = new WxMaRedissonConfigImpl(redisson);
    wxMaConfig.setAppid("appid12345678");
    int ttl = MockWeixinServer.isLiveMode() ? 5 : 4;
    wxMaConfig.updateAccessToken("accessToken", ttl);
    wxMaConfig.updateJsapiTicket("jsapiTicket", ttl);
    wxMaConfig.updateCardApiTicket("cardApiTicket", ttl);
  }

  @AfterMethod(alwaysRun = true)
  public void tearDown() {
    if (redisson != null) {
      redisson.shutdown();
    }
  }

  @SneakyThrows
  @Test
  public void testGetAccessToken() {
    String accessToken = wxMaConfig.getAccessToken();
    Assert.assertEquals(accessToken, "accessToken");
    Assert.assertFalse(wxMaConfig.isAccessTokenExpired());
    Thread.sleep(MockWeixinServer.isLiveMode() ? 6000 : 2200);
    Assert.assertTrue(wxMaConfig.isAccessTokenExpired());
  }

  @SneakyThrows
  @Test
  public void testGetJsapiTicket() {
    String jsapiTicket = wxMaConfig.getJsapiTicket();
    Assert.assertEquals(jsapiTicket, "jsapiTicket");
    Assert.assertFalse(wxMaConfig.isJsapiTicketExpired());
    Thread.sleep(MockWeixinServer.isLiveMode() ? 6000 : 2200);
    Assert.assertTrue(wxMaConfig.isJsapiTicketExpired());
  }

  @SneakyThrows
  @Test
  public void testGetCardApiTicket() {
    String cardApiTicket = wxMaConfig.getCardApiTicket();
    Assert.assertEquals(cardApiTicket, "cardApiTicket");
    Assert.assertFalse(wxMaConfig.isCardApiTicketExpired());
    Thread.sleep(MockWeixinServer.isLiveMode() ? 6000 : 2200);
    Assert.assertTrue(wxMaConfig.isCardApiTicketExpired());
  }

  @Test
  public void testIsAccessTokenExpired() {
    Assert.assertFalse(wxMaConfig.isAccessTokenExpired());
    wxMaConfig.expireAccessToken();
    Assert.assertTrue(wxMaConfig.isAccessTokenExpired());
  }
}
