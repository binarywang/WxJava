package example.wxjava;

import com.github.binarywang.wxpay.exception.WxPayException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class PayOrderQueryController {
  private final PayOrderQueryService queries;

  public PayOrderQueryController(PayOrderQueryService queries) {
    this.queries = queries;
  }

  @GetMapping("/wechat/pay/orders/{orderNo}/status")
  public ResponseEntity<String> status(Principal user, @PathVariable("orderNo") String orderNo) {
    String name = user == null ? null : user.getName();
    if (name == null || name.trim().isEmpty()) {
      return ResponseEntity.status(401).cacheControl(CacheControl.noStore()).build();
    }
    try {
      String state = queries.query(name, orderNo);
      if (state == null) {
        return ResponseEntity.status(404).cacheControl(CacheControl.noStore()).build();
      }
      return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(state);
    } catch (WxPayException e) {
      return ResponseEntity.status(502).cacheControl(CacheControl.noStore()).build();
    }
  }
}
