package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

import java.net.URI;

@RestController
public class CpOauthController {
  private final CpOauthService login;

  public CpOauthController(CpOauthService login) {
    this.login = login;
  }

  @GetMapping("/wechat/cp/login")
  public ResponseEntity<Void> start(WebRequest request) {
    return response(302).location(login.start(request.getSessionId())).build();
  }

  @GetMapping("/wechat/cp/callback")
  public ResponseEntity<Void> callback(WebRequest request,
      @RequestParam(value = "state", required = false) String state,
      @RequestParam(value = "code", required = false) String code) {
    try {
      if (!login.complete(request.getSessionId(), state, code)) {
        return response(400).build();
      }
      return response(302).location(URI.create("/account")).build();
    } catch (WxErrorException e) {
      return response(502).build();
    }
  }

  private static ResponseEntity.BodyBuilder response(int status) {
    return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).header("Referrer-Policy", "no-referrer");
  }
}
