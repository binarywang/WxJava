package example.wxjava;

import example.wxjava.StoreOrderService.Summary;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class StoreOrderController {
  private final StoreOrderService orders;

  public StoreOrderController(StoreOrderService orders) {
    this.orders = orders;
  }

  @PostMapping(value = "/wechat/store/orders/{localId}/refresh", produces = "application/json")
  public ResponseEntity<Summary> refresh(Principal operator, @PathVariable("localId") String localId) {
    if (operator == null || operator.getName() == null || operator.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      Summary saved = orders.refresh(operator.getName(), localId);
      return saved == null ? ResponseEntity.status(409).build()
          : ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(saved);
    } catch (SecurityException e) {
      return ResponseEntity.status(403).build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
