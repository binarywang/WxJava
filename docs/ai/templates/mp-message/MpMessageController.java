package example.wxjava;

import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
public class MpMessageController {
  private final MpMessageService messages;

  public MpMessageController(MpMessageService messages) {
    this.messages = messages;
  }

  @GetMapping("/wechat/mp/message")
  public ResponseEntity<String> verify(@RequestParam("timestamp") String timestamp, @RequestParam("nonce") String nonce,
                                       @RequestParam("signature") String signature, @RequestParam("echostr") String echo) {
    if (!messages.valid(timestamp, nonce, signature)) {
      return ResponseEntity.status(403).build();
    }
    return ResponseEntity.ok().contentType(new MediaType("text", "plain", StandardCharsets.UTF_8)).body(echo);
  }

  @PostMapping("/wechat/mp/message")
  public ResponseEntity<String> reply(@RequestParam("timestamp") String timestamp, @RequestParam("nonce") String nonce,
      @RequestParam(value = "signature", required = false) String signature,
      @RequestParam(value = "encrypt_type", required = false) String type,
      @RequestParam(value = "msg_signature", required = false) String msgSignature,
      @RequestBody byte[] raw) {
    if (raw.length > 1024 * 1024) {
      return ResponseEntity.status(413).build();
    }
    WxMpConfigStorage encryption = messages.encryptionConfig();
    WxMpXmlMessage in;
    String xml = new String(raw, StandardCharsets.UTF_8);
    if (encryption != null) {
      if (!"aes".equals(type) || !messages.timely(timestamp, nonce, msgSignature)) {
        return ResponseEntity.status(403).build();
      }
      try {
        in = WxMpXmlMessage.fromEncryptedXml(xml, encryption, timestamp, nonce, msgSignature);
      } catch (WxRuntimeException rejected) {
        return ResponseEntity.status(403).build();
      }
    } else {
      if (msgSignature != null || (type != null && !"raw".equals(type))) {
        return ResponseEntity.badRequest().build();
      }
      if (!messages.valid(timestamp, nonce, signature)) {
        return ResponseEntity.status(403).build();
      }
      in = WxMpXmlMessage.fromXml(xml);
    }
    String reply = messages.reply(in, encryption);
    if (reply == null) {
      return ResponseEntity.badRequest().build();
    }
    MediaType mime = new MediaType("text", "success".equals(reply) ? "plain" : "xml", StandardCharsets.UTF_8);
    return ResponseEntity.ok().contentType(mime).body(reply);
  }
}
