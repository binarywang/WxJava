package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class CpDirectoryController {
  private final CpDirectoryService directory;

  public CpDirectoryController(CpDirectoryService directory) {
    this.directory = directory;
  }

  @PostMapping("/wechat/cp/departments/sync")
  public ResponseEntity<Void> sync(Principal user) {
    if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      return directory.sync(user.getName())
          ? ResponseEntity.noContent().build() : ResponseEntity.status(409).build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
