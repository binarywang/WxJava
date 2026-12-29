package example.wxjava;

import example.wxjava.StoreDeliveryService.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class StoreDeliveryController {
  private final StoreDeliveryService deliveries;

  public StoreDeliveryController(StoreDeliveryService deliveries) {
    this.deliveries = deliveries;
  }

  @PostMapping("/wechat/store/shipments/{batchId}/send")
  public ResponseEntity<Void> send(Principal operator, @PathVariable("batchId") String batchId) {
    if (operator == null || operator.getName() == null || operator.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      Outcome result = deliveries.send(operator.getName(), batchId);
      switch (result) {
        case ACCEPTED: return ResponseEntity.noContent().build();
        case UNKNOWN: return ResponseEntity.accepted().build();
        case REJECTED: return ResponseEntity.status(422).build();
        default: return ResponseEntity.status(409).build();
      }
    } catch (SecurityException e) {
      return ResponseEntity.status(403).build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    } catch (RuntimeException e) {
      return ResponseEntity.status(500).build();
    }
  }
}
