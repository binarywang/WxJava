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
public class WebsiteLoginController {
  private final WebsiteLoginService login;

  public WebsiteLoginController(WebsiteLoginService login) {
    this.login = login;
  }

  @GetMapping("/wechat/website/login")
  public ResponseEntity<Void> start(WebRequest request) {
    return redirect(login.start(request.getSessionId()));
  }

  @GetMapping("/wechat/website/callback")
  public ResponseEntity<Void> callback(WebRequest request, @RequestParam("state") String state,
      @RequestParam("code") String code) {
    try {
      if (login.complete(request.getSessionId(), state, code)) {
        return redirect(URI.create("/account"));
      }
      return ResponseEntity.badRequest().cacheControl(CacheControl.noStore()).build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).cacheControl(CacheControl.noStore()).build();
    }
  }

  private static ResponseEntity<Void> redirect(URI destination) {
    return ResponseEntity.status(302).location(destination).cacheControl(CacheControl.noStore())
        .header("Referrer-Policy", "no-referrer").build();
  }
}
