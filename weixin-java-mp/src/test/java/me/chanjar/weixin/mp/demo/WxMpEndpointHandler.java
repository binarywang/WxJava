package me.chanjar.weixin.mp.demo;

import me.chanjar.weixin.common.test.DemoHttpHandler;
import me.chanjar.weixin.mp.api.WxMpMessageRouter;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Map;

/**
 * @author Daniel Qian
 */
public class WxMpEndpointHandler implements DemoHttpHandler {

  protected WxMpConfigStorage wxMpConfigStorage;
  protected WxMpService wxMpService;
  protected WxMpMessageRouter wxMpMessageRouter;

  public WxMpEndpointHandler(WxMpConfigStorage wxMpConfigStorage, WxMpService wxMpService,
                             WxMpMessageRouter wxMpMessageRouter) {
    this.wxMpConfigStorage = wxMpConfigStorage;
    this.wxMpService = wxMpService;
    this.wxMpMessageRouter = wxMpMessageRouter;
  }

  @Override
  public void service(Map<String, String> params, InputStream body, PrintWriter writer) throws IOException {

    String signature = params.get("signature");
    String nonce = params.get("nonce");
    String timestamp = params.get("timestamp");

    if (!this.wxMpService.checkSignature(timestamp, nonce, signature)) {
      // 消息签名不正确，说明不是公众平台发过来的消息
      writer.println("非法请求");
      return;
    }

    String echostr = params.get("echostr");
    if (StringUtils.isNotBlank(echostr)) {
      // 说明是一个仅仅用来验证的请求，回显echostr
      writer.println(echostr);
      return;
    }

    String encryptType = StringUtils.isBlank(params.get("encrypt_type")) ?
      "raw" :
      params.get("encrypt_type");

    if ("raw".equals(encryptType)) {
      // 明文传输的消息
      WxMpXmlMessage inMessage = WxMpXmlMessage.fromXml(body);
      WxMpXmlOutMessage outMessage = this.wxMpMessageRouter.route(inMessage);
      if (outMessage != null) {
        writer.write(outMessage.toXml());
      }
      return;
    }

    if ("aes".equals(encryptType)) {
      // 是aes加密的消息
      String msgSignature = params.get("msg_signature");
      WxMpXmlMessage inMessage = WxMpXmlMessage.fromEncryptedXml(body, this.wxMpConfigStorage, timestamp, nonce, msgSignature);
      WxMpXmlOutMessage outMessage = this.wxMpMessageRouter.route(inMessage);
      writer.write(outMessage.toEncryptedXml(this.wxMpConfigStorage));
      return;
    }

    writer.println("不可识别的加密类型");
    return;
  }
}
