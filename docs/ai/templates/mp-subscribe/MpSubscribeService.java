package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.subscribe.WxMpSubscribeMessage;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class MpSubscribeService {
  public enum Outcome { ACCEPTED, INVALID_EVENT, UNKNOWN }

  public interface Notifications {
    /**
     * Authorize the operator, verify current subscription consent for this app, recipient and template,
     * then atomically reserve the consent and event. Return null when denied or already claimed.
     * Use a unique key per app, event, recipient and template.
     * Load the bound recipient, approved template and title from trusted storage.
     */
    Notification claimIfPending(String operator, String appId, String eventId);

    /** Persist the returned message ID on acceptance. Keep unresolved claims unavailable until reconciled. */
    void record(Notification event, Outcome outcome, String messageId);
  }

  public static final class Notification {
    public final String claimId;
    public final String consentId;
    public final String appId;
    public final String openId;
    public final String templateId;
    public final String title;

    public Notification(String claimId, String consentId, String appId, String openId,
                        String templateId, String title) {
      this.claimId = claimId;
      this.consentId = consentId;
      this.appId = appId;
      this.openId = openId;
      this.templateId = templateId;
      this.title = title;
    }
  }

  private final WxMpService wx;
  private final Notifications notifications;

  public MpSubscribeService(WxMpService wx, Notifications notifications) {
    this.wx = wx;
    this.notifications = notifications;
  }

  public boolean send(String operator, String eventId) throws WxErrorException {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(operator) || blank(eventId) || blank(appId)) {
      return false;
    }
    Notification event = notifications.claimIfPending(operator, appId, eventId);
    if (event == null) {
      return false;
    }
    // This example uses a single approved template with one thing1 field.
    if (blank(event.claimId) || blank(event.consentId) || !appId.equals(event.appId)
        || blank(event.openId) || blank(event.templateId) || blank(event.title) || event.title.length() > 20) {
      notifications.record(event, Outcome.INVALID_EVENT, null);
      return false;
    }
    WxMpSubscribeMessage message = WxMpSubscribeMessage.builder()
        .toUser(event.openId).templateId(event.templateId)
        .dataMap(Collections.singletonMap("thing1", event.title)).build();
    String messageId;
    try {
      messageId = wx.getSubscribeMsgService().send(message);
      if (blank(messageId)) {
        throw new WxErrorException("Missing subscription message ID");
      }
    } catch (WxErrorException e) {
      notifications.record(event, Outcome.UNKNOWN, null);
      throw e;
    } catch (RuntimeException e) {
      notifications.record(event, Outcome.UNKNOWN, null);
      throw new WxErrorException(e);
    }
    notifications.record(event, Outcome.ACCEPTED, messageId);
    return true;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
