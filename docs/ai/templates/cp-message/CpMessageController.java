package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class CpMessageController {
  private final CpMessageService messages;

  public CpMessageController(CpMessageService messages) {
    this.messages = messages;
  }

  @PostMapping("/wechat/cp/events/{eventId}/send")
  public ResponseEntity<Void> send(Principal user, @PathVariable("eventId") String eventId) {
    if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      return messages.send(user.getName(), eventId)
          ? ResponseEntity.accepted().build() : ResponseEntity.status(409).build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
