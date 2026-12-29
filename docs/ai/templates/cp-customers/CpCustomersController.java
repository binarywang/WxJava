package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class CpCustomersController {
  private final CpCustomersService customers;

  public CpCustomersController(CpCustomersService customers) {
    this.customers = customers;
  }

  @PostMapping("/wechat/cp/customer-links/members/{memberRef}/refresh")
  public ResponseEntity<Void> refresh(Principal operator, @PathVariable("memberRef") String memberRef) {
    if (anonymous(operator)) {
      return ResponseEntity.status(401).build();
    }
    try {
      return customers.refresh(operator.getName(), memberRef)
          ? ResponseEntity.noContent().build() : ResponseEntity.status(409).build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }

  @PostMapping("/wechat/cp/customer-links/events/{eventId}/unlink")
  public ResponseEntity<Void> unlink(Principal operator, @PathVariable("eventId") String eventId) {
    if (anonymous(operator)) {
      return ResponseEntity.status(401).build();
    }
    return customers.unlink(operator.getName(), eventId)
        ? ResponseEntity.noContent().build() : ResponseEntity.status(409).build();
  }

  private static boolean anonymous(Principal operator) {
    return operator == null || operator.getName() == null || operator.getName().trim().isEmpty();
  }
}
