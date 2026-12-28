package example;

/** Deployment settings for one official account. */
public final class MpAccount {
  public final String redisPrefix;
  public final String appId;
  public final String secret;

  public MpAccount(String redisPrefix, String appId, String secret) {
    this.redisPrefix = redisPrefix;
    this.appId = appId;
    this.secret = secret;
  }
}
