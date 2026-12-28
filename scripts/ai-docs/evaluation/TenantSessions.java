package example;

/** Existing application session issuer. An OpenID is local to a tenant and its mini program. */
public interface TenantSessions {
  String issue(String tenant, String appId, String openId);
}
