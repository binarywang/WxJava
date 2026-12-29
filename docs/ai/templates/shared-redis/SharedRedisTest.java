package example.wxjava;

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

import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class SharedRedisTest {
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

  private static WxMpConfigStorage install(WxMpService mp, Store store, String prefix, String app) {
    String secret = "mock-" + app;
    WxMpConfigStorage[] installed = new WxMpConfigStorage[1];
    doAnswer(call -> {
      WxMpConfigStorage config = call.getArgument(0);
      assertTrue(config instanceof WxMpRedisConfigImpl);
      assertEquals(config.getAppId(), app);
      assertEquals(config.getSecret(), secret);
      assertEquals(((WxMpRedisConfigImpl) config).getKeyPrefix(), prefix);
      assertSame(((WxMpRedisConfigImpl) config).getRedisOps(), store);
      installed[0] = config;
      return null;
    }).when(mp).setWxMpConfigStorage(any());
    SharedRedisService.install(mp, store, prefix, app, secret);
    assertNotNull(installed[0]);
    return installed[0];
  }

  @Test
  public void validatesBeforeAcquiringLocks() {
    WxMpService mp = mock(WxMpService.class);
    WxRedisOps redis = mock(WxRedisOps.class);
    for (String blank : new String[]{null, "", "  "}) {
      assertThrows(IllegalArgumentException.class,
          () -> SharedRedisService.install(mp, redis, blank, "north", "mock-secret"));
      assertThrows(IllegalArgumentException.class,
          () -> SharedRedisService.install(mp, redis, "wx:prod", blank, "mock-secret"));
      assertThrows(IllegalArgumentException.class,
          () -> SharedRedisService.install(mp, redis, "wx:prod", "north", blank));
    }
    assertThrows(IllegalArgumentException.class,
        () -> SharedRedisService.install(mp, null, "wx:prod", "north", "mock-secret"));
    assertThrows(IllegalArgumentException.class,
        () -> SharedRedisService.install(null, redis, "wx:prod", "north", "mock-secret"));
    verify(mp, never()).setWxMpConfigStorage(isA(WxMpRedisConfigImpl.class));
    verifyNoInteractions(mp, redis);
  }

  @Test
  public void failsWithoutInstallingLocalFallback() {
    WxMpService mp = mock(WxMpService.class);
    WxRedisOps redis = mock(WxRedisOps.class);
    when(redis.getLock(anyString())).thenThrow(new IllegalStateException());
    assertThrows(IllegalStateException.class,
        () -> SharedRedisService.install(mp, redis, "wx:prod", "north", "mock-secret"));
    verify(redis).getLock(anyString());
    verify(mp, never()).setWxMpConfigStorage(isA(WxMpRedisConfigImpl.class));
    verifyNoInteractions(mp);
  }

  @Test
  public void sharesOnlyWithinOneEnvironmentAndAccount() {
    Store store = spy(new Store());
    WxMpService mp = mock(WxMpService.class);
    WxMpConfigStorage first = install(mp, store, "wx:prod", "north");
    WxMpConfigStorage peer = install(mock(WxMpService.class), store, "wx:prod", "north");
    WxMpConfigStorage other = install(mock(WxMpService.class), store, "wx:prod", "south");
    WxMpConfigStorage test = install(mock(WxMpService.class), store, "wx:test", "north");
    verify(mp).setWxMpConfigStorage(isA(WxMpRedisConfigImpl.class));
    verifyNoMoreInteractions(mp);
    assertEquals(first.getAppId(), "north");
    verify(store, atLeastOnce()).getLock(anyString());
    verifyNoMoreInteractions(store);
    assertNotSame(first, peer);
    assertSame(first.getAccessTokenLock(), peer.getAccessTokenLock());
    first.updateAccessToken("mock-token", 7200);
    assertEquals(peer.getAccessToken(), "mock-token");
    assertFalse(peer.isAccessTokenExpired());
    for (WxMpConfigStorage isolated : new WxMpConfigStorage[]{other, test}) {
      assertNull(isolated.getAccessToken());
      assertNotSame(first.getAccessTokenLock(), isolated.getAccessTokenLock());
    }
    peer.expireAccessToken();
    assertTrue(first.isAccessTokenExpired());
    assertNull(first.getAccessToken());
  }

  @Test
  public void isolatesTicketTypesAndLocks() {
    Store store = spy(new Store());
    WxMpService mp = mock(WxMpService.class);
    WxMpConfigStorage first = install(mp, store, "wx:prod", "north");
    WxMpConfigStorage peer = install(mock(WxMpService.class), store, "wx:prod", "north");
    WxMpConfigStorage other = install(mock(WxMpService.class), store, "wx:prod", "south");
    WxMpConfigStorage test = install(mock(WxMpService.class), store, "wx:test", "north");
    verify(mp).setWxMpConfigStorage(isA(WxMpRedisConfigImpl.class));
    verifyNoMoreInteractions(mp);
    assertEquals(first.getAppId(), "north");
    for (TicketType type : TicketType.values()) {
      first.updateTicket(type, "mock-" + type, 7200);
      assertSame(first.getTicketLock(type), peer.getTicketLock(type));
      assertNotSame(first.getTicketLock(type), peer.getAccessTokenLock());
    }
    for (WxMpConfigStorage isolated : new WxMpConfigStorage[]{other, test}) {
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
  }
}
