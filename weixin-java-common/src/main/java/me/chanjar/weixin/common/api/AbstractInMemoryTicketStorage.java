package me.chanjar.weixin.common.api;

import me.chanjar.weixin.common.enums.TicketType;

import java.util.concurrent.locks.Lock;

/**
 * 公众号与企点共用的内存票据管理。字段仍由各配置类持有，以保持序列化布局和子类访问方式。
 */
public abstract class AbstractInMemoryTicketStorage {
  /** @return JSAPI 票据 */
  public abstract String getJsapiTicket();

  /** @param value JSAPI 票据 */
  public abstract void setJsapiTicket(String value);

  /** @return JSAPI 票据过期时间（毫秒时间戳） */
  public abstract long getJsapiTicketExpiresTime();

  /** @param value JSAPI 票据过期时间（毫秒时间戳） */
  public abstract void setJsapiTicketExpiresTime(long value);

  /** @return JSAPI 票据刷新锁 */
  public abstract Lock getJsapiTicketLock();

  /** @return SDK 票据 */
  public abstract String getSdkTicket();

  /** @param value SDK 票据 */
  public abstract void setSdkTicket(String value);

  /** @return SDK 票据过期时间（毫秒时间戳） */
  public abstract long getSdkTicketExpiresTime();

  /** @param value SDK 票据过期时间（毫秒时间戳） */
  public abstract void setSdkTicketExpiresTime(long value);

  /** @return SDK 票据刷新锁 */
  public abstract Lock getSdkTicketLock();

  /** @return 微信卡券 票据 */
  public abstract String getCardApiTicket();

  /** @param value 微信卡券 票据 */
  public abstract void setCardApiTicket(String value);

  /** @return 微信卡券 票据过期时间（毫秒时间戳） */
  public abstract long getCardApiTicketExpiresTime();

  /** @param value 微信卡券 票据过期时间（毫秒时间戳） */
  public abstract void setCardApiTicketExpiresTime(long value);

  /** @return 微信卡券 票据刷新锁 */
  public abstract Lock getCardApiTicketLock();

  /**
   * @param type 票据类型
   * @return 当前票据，未设置时为 null
   */
  public String getTicket(TicketType type) {
    switch (type) {
      case JSAPI:
        return getJsapiTicket();
      case SDK:
        return getSdkTicket();
      case WX_CARD:
        return getCardApiTicket();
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
        setJsapiTicket(ticket);
        break;
      case SDK:
        setSdkTicket(ticket);
        break;
      case WX_CARD:
        setCardApiTicket(ticket);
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
        return getJsapiTicketLock();
      case SDK:
        return getSdkTicketLock();
      case WX_CARD:
        return getCardApiTicketLock();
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
        return System.currentTimeMillis() > getJsapiTicketExpiresTime();
      case SDK:
        return System.currentTimeMillis() > getSdkTicketExpiresTime();
      case WX_CARD:
        return System.currentTimeMillis() > getCardApiTicketExpiresTime();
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
        setJsapiTicketExpiresTime(timestamp);
        break;
      case SDK:
        setSdkTicketExpiresTime(timestamp);
        break;
      case WX_CARD:
        setCardApiTicketExpiresTime(timestamp);
        break;
      default:
    }
  }
}
