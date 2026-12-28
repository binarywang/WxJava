package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.message.WxCpMessageSendResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.springframework.stereotype.Service;

@Service
public class CpMessageService {
  public enum Outcome { ACCEPTED, INVALID_EVENT, REJECTED, UNKNOWN }

  public interface Deliveries {
    /** Authorize the caller and claim a pending notification once per application, event and member.
     * Return null when unavailable. Resolve member and content from trusted storage.
     */
    Notification claim(String user, String corpId, Long agentId, String eventId);

    /** Persist an outcome against this claim. Reconcile unknown results before any retry. */
    void record(Notification notification, Outcome outcome);
  }

  public static final class Notification {
    public final String claimId;
    public final String userId;
    public final String text;

    public Notification(String claimId, String userId, String text) {
      this.claimId = claimId;
      this.userId = userId;
      this.text = text;
    }
  }

  private final WxCpService wx;
  private final Deliveries deliveries;

  public CpMessageService(WxCpService wx, Deliveries deliveries) {
    this.wx = wx;
    this.deliveries = deliveries;
  }

  public boolean send(String user, String eventId) throws WxErrorException {
    WxCpConfigStorage config = wx.getWxCpConfigStorage();
    String corpId = config.getCorpId();
    // Keep the SDK's native ID type on the message and claim exactly that application.
    WxCpMessage message = WxCpMessage.TEXT().agentId(config.getAgentId()).build();
    Number agentId = message.getAgentId();
    if (blank(user) || blank(eventId) || blank(corpId) || agentId == null || agentId.longValue() <= 0) {
      return false;
    }
    Notification event = deliveries.claim(user, corpId, agentId.longValue(), eventId);
    if (event == null) {
      return false;
    }
    if (blank(event.userId) || !event.userId.equals(event.userId.trim()) || event.userId.contains("|")
        || "@all".equalsIgnoreCase(event.userId) || blank(event.text)) {
      deliveries.record(event, Outcome.INVALID_EVENT);
      return false;
    }
    message.setToUser(event.userId);
    message.setContent(event.text);
    WxCpMessageSendResult result;
    try {
      result = wx.getMessageService().send(message);
    } catch (WxErrorException e) {
      deliveries.record(event, Outcome.UNKNOWN);
      throw e;
    } catch (RuntimeException e) {
      deliveries.record(event, Outcome.UNKNOWN);
      throw new WxErrorException(e);
    }
    if (result == null || result.getErrCode() == null) {
      deliveries.record(event, Outcome.UNKNOWN);
      return false;
    }
    boolean accepted = result.getErrCode() == 0 && blank(result.getInvalidUser()) && blank(result.getUnlicensedUser())
        && blank(result.getInvalidParty()) && blank(result.getInvalidTag());
    deliveries.record(event, accepted ? Outcome.ACCEPTED : Outcome.REJECTED);
    return accepted;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
