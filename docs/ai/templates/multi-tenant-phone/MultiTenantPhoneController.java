package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MultiTenantPhoneController {
  private final MultiTenantPhoneService phones;

  public MultiTenantPhoneController(MultiTenantPhoneService phones) {
    this.phones = phones;
  }

  public static final class Request {
    public String phoneCode;
  }

  // Authentication resolves the session on the server. Routing supplies the tenant independently.
  @PostMapping("/wechat/miniapp/phone")
  public ResponseEntity<Void> bind(
      @RequestAttribute(value = "verifiedTenant", required = false) String tenant,
      @RequestAttribute(value = "verifiedIdentity", required = false) MultiTenantPhoneService.Identity identity,
      @RequestBody Request request) {
    if (identity == null) {
      return ResponseEntity.status(401).build();
    }
    if (MultiTenantPhoneService.blank(tenant) || !tenant.equals(identity.tenant)) {
      return ResponseEntity.status(403).build();
    }
    if (MultiTenantPhoneService.blank(request.phoneCode)) {
      return ResponseEntity.badRequest().build();
    }
    try {
      return phones.bind(tenant, identity, request.phoneCode)
          ? ResponseEntity.noContent().build() : ResponseEntity.status(409).build();
    } catch (WxErrorException error) {
      return ResponseEntity.status(502).build();
    }
  }
}
