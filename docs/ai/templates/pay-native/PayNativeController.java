package example.wxjava;

import com.github.binarywang.wxpay.exception.WxPayException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Collections;
import java.util.Map;

@RestController
public class PayNativeController {
  private final PayNativeService checkout;

  public PayNativeController(PayNativeService checkout) {
    this.checkout = checkout;
  }

  @PostMapping(value = "/wechat/pay/orders/{orderNo}/native", produces = "application/json")
  public ResponseEntity<Map<String, String>> create(Principal user, @PathVariable("orderNo") String orderNo) {
    if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      String codeUrl = checkout.create(user.getName(), orderNo);
      if (codeUrl == null) {
        return ResponseEntity.status(409).build();
      }
      return ResponseEntity.ok().cacheControl(CacheControl.noStore())
          .body(Collections.singletonMap("codeUrl", codeUrl));
    } catch (WxPayException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
