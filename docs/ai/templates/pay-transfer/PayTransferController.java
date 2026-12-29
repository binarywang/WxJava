package example.wxjava;

import com.github.binarywang.wxpay.exception.WxPayException;
import example.wxjava.PayTransferService.Outcome;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class PayTransferController {
  private final PayTransferService transfers;

  public PayTransferController(PayTransferService transfers) {
    this.transfers = transfers;
  }

  @PostMapping("/wechat/pay/transfers/{local}/submit")
  public ResponseEntity<String> submit(Principal operator, @PathVariable("local") String local) {
    return handle(operator, local, true);
  }

  @PostMapping("/wechat/pay/transfers/{local}/reconcile")
  public ResponseEntity<String> reconcile(Principal operator, @PathVariable("local") String local) {
    return handle(operator, local, false);
  }

  private ResponseEntity<String> handle(Principal operator, String local, boolean submit) {
    if (operator == null || operator.getName() == null || operator.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      Outcome result = submit ? transfers.submit(operator.getName(), local) : transfers.reconcile(operator.getName(), local);
      if (result == Outcome.CONFLICT) {
        return ResponseEntity.status(409).build();
      }
      return ResponseEntity.status(result == Outcome.PENDING || result == Outcome.WAIT_USER_CONFIRM ? 202 : 200)
          .body(result.name());
    } catch (WxPayException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
