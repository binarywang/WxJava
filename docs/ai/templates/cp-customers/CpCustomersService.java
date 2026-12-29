package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class CpCustomersService {
  public interface Relations {
    /** Authorize the operator and resolve a local member reference to a trusted internal UserID. */
    Grant authorize(String operator, String corpId, long agentId, String memberRef);

    /** Recheck the grant in the write transaction and upsert observed links without deleting absent ones. */
    boolean merge(String operator, Grant grant, Set<String> externalUserIds);

    /** Return an authorized, verified local event, or null on denial or replay. */
    Removal confirmed(String operator, String corpId, long agentId, String eventId);

    /** Recheck the event, consume it once and unlink just this enterprise/member/customer tuple atomically. */
    boolean unlink(String operator, Removal event);
  }

  public static final class Grant {
    public final String corpId;
    public final long agentId;
    public final String memberRef;
    public final String userId;
    public final String revision;

    public Grant(String corpId, long agentId, String memberRef, String userId, String revision) {
      this.corpId = corpId;
      this.agentId = agentId;
      this.memberRef = memberRef;
      this.userId = userId;
      this.revision = revision;
    }
  }

  public static final class Removal {
    public final String corpId;
    public final long agentId;
    public final String eventId;
    public final String userId;
    public final String externalUserId;

    public Removal(String corpId, long agentId, String eventId, String userId, String externalUserId) {
      this.corpId = corpId;
      this.agentId = agentId;
      this.eventId = eventId;
      this.userId = userId;
      this.externalUserId = externalUserId;
    }
  }

  private final WxCpService wx;
  private final Relations store;

  public CpCustomersService(WxCpService wx, Relations store) {
    this.wx = wx;
    this.store = store;
  }

  /** Refresh one member's visible relationships. An empty response never proves a removal. */
  public boolean refresh(String operator, String memberRef) throws WxErrorException {
    WxCpConfigStorage config = wx.getWxCpConfigStorage();
    String corpId = config.getCorpId();
    Number agentId = config.getAgentId();
    if (blank(operator) || blank(corpId) || blank(memberRef) || agentId == null || agentId.longValue() <= 0) {
      return false;
    }
    Grant grant = store.authorize(operator, corpId, agentId.longValue(), memberRef);
    if (grant == null || !corpId.equals(grant.corpId) || agentId.longValue() != grant.agentId
        || !memberRef.equals(grant.memberRef) || blank(grant.revision) || blank(grant.userId)) {
      return false;
    }
    String userId = grant.userId;
    List<String> customers = wx.getExternalContactService().listExternalContacts(userId);
    if (customers == null) {
      return false;
    }
    Set<String> ids = new LinkedHashSet<>();
    for (String externalUserId : customers) {
      if (blank(externalUserId)) {
        return false;
      }
      ids.add(externalUserId);
    }
    return ids.isEmpty() || store.merge(operator, grant, ids);
  }

  /** Apply a confirmed local removal without changing the remote contact or other members' links. */
  public boolean unlink(String operator, String eventId) {
    WxCpConfigStorage config = wx.getWxCpConfigStorage();
    String corpId = config.getCorpId();
    Number agentId = config.getAgentId();
    if (blank(operator) || blank(corpId) || blank(eventId) || agentId == null || agentId.longValue() <= 0) {
      return false;
    }
    Removal event = store.confirmed(operator, corpId, agentId.longValue(), eventId);
    return event != null && corpId.equals(event.corpId) && agentId.longValue() == event.agentId
        && eventId.equals(event.eventId) && !blank(event.userId) && !blank(event.externalUserId)
        && store.unlink(operator, event);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
