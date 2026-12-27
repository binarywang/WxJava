package me.chanjar.weixin.common.api;

import me.chanjar.weixin.common.enums.TicketType;

import java.util.concurrent.locks.Lock;

/**
 * 公众号与企点共用的内存票据管理。字段仍由各配置类持有，以保持序列化布局和子类访问方式。
 */
public abstract class AbstractInMemoryTicketStorage {
  /** @return JSAPI 票据 */
  protected abstract String getStoredJsapiTicket();

  /** @param value JSAPI 票据 */
  protected abstract void setStoredJsapiTicket(String value);

  /** @return JSAPI 票据过期时间（毫秒时间戳） */
  protected abstract long getStoredJsapiTicketExpiresTime();

  /** @param value JSAPI 票据过期时间（毫秒时间戳） */
  protected abstract void setStoredJsapiTicketExpiresTime(long value);

  /** @return JSAPI 票据刷新锁 */
  protected abstract Lock getStoredJsapiTicketLock();

  /** @return SDK 票据 */
  protected abstract String getStoredSdkTicket();

  /** @param value SDK 票据 */
  protected abstract void setStoredSdkTicket(String value);

  /** @return SDK 票据过期时间（毫秒时间戳） */
  protected abstract long getStoredSdkTicketExpiresTime();

  /** @param value SDK 票据过期时间（毫秒时间戳） */
  protected abstract void setStoredSdkTicketExpiresTime(long value);

  /** @return SDK 票据刷新锁 */
  protected abstract Lock getStoredSdkTicketLock();

  /** @return 微信卡券 票据 */
  protected abstract String getStoredCardApiTicket();

  /** @param value 微信卡券 票据 */
  protected abstract void setStoredCardApiTicket(String value);

  /** @return 微信卡券 票据过期时间（毫秒时间戳） */
  protected abstract long getStoredCardApiTicketExpiresTime();

  /** @param value 微信卡券 票据过期时间（毫秒时间戳） */
  protected abstract void setStoredCardApiTicketExpiresTime(long value);

  /** @return 微信卡券 票据刷新锁 */
  protected abstract Lock getStoredCardApiTicketLock();

  /**
   * @param type 票据类型
   * @return 当前票据，未设置时为 null
   */
  public String getTicket(TicketType type) {
    switch (type) {
      case JSAPI:
        return getStoredJsapiTicket();
      case SDK:
        return getStoredSdkTicket();
      case WX_CARD:
        return getStoredCardApiTicket();
      default:
        return null;
    }
  }

  /**
   * 仅替换票据，不改变过期时间。
   * @param type 票据类型
   * @param ticket 票据值
   */
  public void setTicket(TicketType type, String ticket) {
    writeTicket(type, ticket);
  }

  private void writeTicket(TicketType type, String ticket) {
    switch (type) {
      case JSAPI:
        setStoredJsapiTicket(ticket);
        break;
      case SDK:
        setStoredSdkTicket(ticket);
        break;
      case WX_CARD:
        setStoredCardApiTicket(ticket);
        break;
      default:
    }
  }

  /**
   * @param type 票据类型
   * @return 对应的刷新锁
   */
  public Lock getTicketLock(TicketType type) {
    switch (type) {
      case JSAPI:
        return getStoredJsapiTicketLock();
      case SDK:
        return getStoredSdkTicketLock();
      case WX_CARD:
        return getStoredCardApiTicketLock();
      default:
        return null;
    }
  }

  /**
   * @param type 票据类型
   * @return 当前时间超过票据有效期时返回 true
   */
  public boolean isTicketExpired(TicketType type) {
    switch (type) {
      case JSAPI:
        return System.currentTimeMillis() > getStoredJsapiTicketExpiresTime();
      case SDK:
        return System.currentTimeMillis() > getStoredSdkTicketExpiresTime();
      case WX_CARD:
        return System.currentTimeMillis() > getStoredCardApiTicketExpiresTime();
      default:
        return false;
    }
  }

  /**
   * 更新票据，并预留 200 秒刷新时间。
   * @param type 票据类型
   * @param ticket 票据值
   * @param expiresInSeconds 有效期（秒）
   */
  public synchronized void updateTicket(TicketType type, String ticket, int expiresInSeconds) {
    writeTicket(type, ticket);
    setExpiration(type, System.currentTimeMillis() + (expiresInSeconds - 200) * 1000L);
  }

  /**
   * 使票据立即过期，保留原值。
   * @param type 票据类型
   */
  public void expireTicket(TicketType type) {
    setExpiration(type, 0L);
  }

  private void setExpiration(TicketType type, long timestamp) {
    switch (type) {
      case JSAPI:
        setStoredJsapiTicketExpiresTime(timestamp);
        break;
      case SDK:
        setStoredSdkTicketExpiresTime(timestamp);
        break;
      case WX_CARD:
        setStoredCardApiTicketExpiresTime(timestamp);
        break;
      default:
    }
  }
}
