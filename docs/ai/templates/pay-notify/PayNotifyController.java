package example.wxjava;

import com.github.binarywang.wxpay.exception.WxPayException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
public class PayNotifyController {
  private final PayNotifyService notifications;

  public PayNotifyController(PayNotifyService notifications) {
    this.notifications = notifications;
  }

  @PostMapping("/wechat/pay/notify")
  public ResponseEntity<Void> notify(@RequestBody byte[] body,
      @RequestHeader("Wechatpay-Timestamp") String timestamp, @RequestHeader("Wechatpay-Nonce") String nonce,
      @RequestHeader("Wechatpay-Signature") String signature, @RequestHeader("Wechatpay-Serial") String serial) {
    if (body.length > 1024 * 1024) {
      return ResponseEntity.status(413).build();
    }
    try {
      boolean accepted = notifications.accept(new String(body, StandardCharsets.UTF_8), timestamp, nonce, signature, serial);
      return accepted ? ResponseEntity.noContent().build() : ResponseEntity.badRequest().build();
    } catch (WxPayException e) {
      return ResponseEntity.badRequest().build();
    }
  }
}
