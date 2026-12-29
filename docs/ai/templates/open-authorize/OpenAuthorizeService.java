package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizationInfo;
import me.chanjar.weixin.open.bean.result.WxOpenQueryAuthResult;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.HashSet;
import java.util.Set;

@Service
public class OpenAuthorizeService {
  public interface Approvals {
    // 从会话确认管理员和租户，保存短期随机 state 与所需权限，拒绝时返回 null。
    String begin(String component, String session);
    // 服务端白名单中的固定 HTTPS 回调地址，不含查询串。
    URI callback();
    // 原子核对平台、当前租户、管理员、会话和有效期，一次性消费，失败返回 null。
    Claim consume(String component, String session, String state);
    // 事务内复核权限、申请版本与授权方归属，冲突时保留原绑定。
    boolean bind(Claim claim, String appId, Set<Integer> scopes);
  }

  public interface Claim {
    int requiredScope();
  }

  private final WxOpenService open;
  private final Approvals approvals;

  public OpenAuthorizeService(WxOpenService open, Approvals approvals) {
    this.open = open;
    this.approvals = approvals;
  }

  public URI start(String session) throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(session) || blank(open.getWxOpenConfigStorage().getComponentVerifyTicket())) {
      return null;
    }
    URI callback = approvals.callback();
    if (callback == null || !"https".equalsIgnoreCase(callback.getScheme()) || callback.getHost() == null
        || callback.getUserInfo() != null || callback.getRawQuery() != null || callback.getRawFragment() != null) {
      return null;
    }
    String state = approvals.begin(component, session);
    if (state == null || !state.matches("[A-Za-z0-9_-]{22,128}")) {
      return null;
    }
    String url = open.getWxOpenComponentService().getPreAuthUrl(callback.toASCIIString() + "?state=" + state);
    return blank(url) ? null : URI.create(url);
  }

  public boolean complete(String session, String state, String code) throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(session) || blank(state) || blank(code)) {
      return false;
    }
    Claim claim = approvals.consume(component, session, state);
    if (claim == null || claim.requiredScope() <= 0) {
      return false;
    }
    WxOpenQueryAuthResult result = open.getWxOpenComponentService().getQueryAuth(code);
    WxOpenAuthorizationInfo info = result == null ? null : result.getAuthorizationInfo();
    if (info == null || blank(info.getAuthorizerAppid()) || info.getFuncInfo() == null) {
      return false;
    }
    Set<Integer> scopes = new HashSet<>();
    for (Integer scope : info.getFuncInfo()) {
      if (scope == null || scope <= 0) {
        return false;
      }
      scopes.add(scope);
    }
    return scopes.contains(claim.requiredScope()) && approvals.bind(claim, info.getAuthorizerAppid(), scopes);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
