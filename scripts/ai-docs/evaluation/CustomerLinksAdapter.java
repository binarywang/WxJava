package example;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CustomerLinksAdapter {
  public static boolean refresh(WxCpService wx, Relations store, String operator, String userId) throws WxErrorException {
    String corpId = wx.getWxCpConfigStorage().getCorpId();
    if (blank(corpId) || blank(operator) || blank(userId)) {
      return false;
    }
    Relations.Grant grant = store.authorize(operator, corpId, userId);
    if (grant == null) {
      return false;
    }
    List<String> customers = wx.getExternalContactService().listExternalContacts(userId);
    if (customers == null) {
      return false;
    }
    Set<String> ids = new HashSet<>();
    for (String externalUserId : customers) {
      if (blank(externalUserId)) {
        return false;
      }
      ids.add(externalUserId);
    }
    return ids.isEmpty() || store.merge(grant, ids);
  }

  public static boolean unlink(WxCpService wx, Relations store, String operator, String eventId) {
    String corpId = wx.getWxCpConfigStorage().getCorpId();
    if (blank(corpId) || blank(operator) || blank(eventId)) {
      return false;
    }
    Relations.Removal event = store.confirmed(operator, corpId, eventId);
    return event != null && !blank(event.userId) && !blank(event.externalUserId)
        && store.remove(event, corpId, event.userId, event.externalUserId);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
