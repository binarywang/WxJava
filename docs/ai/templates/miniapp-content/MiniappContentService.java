package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckRequest;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

@Service
public class MiniappContentService {
  public enum Decision { PUBLISHED, REVIEW, REJECTED }

  public interface Drafts {
    /** Load the user's authorized pending revision, or null if unavailable. */
    Snapshot load(String appId, String user, String draftId);

    /** Atomically check ownership, pending status and revision before applying the decision. */
    boolean apply(String appId, String user, String draftId, long revision, Decision decision);
  }

  public static final class Snapshot {
    public final long revision;
    public final String openId;
    public final int scene;
    public final String text;

    public Snapshot(long revision, String openId, int scene, String text) {
      this.revision = revision;
      this.openId = openId;
      this.scene = scene;
      this.text = text;
    }
  }

  private final WxMaService wx;
  private final Drafts drafts;

  public MiniappContentService(WxMaService wx, Drafts drafts) {
    this.wx = wx;
    this.drafts = drafts;
  }

  /** Return the committed decision, or null if the draft is unavailable or has changed. */
  public Decision submit(String user, String draftId) throws WxErrorException {
    String appId = wx.getWxMaConfig().getAppid();
    if (blank(appId) || blank(user) || blank(draftId)) {
      return null;
    }
    Snapshot draft = drafts.load(appId, user, draftId);
    if (draft == null || blank(draft.openId) || blank(draft.text) || (draft.scene != 1 && draft.scene != 2)) {
      return null;
    }
    WxMaMsgSecCheckCheckRequest request = WxMaMsgSecCheckCheckRequest.builder()
        .version("2").openid(draft.openId).scene(draft.scene).content(draft.text).build();
    WxMaMsgSecCheckCheckResponse response = wx.getSecurityService().checkMessage(request);
    if (response == null || response.getErrcode() == null || response.getErrcode() != 0 || response.getResult() == null) {
      throw new WxErrorException("未取得审核总评");
    }
    String suggest = response.getResult().getSuggest();
    Decision decision;
    if ("pass".equals(suggest)) {
      decision = Decision.PUBLISHED;
    } else if ("review".equals(suggest)) {
      decision = Decision.REVIEW;
    } else if ("risky".equals(suggest)) {
      decision = Decision.REJECTED;
    } else {
      throw new WxErrorException("未识别审核建议");
    }
    return drafts.apply(appId, user, draftId, draft.revision, decision) ? decision : null;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
