package me.chanjar.weixin.cp.demo;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.test.DemoHttpHandler;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Map;

/**
 * The type Wx cp o auth 2 handler.
 */
public class WxCpOAuth2Handler implements DemoHttpHandler {

  /**
   * The Wx cp service.
   */
  protected WxCpService wxCpService;

  /**
   * Instantiates a new Wx cp o auth 2 handler.
   *
   * @param wxCpService the wx cp service
   */
  public WxCpOAuth2Handler(WxCpService wxCpService) {
    this.wxCpService = wxCpService;
  }

  @Override
  public void service(Map<String, String> params, InputStream body, PrintWriter writer) throws IOException {

    String code = params.get("code");
    try {
      writer.println("<h1>code</h1>");
      writer.println(code);

      WxCpOauth2UserInfo res = this.wxCpService.getOauth2Service().getUserInfo(code);
      writer.println("<h1>result</h1>");
      writer.println(res);
    } catch (WxErrorException e) {
      throw new IOException("OAuth2 请求失败", e);
    }
  }
}
