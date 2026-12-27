package me.chanjar.weixin.cp.demo;

import me.chanjar.weixin.common.test.DemoHttpHandler;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import me.chanjar.weixin.cp.bean.message.WxCpXmlOutMessage;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import me.chanjar.weixin.cp.message.WxCpMessageRouter;
import me.chanjar.weixin.cp.util.crypto.WxCpCryptUtil;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Map;

/**
 * The type Wx cp endpoint handler.
 *
 * @author Daniel Qian
 */
public class WxCpEndpointHandler implements DemoHttpHandler {
  /**
   * The Wx cp config storage.
   */
  protected WxCpConfigStorage wxCpConfigStorage;
  /**
   * The Wx cp service.
   */
  protected WxCpService wxCpService;
  /**
   * The Wx cp message router.
   */
  protected WxCpMessageRouter wxCpMessageRouter;

  /**
   * Instantiates a new Wx cp endpoint handler.
   *
   * @param wxCpConfigStorage the wx cp config storage
   * @param wxCpService       the wx cp service
   * @param wxCpMessageRouter the wx cp message router
   */
  public WxCpEndpointHandler(WxCpConfigStorage wxCpConfigStorage, WxCpService wxCpService,
                             WxCpMessageRouter wxCpMessageRouter) {
    this.wxCpConfigStorage = wxCpConfigStorage;
    this.wxCpService = wxCpService;
    this.wxCpMessageRouter = wxCpMessageRouter;
  }

  @Override
  public void service(Map<String, String> params, InputStream body, PrintWriter writer) throws IOException {

    String msgSignature = params.get("msg_signature");
    String nonce = params.get("nonce");
    String timestamp = params.get("timestamp");
    String echostr = params.get("echostr");

    if (StringUtils.isNotBlank(echostr)) {
      if (!this.wxCpService.checkSignature(msgSignature, timestamp, nonce, echostr)) {
        // 消息签名不正确，说明不是公众平台发过来的消息
        writer.println("非法请求");
        return;
      }
      WxCpCryptUtil cryptUtil = new WxCpCryptUtil(this.wxCpConfigStorage);
      String plainText = cryptUtil.decrypt(echostr);
      // 说明是一个仅仅用来验证的请求，回显echostr
      writer.println(plainText);
      return;
    }

    WxCpXmlMessage inMessage = WxCpXmlMessage
      .fromEncryptedXml(body, this.wxCpConfigStorage, timestamp, nonce, msgSignature);
    WxCpXmlOutMessage outMessage = this.wxCpMessageRouter.route(inMessage);
    if (outMessage != null) {
      writer.write(outMessage.toEncryptedXml(this.wxCpConfigStorage));
    }
  }
}
