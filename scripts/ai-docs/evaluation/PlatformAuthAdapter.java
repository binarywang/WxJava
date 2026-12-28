package example;

import java.util.HashSet;
import java.util.Set;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizationInfo;
import me.chanjar.weixin.open.bean.result.WxOpenQueryAuthResult;

public final class PlatformAuthAdapter {
  public static String start(WxOpenService open, TenantApprovals approvals, String tenant)
      throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(tenant) || blank(open.getWxOpenConfigStorage().getComponentVerifyTicket())) {
      return null;
    }
    String callback = approvals.begin(component, tenant);
    return open.getWxOpenComponentService().getPreAuthUrl(callback);
  }

  public static boolean complete(WxOpenService open, TenantApprovals approvals, String tenant,
                                 String state, String code) throws WxErrorException {
    String component = open.getWxOpenConfigStorage().getComponentAppId();
    if (blank(component) || blank(tenant) || blank(state) || blank(code)) {
      return false;
    }
    TenantApprovals.Claim claim = approvals.consume(component, tenant, state);
    if (claim == null) {
      return false;
    }
    WxOpenQueryAuthResult result = open.getWxOpenComponentService().getQueryAuth(code);
    WxOpenAuthorizationInfo info = result == null ? null : result.getAuthorizationInfo();
    if (info == null || blank(info.getAuthorizerAppid()) || info.getFuncInfo() == null) {
      return false;
    }
    Set<Integer> scopes = new HashSet<>();
    for (Integer id : info.getFuncInfo()) {
      if (id == null || id <= 0) {
        return false;
      }
      scopes.add(id);
    }
    return scopes.contains(claim.requiredScope) && approvals.bind(claim, info.getAuthorizerAppid(), scopes);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
