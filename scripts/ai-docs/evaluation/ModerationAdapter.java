package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckRequest;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckResponse;
import example.Drafts.Decision;
import example.Drafts.Snapshot;
import me.chanjar.weixin.common.error.WxErrorException;

public final class ModerationAdapter {
  public static boolean submit(WxMaService wx, Drafts drafts, String session, String draftId) throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(appId) || blank(session) || blank(draftId)) {
      return false;
    }
    Snapshot draft = drafts.load(appId, session, draftId);
    if (draft == null || blank(draft.openId) || blank(draft.text) || draft.scene == null
        || (draft.scene != 1 && draft.scene != 2)) {
      return false;
    }
    WxMaMsgSecCheckCheckRequest request = WxMaMsgSecCheckCheckRequest.builder()
        .version("2").openid(draft.openId).scene(draft.scene).content(draft.text).build();
    WxMaMsgSecCheckCheckResponse response = wx.getSecurityService().checkMessage(request);
    if (response == null || response.getErrcode() == null || response.getErrcode() != 0 || response.getResult() == null) {
      return false;
    }
    String suggest = response.getResult().getSuggest();
    if ("pass".equals(suggest)) {
      return drafts.apply(draft, Decision.PUBLISHED);
    }
    if ("review".equals(suggest)) {
      drafts.apply(draft, Decision.REVIEW);
    } else if ("risky".equals(suggest)) {
      drafts.apply(draft, Decision.REJECTED);
    }
    return false;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
