package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class MiniappPhoneController {
  private final MiniappPhoneService phones;

  public MiniappPhoneController(MiniappPhoneService phones) {
    this.phones = phones;
  }

  public static final class Request {
    public String phoneCode;
  }

  @PostMapping("/wechat/miniapp/phone")
  public ResponseEntity<Void> bind(Principal user, @RequestBody Request request) {
    if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    if (request.phoneCode == null || request.phoneCode.trim().isEmpty()) {
      return ResponseEntity.badRequest().build();
    }
    try {
      return phones.bind(user.getName(), request.phoneCode)
          ? ResponseEntity.noContent().build() : ResponseEntity.status(409).build();
    } catch (WxErrorException e) {
      return ResponseEntity.badRequest().build();
    }
  }
}
