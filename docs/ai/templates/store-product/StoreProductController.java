package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class StoreProductController {
  private final StoreProductService products;

  public StoreProductController(StoreProductService products) {
    this.products = products;
  }

  @GetMapping(value = "/wechat/store/items/{localId}/price-difference", produces = "application/json")
  public ResponseEntity<Integer> compare(Principal operator, @PathVariable("localId") String localId) {
    if (operator == null || operator.getName() == null || operator.getName().trim().isEmpty()) {
      return response(401).build();
    }
    try {
      Integer cents = products.difference(operator.getName(), localId);
      return cents == null ? response(409).build() : response(200).body(cents);
    } catch (SecurityException e) {
      return response(403).build();
    } catch (WxErrorException e) {
      return response(502).build();
    }
  }

  private static ResponseEntity.BodyBuilder response(int code) {
    return ResponseEntity.status(code).cacheControl(CacheControl.noStore());
  }
}
