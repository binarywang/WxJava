package example.wxjava;

import com.github.binarywang.wxpay.exception.WxPayException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class PayRefundController {
  private final PayRefundService refunds;

  public PayRefundController(PayRefundService refunds) {
    this.refunds = refunds;
  }

  @PostMapping("/wechat/pay/refunds/{refundNo}/submit")
  public ResponseEntity<Void> submit(Principal user, @PathVariable("refundNo") String refundNo) {
    return handle(user, refundNo, false);
  }

  @PostMapping("/wechat/pay/refunds/{refundNo}/refresh")
  public ResponseEntity<Void> refresh(Principal user, @PathVariable("refundNo") String refundNo) {
    return handle(user, refundNo, true);
  }

  private ResponseEntity<Void> handle(Principal user, String refundNo, boolean refresh) {
    if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      PayRefundService.State state = refresh ? refunds.refresh(user.getName(), refundNo)
          : refunds.submit(user.getName(), refundNo);
      switch (state) {
        case CONFIRMED:
          return ResponseEntity.noContent().build();
        case PENDING:
          return ResponseEntity.accepted().build();
        default:
          return ResponseEntity.status(409).build();
      }
    } catch (WxPayException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
