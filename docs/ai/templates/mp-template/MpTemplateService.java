package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class MpTemplateService {
  public enum Outcome { ACCEPTED, INVALID_EVENT, UNKNOWN }

  public interface Notifications {
    /**
     * Authorize the operator, verify account and recipient eligibility and atomically reserve a pending notification.
     * Use a unique key per app, event, recipient and template. Return null when denied or already claimed.
     * Load the bound recipient, approved template and title from trusted storage.
     */
    Notification claimIfPending(String operator, String appId, String eventId);

    /** Persist the returned message ID on acceptance. Keep unresolved claims unavailable until reconciled. */
    void record(Notification event, Outcome outcome, String messageId);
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

  private final WxMpService wx;
  private final Notifications notifications;

  public MpTemplateService(WxMpService wx, Notifications notifications) {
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
    if (blank(event.claimId) || !appId.equals(event.appId) || blank(event.openId) || blank(event.templateId)
        || blank(event.title) || event.title.length() > 20) {
      notifications.record(event, Outcome.INVALID_EVENT, null);
      return false;
    }
    WxMpTemplateMessage message = WxMpTemplateMessage.builder()
        .toUser(event.openId).templateId(event.templateId)
        .data(Collections.singletonList(new WxMpTemplateData("thing1", event.title))).build();
    String messageId;
    try {
      messageId = wx.getTemplateMsgService().sendTemplateMsg(message);
      if (blank(messageId)) {
        throw new WxErrorException("Missing template message ID");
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
