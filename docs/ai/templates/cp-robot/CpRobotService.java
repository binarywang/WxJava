package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.constant.WxCpApiPathConsts;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class CpRobotService {
  public enum Outcome { ACCEPTED, INVALID, UNKNOWN }

  public interface Outbox {
    /**
     * Authorize the operator, enforce rate limits and reserve a pending event once per enterprise and group.
     * Return null on denial or replay. Load the approved text, byte limit and key from trusted storage.
     */
    Notice claimIfPending(String operator, String corpId, String groupId, String eventId);

    /** Persist only the claim reference and result. Keep unresolved attempts locked until reconciled. */
    void record(String claimId, Outcome outcome);
  }

  public static final class Notice {
    private final String claimId;
    private final String webhookKey;
    private final String text;
    private final int maxBytes;

    public Notice(String claimId, String webhookKey, String text, int maxBytes) {
      this.claimId = claimId;
      this.webhookKey = webhookKey;
      this.text = text;
      this.maxBytes = maxBytes;
    }
  }

  private final WxCpService wx;
  private final Outbox outbox;

  public CpRobotService(WxCpService wx, Outbox outbox) {
    this.wx = wx;
    this.outbox = outbox;
  }

  /** Send approved text without mentions. Never fall back to the default robot or retry a failed write. */
  public Outcome send(String operator, String groupId, String eventId) {
    String corpId = wx.getWxCpConfigStorage().getCorpId();
    if (blank(operator) || blank(corpId) || blank(groupId) || blank(eventId)) {
      return Outcome.INVALID;
    }
    Notice notice = outbox.claimIfPending(operator, corpId, groupId, eventId);
    if (notice == null || blank(notice.claimId)) {
      return Outcome.INVALID;
    }
    if (blank(notice.webhookKey) || !notice.webhookKey.matches("[A-Za-z0-9_-]+") || blank(notice.text)
        || notice.text.getBytes(StandardCharsets.UTF_8).length > notice.maxBytes) {
      outbox.record(notice.claimId, Outcome.INVALID);
      return Outcome.INVALID;
    }
    String webhook = WxCpApiPathConsts.DEFAULT_CP_BASE_URL + WxCpApiPathConsts.WEBHOOK_SEND + notice.webhookKey;
    try {
      wx.getGroupRobotService().sendText(webhook, notice.text, null, null);
    } catch (WxErrorException | RuntimeException e) {
      // Transport errors can contain the full URL or body. Persist only the unresolved outcome.
      outbox.record(notice.claimId, Outcome.UNKNOWN);
      return Outcome.UNKNOWN;
    }
    outbox.record(notice.claimId, Outcome.ACCEPTED);
    return Outcome.ACCEPTED;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
