package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class MpJsSdkController {
  private final MpJsSdkService pages;

  public MpJsSdkController(MpJsSdkService pages) {
    this.pages = pages;
  }

  public static final class Request {
    public String pageUrl;
  }

  @PostMapping(value = "/wechat/mp/js-sdk", produces = "application/json")
  public ResponseEntity<Map<String, Object>> sign(@RequestBody Request request) {
    try {
      Map<String, Object> config = pages.sign(request.pageUrl);
      if (config == null) {
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore()).build();
      }
      return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(config);
    } catch (WxErrorException e) {
      return ResponseEntity.status(502).cacheControl(CacheControl.noStore()).build();
    }
  }
}
