package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class MpTagsController {
  private final MpTagsService tags;

  public MpTagsController(MpTagsService tags) {
    this.tags = tags;
  }

  @PostMapping("/wechat/mp/tag-tasks/{taskId}/assign")
  public ResponseEntity<Void> assign(Principal operator, @PathVariable("taskId") String taskId) {
    if (operator == null || operator.getName() == null || operator.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      return tags.assign(operator.getName(), taskId)
          ? ResponseEntity.noContent().build() : ResponseEntity.status(409).build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
