package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

import java.net.URI;

@RestController
public class OpenAuthorizeController {
  private final OpenAuthorizeService authorization;

  public OpenAuthorizeController(OpenAuthorizeService authorization) {
    this.authorization = authorization;
  }

  @PostMapping("/wechat/open/authorize")
  public ResponseEntity<Void> start(WebRequest request) {
    try {
      URI target = authorization.start(request.getSessionId());
      return target == null ? response(403).build() : response(303).location(target).build();
    } catch (WxErrorException e) {
      return response(502).build();
    }
  }

  @GetMapping("/wechat/open/callback")
  public ResponseEntity<Void> callback(WebRequest request,
      @RequestParam(value = "state", required = false) String state,
      @RequestParam(value = "auth_code", required = false) String code) {
    try {
      if (!authorization.complete(request.getSessionId(), state, code)) {
        return response(400).build();
      }
      return response(303).location(URI.create("/account")).build();
    } catch (WxErrorException e) {
      return response(502).build();
    }
  }

  private static ResponseEntity.BodyBuilder response(int status) {
    return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).header("Referrer-Policy", "no-referrer");
  }
}
