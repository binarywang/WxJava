package me.chanjar.weixin.mp.demo;

import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.test.DemoHttpHandler;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.result.WxMpUser;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Map;

public class WxMpOAuth2Handler implements DemoHttpHandler {

  protected WxMpService wxMpService;

  public WxMpOAuth2Handler(WxMpService wxMpService) {
    this.wxMpService = wxMpService;
  }

  @Override
  public void service(Map<String, String> params, InputStream body, PrintWriter writer) throws IOException {

    String code = params.get("code");
    try {
      writer.println("<h1>code</h1>");
      writer.println(code);

      WxOAuth2AccessToken oAuth2AccessToken = this.wxMpService.getOAuth2Service().getAccessToken(code);
      writer.println("<h1>access token</h1>");
      writer.println(oAuth2AccessToken.toString());

      WxOAuth2UserInfo wxMpUser = this.wxMpService.getOAuth2Service().getUserInfo(oAuth2AccessToken, null);
      writer.println("<h1>user info</h1>");
      writer.println(wxMpUser.toString());

      oAuth2AccessToken = this.wxMpService.getOAuth2Service().refreshAccessToken(oAuth2AccessToken.getRefreshToken());
      writer.println("<h1>after refresh</h1>");
      writer.println(oAuth2AccessToken.toString());

    } catch (WxErrorException e) {
      throw new IOException("OAuth2 请求失败", e);
    }
  }
}
