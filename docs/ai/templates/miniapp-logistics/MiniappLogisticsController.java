package example.wxjava;

import example.wxjava.MiniappLogisticsService.Event;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
public class MiniappLogisticsController {
  private final MiniappLogisticsService logistics;

  public MiniappLogisticsController(MiniappLogisticsService logistics) {
    this.logistics = logistics;
  }

  @GetMapping(value = "/wechat/miniapp/orders/{orderId}/parcels/{parcelId}/track", produces = "application/json")
  public ResponseEntity<List<Event>> track(Principal user, @PathVariable("orderId") String orderId,
      @PathVariable("parcelId") String parcelId) {
    if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).cacheControl(CacheControl.noStore()).build();
    }
    try {
      List<Event> events = logistics.track(user.getName(), orderId, parcelId);
      if (events == null) {
        return ResponseEntity.notFound().cacheControl(CacheControl.noStore()).build();
      }
      return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(events);
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).cacheControl(CacheControl.noStore()).build();
    }
  }
}
