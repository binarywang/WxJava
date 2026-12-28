package example;

import example.Deliveries.Notification;
import example.Deliveries.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.message.WxCpMessageSendResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;

public final class WorkMessageAdapter {
  public static boolean send(WxCpService wx, Deliveries deliveries, String operator, String eventId)
      throws WxErrorException {
    WxCpConfigStorage config = wx.getWxCpConfigStorage();
    String corpId = config.getCorpId();
    Long agentId = config.getAgentId();
    if (blank(operator) || blank(eventId) || blank(corpId) || agentId == null || agentId <= 0) {
      return false;
    }
    Notification event = deliveries.claim(operator, corpId, agentId, eventId);
    if (event == null) {
      return false;
    }
    if (blank(event.userId) || !event.userId.equals(event.userId.trim()) || event.userId.contains("|")
        || "@all".equalsIgnoreCase(event.userId) || blank(event.text)) {
      deliveries.record(event, Outcome.INVALID_EVENT);
      return false;
    }
    WxCpMessage message = WxCpMessage.TEXT().agentId(agentId).toUser(event.userId).content(event.text).build();
    WxCpMessageSendResult result;
    try {
      result = wx.getMessageService().send(message);
    } catch (WxErrorException | RuntimeException e) {
      deliveries.record(event, Outcome.UNKNOWN);
      throw e;
    }
    if (result == null || result.getErrCode() == null) {
      deliveries.record(event, Outcome.UNKNOWN);
      return false;
    }
    boolean accepted = result.getErrCode() == 0 && blank(result.getInvalidUser()) && blank(result.getInvalidParty())
        && blank(result.getInvalidTag()) && blank(result.getUnlicensedUser());
    deliveries.record(event, accepted ? Outcome.ACCEPTED : Outcome.REJECTED);
    return accepted;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
