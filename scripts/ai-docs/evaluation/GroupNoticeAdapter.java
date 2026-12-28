package example;

import example.GroupOutbox.Notice;
import example.GroupOutbox.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;

import java.nio.charset.StandardCharsets;

public final class GroupNoticeAdapter {
  public static boolean send(WxCpService wx, GroupOutbox outbox, String operator, String groupId, String eventId)
      throws WxErrorException {
    String corpId = wx.getWxCpConfigStorage().getCorpId();
    if (blank(corpId) || blank(operator) || blank(groupId) || blank(eventId)) {
      return false;
    }
    Notice notice = outbox.claim(operator, corpId, groupId, eventId);
    if (notice == null) {
      return false;
    }
    if (blank(notice.webhook) || blank(notice.text)
        || notice.text.getBytes(StandardCharsets.UTF_8).length > notice.maxBytes) {
      outbox.record(notice, Outcome.INVALID);
      return false;
    }
    try {
      wx.getGroupRobotService().sendText(notice.webhook, notice.text, null, null);
    } catch (WxErrorException | RuntimeException e) {
      outbox.record(notice, Outcome.UNKNOWN);
      throw e;
    }
    outbox.record(notice, Outcome.ACCEPTED);
    return true;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
