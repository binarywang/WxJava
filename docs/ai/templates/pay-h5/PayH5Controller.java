package example.wxjava;

import com.github.binarywang.wxpay.exception.WxPayException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.security.Principal;
import java.util.Collections;
import java.util.Map;

@RestController
public class PayH5Controller {
  private final PayH5Service checkout;

  public PayH5Controller(PayH5Service checkout) {
    this.checkout = checkout;
  }

  @PostMapping(value = "/wechat/pay/orders/{orderNo}/h5", produces = "application/json")
  public ResponseEntity<Map<String, String>> create(
      Principal user, @PathVariable("orderNo") String orderNo,
      @RequestAttribute(value = "verifiedPayerIp", required = false) InetAddress payerIp) {
    if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    if (payerIp == null || payerIp.isAnyLocalAddress() || payerIp.isMulticastAddress()) {
      return ResponseEntity.badRequest().build();
    }
    try {
      String h5Url = checkout.create(user.getName(), orderNo, payerIp);
      if (h5Url == null) {
        return ResponseEntity.status(409).build();
      }
      return ResponseEntity.ok().cacheControl(CacheControl.noStore())
          .body(Collections.singletonMap("h5Url", h5Url));
    } catch (WxPayException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
