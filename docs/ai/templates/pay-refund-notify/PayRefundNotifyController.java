package example.wxjava;

import com.github.binarywang.wxpay.exception.WxPayException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
public class PayRefundNotifyController {
  private final PayRefundNotifyService notifications;

  public PayRefundNotifyController(PayRefundNotifyService notifications) {
    this.notifications = notifications;
  }

  @PostMapping("/wechat/pay/refunds/notify")
  public ResponseEntity<String> notify(@RequestBody(required = false) byte[] body,
      @RequestHeader(value = "Wechatpay-Timestamp", required = false) String timestamp,
      @RequestHeader(value = "Wechatpay-Nonce", required = false) String nonce,
      @RequestHeader(value = "Wechatpay-Signature", required = false) String signature,
      @RequestHeader(value = "Wechatpay-Serial", required = false) String serial) {
    if (body == null || body.length > 1024 * 1024) {
      return failure(400);
    }
    String raw = new String(body, StandardCharsets.UTF_8);
    try {
      switch (notifications.accept(raw, timestamp, nonce, signature, serial)) {
        case STORED:
          return ResponseEntity.noContent().build();
        case RETRY:
          return failure(503);
        default:
          return failure(400);
      }
    } catch (WxPayException e) {
      return failure(400);
    }
  }

  private ResponseEntity<String> failure(int status) {
    return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
        .body("{\"code\":\"FAIL\",\"message\":\"Refund notification not accepted\"}");
  }
}
