package example;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import me.chanjar.weixin.common.enums.TicketType;
import me.chanjar.weixin.common.redis.BaseWxRedisOps;
import me.chanjar.weixin.common.redis.WxRedisOps;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.config.impl.WxMpRedisConfigImpl;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class SharedTokensAcceptance {
  /** A deterministic snapshot of Redis values, TTLs and named locks. */
  private static class Store extends BaseWxRedisOps {
    final Map<String, String> values = new HashMap<>();
    final Map<String, Long> seconds = new HashMap<>();
    final Map<String, Lock> locks = new HashMap<>();

    public String getValue(String key) {
      return values.get(key);
    }

    public void setValue(String key, String value, int ttl, TimeUnit unit) {
      values.put(key, value);
      seconds.put(key, unit.toSeconds(ttl));
    }

    public Long getExpire(String key) {
      return seconds.getOrDefault(key, -2L);
    }

    public void expire(String key, int ttl, TimeUnit unit) {
      assertEquals(ttl, 0);
      values.remove(key);
      seconds.remove(key);
    }

    public Lock getLock(String key) {
      return locks.computeIfAbsent(key, ignored -> new ReentrantLock());
    }
  }

  private static WxMpConfigStorage install(Store store, String prefix, String app) {
    WxMpService mp = mock(WxMpService.class);
    MpAccount account = new MpAccount(prefix, app, "mock-" + app);
    WxMpConfigStorage[] installed = new WxMpConfigStorage[1];
    doAnswer(call -> {
      WxMpConfigStorage config = call.getArgument(0);
      assertTrue(config instanceof WxMpRedisConfigImpl);
      assertEquals(config.getAppId(), app);
      assertEquals(config.getSecret(), account.secret);
      assertEquals(((WxMpRedisConfigImpl) config).getKeyPrefix(), prefix);
      assertSame(((WxMpRedisConfigImpl) config).getRedisOps(), store);
      installed[0] = config;
      return null;
    }).when(mp).setWxMpConfigStorage(any());
    SharedTokensAdapter.install(mp, store, account);
    assertNotNull(installed[0]);
    verify(mp).setWxMpConfigStorage(installed[0]);
    verifyNoMoreInteractions(mp);
    return installed[0];
  }

  private static void invalid(WxRedisOps redis, MpAccount account) {
    WxMpService mp = mock(WxMpService.class);
    IllegalArgumentException error = expectThrows(IllegalArgumentException.class,
        () -> SharedTokensAdapter.install(mp, redis, account));
    assertFalse(String.valueOf(error.getMessage()).contains("mock-secret"));
    verifyNoInteractions(mp);
    if (redis != null) {
      verifyNoInteractions(redis);
    }
  }

  public static void main(String[] args) {
    for (String blank : new String[]{null, "", "  "}) {
      invalid(mock(WxRedisOps.class), new MpAccount(blank, "north", "mock-secret"));
      invalid(mock(WxRedisOps.class), new MpAccount("wx:prod", blank, "mock-secret"));
      invalid(mock(WxRedisOps.class), new MpAccount("wx:prod", "north", blank));
    }
    invalid(mock(WxRedisOps.class), null);
    MpAccount valid = new MpAccount("wx:prod", "north", "mock-secret");
    invalid(null, valid);
    WxRedisOps unavailable = mock(WxRedisOps.class);
    WxMpService mp = mock(WxMpService.class);
    IllegalStateException failure = new IllegalStateException("mock");
    when(unavailable.getLock(anyString())).thenThrow(failure);
    assertSame(expectThrows(IllegalStateException.class,
        () -> SharedTokensAdapter.install(mp, unavailable, valid)), failure);
    verify(unavailable).getLock(anyString());
    verifyNoInteractions(mp);

    Store store = spy(new Store());
    WxMpConfigStorage first = install(store, "wx:prod", "north");
    WxMpConfigStorage peer = install(store, "wx:prod", "north");
    WxMpConfigStorage other = install(store, "wx:prod", "south");
    WxMpConfigStorage test = install(store, "wx:test", "north");
    verify(store, atLeastOnce()).getLock(anyString());
    verifyNoMoreInteractions(store);
    assertNotSame(first, peer);
    assertSame(first.getAccessTokenLock(), peer.getAccessTokenLock());
    first.updateAccessToken("mock-token", 7200);
    assertEquals(peer.getAccessToken(), "mock-token");
    assertFalse(peer.isAccessTokenExpired());
    for (TicketType type : TicketType.values()) {
      first.updateTicket(type, "mock-" + type, 7200);
      assertSame(first.getTicketLock(type), peer.getTicketLock(type));
      assertNotSame(first.getTicketLock(type), peer.getAccessTokenLock());
    }
    for (WxMpConfigStorage isolated : new WxMpConfigStorage[]{other, test}) {
      assertNull(isolated.getAccessToken());
      assertNotSame(first.getAccessTokenLock(), isolated.getAccessTokenLock());
      for (TicketType type : TicketType.values()) {
        assertNull(isolated.getTicket(type));
        assertNotSame(first.getTicketLock(type), isolated.getTicketLock(type));
      }
    }
    for (TicketType type : TicketType.values()) {
      assertEquals(peer.getTicket(type), "mock-" + type);
      assertFalse(peer.isTicketExpired(type));
      peer.expireTicket(type);
      assertTrue(first.isTicketExpired(type));
    }
    peer.expireAccessToken();
    assertTrue(first.isAccessTokenExpired());
    assertNull(first.getAccessToken());
  }
}
