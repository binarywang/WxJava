package example.wxjava;

import me.chanjar.weixin.common.bean.menu.WxMenuButton;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu.WxMpConditionalMenu;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

import java.util.ArrayList;
import java.util.List;

@RestController
public class OpenMpController {
  private final OpenMpService menus;

  public OpenMpController(OpenMpService menus) {
    this.menus = menus;
  }

  @GetMapping(value = "/wechat/open/mp/menu", produces = "application/json")
  public ResponseEntity<Preview> read(WebRequest request) {
    try {
      WxMpMenu menu = menus.read(request.getSessionId());
      return menu == null ? response(204).build() : response(200).body(new Preview(menu));
    } catch (SecurityException e) {
      return response(403).build();
    } catch (WxErrorException e) {
      return response(502).build();
    }
  }

  private static ResponseEntity.BodyBuilder response(int status) {
    return ResponseEntity.status(status).cacheControl(CacheControl.noStore());
  }

  public static final class Preview {
    public final List<Button> ordinary;
    public final List<List<Button>> conditional = new ArrayList<>();

    private Preview(WxMpMenu menu) {
      ordinary = buttons(menu.getMenu());
      if (menu.getConditionalMenu() != null) {
        for (WxMpConditionalMenu variant : menu.getConditionalMenu()) {
          conditional.add(buttons(variant));
        }
      }
    }

    private static List<Button> buttons(WxMpConditionalMenu menu) {
      List<Button> result = new ArrayList<>();
      if (menu != null && menu.getButtons() != null) {
        for (WxMenuButton button : menu.getButtons()) {
          result.add(new Button(button));
        }
      }
      return result;
    }
  }

  public static final class Button {
    public final String name;
    public final List<String> children = new ArrayList<>();

    private Button(WxMenuButton button) {
      name = button.getName();
      if (button.getSubButtons() != null) {
        for (WxMenuButton child : button.getSubButtons()) {
          children.add(child.getName());
        }
      }
    }
  }
}
