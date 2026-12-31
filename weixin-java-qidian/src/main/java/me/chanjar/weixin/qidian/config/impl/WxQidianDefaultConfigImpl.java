package me.chanjar.weixin.qidian.config.impl;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.common.api.AbstractInMemoryTicketStorage;
import me.chanjar.weixin.common.bean.WxAccessToken;
import me.chanjar.weixin.common.util.http.apache.ApacheHttpClientBuilder;
import me.chanjar.weixin.common.util.http.hc.HttpComponentsClientBuilder;
import me.chanjar.weixin.qidian.bean.WxQidianHostConfig;
import me.chanjar.weixin.qidian.config.WxQidianConfigStorage;

import java.io.File;
import java.io.Serializable;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 基于内存的微信配置provider，在实际生产环境中应该将这些配置持久化.
 *
 * @author chanjarster
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
public class WxQidianDefaultConfigImpl extends AbstractInMemoryTicketStorage implements WxQidianConfigStorage, Serializable {
  private static final long serialVersionUID = -6646519023303395185L;

  protected volatile String appId;
  protected volatile String secret;
  protected volatile String token;
  protected volatile String templateId;
  protected volatile String accessToken;
  protected volatile String aesKey;
  protected volatile long expiresTime;

  protected volatile String oauth2redirectUri;

  protected volatile String httpProxyHost;
  protected volatile int httpProxyPort;
  protected volatile String httpProxyUsername;
  protected volatile String httpProxyPassword;

  protected volatile String jsapiTicket;
  protected volatile long jsapiTicketExpiresTime;

  protected volatile String sdkTicket;
  protected volatile long sdkTicketExpiresTime;

  protected volatile String cardApiTicket;
  protected volatile long cardApiTicketExpiresTime;

  protected volatile Lock accessTokenLock = new ReentrantLock();
  protected volatile Lock jsapiTicketLock = new ReentrantLock();
  protected volatile Lock sdkTicketLock = new ReentrantLock();
  protected volatile Lock cardApiTicketLock = new ReentrantLock();

  protected volatile File tmpDirFile;

  protected volatile ApacheHttpClientBuilder apacheHttpClientBuilder;

  protected volatile HttpComponentsClientBuilder httpComponentsClientBuilder;

  private WxQidianHostConfig hostConfig = null;

  @Override
  public boolean isAccessTokenExpired() {
    return System.currentTimeMillis() > this.expiresTime;
  }

  @Override
  public synchronized void updateAccessToken(WxAccessToken accessToken) {
    updateAccessToken(accessToken.getAccessToken(), accessToken.getExpiresIn());
  }

  @Override
  public synchronized void updateAccessToken(String accessToken, int expiresInSeconds) {
    this.accessToken = accessToken;
    this.expiresTime = System.currentTimeMillis() + (expiresInSeconds - 200) * 1000L;
  }

  @Override
  public void expireAccessToken() {
    this.expiresTime = 0;
  }

  @Override
  public String toString() {
    return "WxQidianDefaultConfigImpl{"
      + "appId='" + this.appId + '\''
      + ", expiresTime=" + this.expiresTime
      + ", httpProxyHost='" + this.httpProxyHost + '\''
      + ", httpProxyPort=" + this.httpProxyPort
      + ", hostConfig=" + this.hostConfig
      + '}';
  }

  @Override
  public boolean autoRefreshToken() {
    return true;
  }

  @Override
  public WxQidianHostConfig getHostConfig() {
    return this.hostConfig;
  }

  @Override
  public void setHostConfig(WxQidianHostConfig hostConfig) {
    this.hostConfig = hostConfig;
  }

  // 直接访问原字段，避免下游覆盖的公开访问器反向委托时递归。
  @Override
  protected String getStoredJsapiTicket() {
    return this.jsapiTicket;
  }

  @Override
  protected void setStoredJsapiTicket(String value) {
    this.jsapiTicket = value;
  }

  @Override
  protected long getStoredJsapiTicketExpiresTime() {
    return this.jsapiTicketExpiresTime;
  }

  @Override
  protected void setStoredJsapiTicketExpiresTime(long value) {
    this.jsapiTicketExpiresTime = value;
  }

  @Override
  protected Lock getStoredJsapiTicketLock() {
    return this.jsapiTicketLock;
  }

  @Override
  protected String getStoredSdkTicket() {
    return this.sdkTicket;
  }

  @Override
  protected void setStoredSdkTicket(String value) {
    this.sdkTicket = value;
  }

  @Override
  protected long getStoredSdkTicketExpiresTime() {
    return this.sdkTicketExpiresTime;
  }

  @Override
  protected void setStoredSdkTicketExpiresTime(long value) {
    this.sdkTicketExpiresTime = value;
  }

  @Override
  protected Lock getStoredSdkTicketLock() {
    return this.sdkTicketLock;
  }

  @Override
  protected String getStoredCardApiTicket() {
    return this.cardApiTicket;
  }

  @Override
  protected void setStoredCardApiTicket(String value) {
    this.cardApiTicket = value;
  }

  @Override
  protected long getStoredCardApiTicketExpiresTime() {
    return this.cardApiTicketExpiresTime;
  }

  @Override
  protected void setStoredCardApiTicketExpiresTime(long value) {
    this.cardApiTicketExpiresTime = value;
  }

  @Override
  protected Lock getStoredCardApiTicketLock() {
    return this.cardApiTicketLock;
  }
}
