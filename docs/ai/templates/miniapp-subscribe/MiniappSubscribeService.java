package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaSubscribeMessage;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class MiniappSubscribeService {
  public enum Outcome { ACCEPTED, INVALID_EVENT, UNKNOWN }

  public interface Notifications {
    /**
     * Authorize the operator, verify the user's subscription and atomically reserve a pending notification.
     * Use a unique key per app, event, recipient and template. Return null when denied or already claimed.
     * Load the bound recipient, approved template and title from trusted storage.
     */
    Notification claimIfPending(String operator, String appId, String eventId);

    /** Record against the claim. Keep unresolved claims unavailable until reconciled. */
    void record(Notification event, Outcome outcome);
  }

  public static final class Notification {
    public final String claimId;
    public final String appId;
    public final String openId;
    public final String templateId;
    public final String title;

    public Notification(String claimId, String appId, String openId, String templateId, String title) {
      this.claimId = claimId;
      this.appId = appId;
      this.openId = openId;
      this.templateId = templateId;
      this.title = title;
    }
  }

  private final WxMaService wx;
  private final Notifications notifications;

  public MiniappSubscribeService(WxMaService wx, Notifications notifications) {
    this.wx = wx;
    this.notifications = notifications;
  }

  public boolean send(String operator, String eventId) throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(operator) || blank(eventId) || blank(appId)) {
      return false;
    }
    Notification event = notifications.claimIfPending(operator, appId, eventId);
    if (event == null) {
      return false;
    }
    // This example uses a single approved template with one thing1 field.
    if (!appId.equals(event.appId) || blank(event.openId) || blank(event.templateId)
        || blank(event.title) || event.title.length() > 20) {
      notifications.record(event, Outcome.INVALID_EVENT);
      return false;
    }
    WxMaSubscribeMessage message = WxMaSubscribeMessage.builder()
        .toUser(event.openId).templateId(event.templateId)
        .data(Collections.singletonList(new WxMaSubscribeMessage.MsgData("thing1", event.title))).build();
    try {
      wx.getSubscribeService().sendSubscribeMsg(message);
    } catch (WxErrorException e) {
      notifications.record(event, Outcome.UNKNOWN);
      throw e;
    } catch (RuntimeException e) {
      notifications.record(event, Outcome.UNKNOWN);
      throw new WxErrorException(e);
    }
    notifications.record(event, Outcome.ACCEPTED);
    return true;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
