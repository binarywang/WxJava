package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

@RestController
public class OpenMiniappController {
  private final OpenMiniappService codes;

  public OpenMiniappController(OpenMiniappService codes) {
    this.codes = codes;
  }

  @PostMapping("/wechat/open/miniapp/links/{link}/code")
  public ResponseEntity<byte[]> generate(WebRequest request, @PathVariable("link") String link) {
    try {
      byte[] image = codes.generate(request.getSessionId(), link);
      return ResponseEntity.ok().cacheControl(CacheControl.noStore())
          .contentType(MediaType.APPLICATION_OCTET_STREAM).body(image);
    } catch (SecurityException e) {
      return ResponseEntity.status(403).build();
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).build();
    }
  }
}
