package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
public class MultiTenantController {
  private final MultiTenantService login;

  public MultiTenantController(MultiTenantService login) {
    this.login = login;
  }

  public static final class Request {
    public String code;
  }

  // The application's trusted routing filter sets verifiedTenant after validating the tenant.
  @PostMapping(value = "/wechat/miniapp/login", produces = "application/json")
  public ResponseEntity<Map<String, String>> login(
      @RequestAttribute(value = "verifiedTenant", required = false) String tenant,
      @RequestBody Request request) {
    if (MultiTenantService.blank(request.code)) {
      return ResponseEntity.badRequest().build();
    }
    try {
      String token = login.exchange(tenant, request.code);
      if (token == null) {
        return ResponseEntity.status(403).build();
      }
      return ResponseEntity.ok().cacheControl(CacheControl.noStore())
          .body(Collections.singletonMap("token", token));
    } catch (WxErrorException error) {
      return ResponseEntity.status(502).build();
    }
  }
}
