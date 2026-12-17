package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.test.MockWeixinServer;
import org.apache.http.impl.client.CloseableHttpClient;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.IOException;

/**
 * 单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on  2020-10-19
 */
public class WxOpenOAuth2ServiceImplTest {
  private MockWeixinServer mockServer;
  private WxOpenOAuth2ServiceImpl service;

  @BeforeClass
  public void init() throws IOException {
    if (MockWeixinServer.isLiveMode()) {
      this.service = new WxOpenOAuth2ServiceImpl("123", "", new WxOpenInMemoryConfigStorage());
      return;
    }
    this.mockServer = new MockWeixinServer().start();
    this.mockServer.stubJson("/sns/oauth2/access_token",
      "{\"access_token\":\"mock_access_token\",\"expires_in\":7200,\"refresh_token\":\"mock_refresh_token\",\"openid\":\"mock_openid\",\"scope\":\"snsapi_userinfo\",\"unionid\":\"mock_unionid\"}");
    this.mockServer.stubJson("/sns/oauth2/refresh_token",
      "{\"access_token\":\"mock_refreshed_token\",\"expires_in\":7200,\"refresh_token\":\"mock_refresh_token_2\",\"openid\":\"mock_openid\",\"scope\":\"snsapi_userinfo\"}");
    this.mockServer.stubJson("/sns/userinfo",
      "{\"openid\":\"mock_openid\",\"nickname\":\"MockUser\",\"sex\":1,\"province\":\"Guangdong\",\"city\":\"Shenzhen\",\"country\":\"CN\",\"headimgurl\":\"https://localhost/avatar.png\",\"privilege\":[\"PRIVILEGE1\"],\"unionid\":\"mock_unionid\"}");
    this.mockServer.stubJson("/sns/auth", "{\"errcode\":0,\"errmsg\":\"ok\"}");

    final MockWeixinServer server = this.mockServer;
    this.service = new WxOpenOAuth2ServiceImpl("123", "mock_secret", new WxOpenInMemoryConfigStorage()) {
      private CloseableHttpClient redirectingClient;

      @Override
      public CloseableHttpClient getRequestHttpClient() {
        if (this.redirectingClient == null) {
          CloseableHttpClient delegate = super.getRequestHttpClient();
          if (delegate != null) {
            this.redirectingClient = MockWeixinServer.createRedirectingApacheClient(delegate, server);
          }
        }
        return this.redirectingClient != null ? this.redirectingClient : super.getRequestHttpClient();
      }
    };
  }

  @AfterClass(alwaysRun = true)
  public void tearDown() {
    if (this.mockServer != null) {
      this.mockServer.close();
    }
  }

  @Test
  public void testBuildAuthorizationUrl() {
    String url = this.service.buildAuthorizationUrl("https://localhost/cb", "snsapi_userinfo", "state123");
    Assert.assertTrue(url.contains("appid=123"));
    Assert.assertTrue(url.contains("state=state123"));
  }

  @Test
  public void testGetAccessToken() throws WxErrorException {
    WxOAuth2AccessToken token = this.service.getAccessToken("a");
    Assert.assertEquals(token.getAccessToken(), "mock_access_token");
    Assert.assertEquals(token.getOpenId(), "mock_openid");
  }

  @Test
  public void testTestGetAccessToken() throws WxErrorException {
    WxOAuth2AccessToken token = this.service.getAccessToken("123", "mock_secret", "a");
    Assert.assertEquals(token.getAccessToken(), "mock_access_token");
  }

  @Test
  public void testRefreshAccessToken() throws WxErrorException {
    WxOAuth2AccessToken token = this.service.refreshAccessToken("mock_refresh_token");
    Assert.assertEquals(token.getAccessToken(), "mock_refreshed_token");
  }

  @Test
  public void testGetUserInfo() throws WxErrorException {
    WxOAuth2AccessToken token = new WxOAuth2AccessToken();
    token.setAccessToken("mock_access_token");
    token.setOpenId("mock_openid");
    WxOAuth2UserInfo userInfo = this.service.getUserInfo(token, "zh_CN");
    Assert.assertEquals(userInfo.getNickname(), "MockUser");
    Assert.assertEquals(userInfo.getOpenid(), "mock_openid");
  }

  @Test
  public void testValidateAccessToken() {
    WxOAuth2AccessToken token = new WxOAuth2AccessToken();
    token.setAccessToken("mock_access_token");
    token.setOpenId("mock_openid");
    Assert.assertTrue(this.service.validateAccessToken(token));
  }
}
