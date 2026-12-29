package example.wxjava;

import example.wxjava.MpMenuService.Preview;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class MpMenuController {
  private final MpMenuService menus;

  public MpMenuController(MpMenuService menus) {
    this.menus = menus;
  }

  @GetMapping(value = "/wechat/mp/menu/{changeId}/preview", produces = "application/json")
  public ResponseEntity<Preview> preview(Principal operator, @PathVariable("changeId") String changeId) {
    if (anonymous(operator)) {
      return ResponseEntity.status(401).cacheControl(CacheControl.noStore()).build();
    }
    try {
      Preview result = menus.preview(operator.getName(), changeId);
      return result == null ? ResponseEntity.notFound().cacheControl(CacheControl.noStore()).build()
          : ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(result);
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).cacheControl(CacheControl.noStore()).build();
    }
  }

  @PostMapping("/wechat/mp/menu/{changeId}/publish")
  public ResponseEntity<Void> publish(Principal operator, @PathVariable("changeId") String changeId) {
    if (anonymous(operator)) {
      return ResponseEntity.status(401).build();
    }
    try {
      return menus.publish(operator.getName(), changeId)
          ? ResponseEntity.noContent().build() : ResponseEntity.status(409).build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }

  private static boolean anonymous(Principal operator) {
    return operator == null || operator.getName() == null || operator.getName().trim().isEmpty();
  }
}
