package example.wxjava;

import com.github.binarywang.wxpay.exception.WxPayException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.security.Principal;

@RestController
public class PayBillController {
  private final PayBillService bills;

  public PayBillController(PayBillService bills) {
    this.bills = bills;
  }

  @PostMapping("/wechat/pay/trade-bills/{jobId}/import")
  public ResponseEntity<Void> load(Principal operator, @PathVariable("jobId") String jobId) {
    if (operator == null || operator.getName() == null || operator.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      return bills.load(operator.getName(), jobId)
          ? ResponseEntity.noContent().build() : ResponseEntity.status(409).build();
    } catch (WxPayException e) {
      return ResponseEntity.status(502).build();
    } catch (IOException e) {
      return ResponseEntity.status(500).build();
    }
  }
}
