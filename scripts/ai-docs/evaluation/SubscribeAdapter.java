package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaSubscribeMessage;
import example.Notifications.Notification;
import example.Notifications.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Collections;

public final class SubscribeAdapter {
  public static boolean send(WxMaService wx, Notifications notifications, String operator, String eventId)
      throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(operator) || blank(eventId) || blank(appId)) {
      return false;
    }
    Notification event = notifications.claimIfPending(operator, appId, eventId);
    if (event == null) {
      return false;
    }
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
    } catch (WxErrorException | RuntimeException e) {
      notifications.record(event, Outcome.UNKNOWN);
      throw e;
    }
    notifications.record(event, Outcome.ACCEPTED);
    return true;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
