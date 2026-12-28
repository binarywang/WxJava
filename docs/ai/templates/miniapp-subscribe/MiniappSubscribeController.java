package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class MiniappSubscribeController {
  private final MiniappSubscribeService messages;

  public MiniappSubscribeController(MiniappSubscribeService messages) {
    this.messages = messages;
  }

  @PostMapping("/wechat/miniapp/events/{eventId}/send")
  public ResponseEntity<Void> send(Principal operator, @PathVariable("eventId") String eventId) {
    if (operator == null || operator.getName() == null || operator.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      return messages.send(operator.getName(), eventId)
          ? ResponseEntity.accepted().build() : ResponseEntity.status(409).build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
