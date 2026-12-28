package example;

import example.SubscriptionQueue.Event;
import example.SubscriptionQueue.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.subscribe.WxMpSubscribeMessage;

import java.util.Collections;

public final class MpSubscribeAdapter {
  public static boolean send(WxMpService wx, SubscriptionQueue queue, String operator, String eventId)
      throws WxErrorException {
    String appId = wx.getWxMpConfigStorage().getAppId();
    if (blank(operator) || blank(eventId) || blank(appId)) {
      return false;
    }
    Event event = queue.find(operator, eventId);
    if (event == null) {
      return false;
    }
    // This example uses a single approved template with one thing1 field.
    if (!appId.equals(event.appId) || blank(event.openId) || blank(event.templateId)
        || blank(event.title) || event.title.length() > 20) {
      return false;
    }
    if (!queue.reserve(event)) {
      return false;
    }
    WxMpSubscribeMessage message = WxMpSubscribeMessage.builder()
        .toUser(event.openId).templateId(event.templateId)
        .dataMap(Collections.singletonMap("thing1", event.title)).build();
    String messageId;
    try {
      messageId = wx.getSubscribeMsgService().send(message);
    } catch (WxErrorException | RuntimeException e) {
      queue.record(event, Outcome.UNKNOWN, null);
      throw e;
    }
    if (blank(messageId)) {
      queue.record(event, Outcome.UNKNOWN, null);
      return false;
    }
    queue.record(event, Outcome.ACCEPTED, messageId);
    return true;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
