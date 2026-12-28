package example;

import example.TemplateOutbox.Event;
import example.TemplateOutbox.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;

import java.util.Collections;

public final class MpTemplateAdapter {
  public static boolean send(WxMpService wx, TemplateOutbox outbox, String operator, String eventId)
      throws WxErrorException {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(operator) || blank(eventId) || blank(appId)) {
      return false;
    }
    Event event = outbox.claim(operator, appId, eventId);
    if (event == null) {
      return false;
    }
    // This example uses a single approved template with one thing1 field.
    if (!appId.equals(event.appId) || blank(event.openId) || blank(event.templateId)
        || blank(event.title) || event.title.length() > 20) {
      outbox.record(event, Outcome.INVALID_EVENT, null);
      return false;
    }
    WxMpTemplateMessage message = WxMpTemplateMessage.builder()
        .toUser(event.openId).templateId(event.templateId)
        .data(Collections.singletonList(new WxMpTemplateData("thing1", event.title))).build();
    String messageId;
    try {
      messageId = wx.getTemplateMsgService().sendTemplateMsg(message);
    } catch (WxErrorException | RuntimeException e) {
      outbox.record(event, Outcome.UNKNOWN, null);
      throw e;
    }
    if (blank(messageId)) {
      outbox.record(event, Outcome.UNKNOWN, null);
      return false;
    }
    outbox.record(event, Outcome.ACCEPTED, messageId);
    return true;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
