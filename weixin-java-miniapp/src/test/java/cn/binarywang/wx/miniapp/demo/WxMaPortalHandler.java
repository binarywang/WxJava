package cn.binarywang.wx.miniapp.demo;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaMessage;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import cn.binarywang.wx.miniapp.message.WxMaMessageRouter;
import cn.binarywang.wx.miniapp.message.WxMaOutMessage;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.test.DemoHttpHandler;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@AllArgsConstructor
public class WxMaPortalHandler implements DemoHttpHandler {

  private WxMaConfig config;
  private WxMaService service;
  private WxMaMessageRouter messageRouter;

  @Override
  public void service(Map<String, String> params, InputStream body, PrintWriter writer) throws IOException {

    String signature = params.get("signature");
    String nonce = params.get("nonce");
    String timestamp = params.get("timestamp");

    if (!this.service.checkSignature(timestamp, nonce, signature)) {
      // 消息签名不正确，说明不是公众平台发过来的消息
      writer.println("非法请求");
      return;
    }

    String echoStr = params.get("echostr");
    if (StringUtils.isNotBlank(echoStr)) {
      // 说明是一个仅仅用来验证的请求，回显echostr
      writer.println(echoStr);
      return;
    }

    String encryptType = params.get("encrypt_type");
    final boolean isJson = Objects.equals(this.config.getMsgDataFormat(), WxMaConstants.MsgDataFormat.JSON);
    if (StringUtils.isBlank(encryptType)) {
      // 明文传输的消息
      WxMaMessage inMessage;
      if (isJson) {
        inMessage = WxMaMessage.fromJson(IOUtils.toString(body, StandardCharsets.UTF_8));
      } else {//xml
        inMessage = WxMaMessage.fromXml(body);
      }

      final WxMaOutMessage outMessage = this.messageRouter.route(inMessage);
      if (outMessage != null) {
        if (isJson) {
          writer.write(outMessage.toJson());
        } else {
          writer.write(outMessage.toXml());
        }
        return;
      }

      writer.write("success");
      return;
    }

    if ("aes".equals(encryptType)) {
      // 是aes加密的消息
      String msgSignature = params.get("msg_signature");
      WxMaMessage inMessage;
      if (isJson) {
        inMessage = WxMaMessage.fromEncryptedJson(body, this.config);
      } else {//xml
        inMessage = WxMaMessage.fromEncryptedXml(body, this.config, timestamp, nonce, msgSignature);
      }

      final WxMaOutMessage outMessage = this.messageRouter.route(inMessage);
      if (outMessage != null) {
        if (isJson) {
          writer.write(outMessage.toEncryptedJson(this.config));
        } else {
          writer.write(outMessage.toEncryptedXml(this.config));
        }
        return;
      }
      writer.write("success");
      return;
    }

    writer.println("不可识别的加密类型");
  }
}
