package example.wxjava;

import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.bean.menu.WxMenuButton;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MpMenuService {
  public interface Changes {
    /** Return a detached proposal for this account's authorized reviewer, or null. Never claim it here. */
    Change preview(String operator, String appId, String changeId);

    /**
     * Atomically claim an immutable approved revision after checking the administrator and account.
     * Serialize releases per app. Return null on denial, replay or conflict.
     * Keep incomplete releases locked until reconciled, including after a timeout.
     */
    Change claim(String operator, String appId, String changeId);

    /** Persist the full previous response (null for no menu). Return false on stale approval or failed backup. */
    boolean backup(Change change, String previousJson);

    /** Mark only this verified revision complete, releasing the account lock in the same transaction. */
    void complete(Change change);
  }

  public static final class Change {
    public final String appId;
    public final String changeId;
    public final WxMenu menu;

    public Change(String appId, String changeId, WxMenu menu) {
      this.appId = appId;
      this.changeId = changeId;
      this.menu = menu;
    }
  }

  public static final class Preview {
    public final List<WxMenuButton> current;
    public final List<WxMenuButton> proposed;

    Preview(WxMpMenu previous, WxMenu proposal) {
      current = previous == null || previous.getMenu() == null ? null : previous.getMenu().getButtons();
      proposed = proposal.getButtons();
    }
  }

  private final WxMpService wx;
  private final Changes changes;

  public MpMenuService(WxMpService wx, Changes changes) {
    this.wx = wx;
    this.changes = changes;
  }

  /** Read the ordinary menu only after authorizing access to this proposal. */
  public Preview preview(String operator, String changeId) throws WxErrorException {
    Change change = load(operator, changeId, false);
    return change == null ? null : new Preview(wx.getMenuService().menuGet(), change.menu);
  }

  /** Do not retry or delete the live menu after an ambiguous write. */
  public boolean publish(String operator, String changeId) throws WxErrorException {
    Change change = load(operator, changeId, true);
    if (change == null) {
      return false;
    }
    WxMpMenu previous = wx.getMenuService().menuGet();
    if (!changes.backup(change, previous == null ? null : previous.toJson())) {
      return false;
    }
    wx.getMenuService().menuCreate(change.menu);
    WxMpMenu actual = wx.getMenuService().menuGet();
    if (actual == null || actual.getMenu() == null || !change.menu.getButtons().equals(actual.getMenu().getButtons())) {
      return false;
    }
    changes.complete(change);
    return true;
  }

  private Change load(String operator, String changeId, boolean publish) {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(operator) || blank(appId) || blank(changeId)) {
      return null;
    }
    Change change = publish ? changes.claim(operator, appId, changeId) : changes.preview(operator, appId, changeId);
    if (change == null || !appId.equals(change.appId) || !changeId.equals(change.changeId)
        || change.menu == null || change.menu.getMatchRule() != null
        || change.menu.getButtons() == null || change.menu.getButtons().isEmpty()) {
      return null;
    }
    return change;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
