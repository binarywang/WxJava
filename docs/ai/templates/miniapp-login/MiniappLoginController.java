package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
public class MiniappLoginController {
  private final MiniappLoginService login;

  public MiniappLoginController(MiniappLoginService login) {
    this.login = login;
  }

  public static final class Request {
    public String code;
  }

  @PostMapping(value = "/wechat/miniapp/login", produces = "application/json")
  public ResponseEntity<Map<String, String>> login(@RequestBody Request request) {
    if (request.code == null || request.code.trim().isEmpty()) {
      return ResponseEntity.badRequest().build();
    }
    try {
      String token = login.exchange(request.code);
      return ResponseEntity.ok().cacheControl(CacheControl.noStore())
          .body(Collections.singletonMap("token", token));
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
