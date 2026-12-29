package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Collections;
import java.util.Map;

@RestController
public class MiniappContentController {
  private final MiniappContentService content;

  public MiniappContentController(MiniappContentService content) {
    this.content = content;
  }

  @PostMapping(value = "/wechat/miniapp/drafts/{draftId}/submit", produces = "application/json")
  public ResponseEntity<Map<String, String>> submit(Principal user, @PathVariable("draftId") String draftId) {
    if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      MiniappContentService.Decision decision = content.submit(user.getName(), draftId);
      if (decision == null) {
        return ResponseEntity.status(409).build();
      }
      return ResponseEntity.ok(Collections.singletonMap("decision", decision.name()));
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
