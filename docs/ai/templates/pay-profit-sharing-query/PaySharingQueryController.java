package example.wxjava;

import com.github.binarywang.wxpay.exception.WxPayException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class PaySharingQueryController {
  private final PaySharingQueryService queries;

  public PaySharingQueryController(PaySharingQueryService queries) {
    this.queries = queries;
  }

  @GetMapping("/wechat/pay/profit-sharing/{sharingNo}/status")
  public ResponseEntity<String> status(Principal user, @PathVariable("sharingNo") String sharingNo) {
    if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      String status = queries.query(user.getName(), sharingNo);
      if (status == null) {
        return ResponseEntity.status(404).cacheControl(CacheControl.noStore()).build();
      }
      return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(status);
    } catch (WxPayException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
