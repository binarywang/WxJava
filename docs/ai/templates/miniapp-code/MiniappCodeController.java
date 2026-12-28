package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class MiniappCodeController {
  private final MiniappCodeService codes;

  public MiniappCodeController(MiniappCodeService codes) {
    this.codes = codes;
  }

  @PostMapping("/wechat/miniapp/links/{linkId}/code")
  public ResponseEntity<byte[]> generate(Principal user, @PathVariable("linkId") String linkId) {
    if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
      return ResponseEntity.status(401).build();
    }
    try {
      byte[] image = codes.generate(user.getName(), linkId);
      if (image == null) {
        return ResponseEntity.notFound().build();
      }
      return ResponseEntity.ok().cacheControl(CacheControl.noStore())
          .contentType(MediaType.APPLICATION_OCTET_STREAM).body(image);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
