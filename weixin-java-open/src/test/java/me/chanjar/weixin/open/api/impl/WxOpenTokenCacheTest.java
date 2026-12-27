package me.chanjar.weixin.open.api.impl;

import org.testng.annotations.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;

import static org.testng.Assert.*;

public class WxOpenTokenCacheTest {
  @Test
  public void testExplicitExpiryRemovesEntries() {
    WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
    config.updateAuthorizerAccessToken("app", "sample", 7200);
    config.updateJsapiTicket("app", "sample", 7200);
    config.updateCardApiTicket("app", "sample", 7200);
    config.expireAuthorizerAccessToken("app");
    config.expireJsapiTicket("app");
    config.expireCardApiTicket("app");
    assertTrue(config.getAuthorizerAccessTokens().isEmpty());
    assertTrue(config.getJsapiTickets().isEmpty());
    assertTrue(config.getCardApiTickets().isEmpty());
  }

  @Test
  public void testExpiredReadsReleaseEntries() {
    WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
    config.setAuthorizerRefreshToken("app", "permanent");
    config.updateJsapiTicket("unused", "old", 1);
    assertNull(config.getJsapiTicket("unused"));
    assertTrue(config.getJsapiTickets().isEmpty());
  }

  @Test
  public void testPermanentUpdateClearsPreviousDeadline() {
    WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
    config.setAuthorizerRefreshToken("app", "permanent");
    config.updateCardApiTicket("app", "old", 1);
    config.updateCardApiTicket("app", "current", -1);
    assertEquals(config.getCardApiTicket("app"), "current");
  }

  @Test
  public void testWriteSweepsAbandonedEntries() throws Exception {
    WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
    config.setAuthorizerRefreshToken("app", "permanent");
    config.updateAuthorizerAccessToken("old", "sample", 1);
    config.updateJsapiTicket("old", "sample", 1);
    config.updateCardApiTicket("old", "sample", 1);
    config.updateJsapiTicket("live", "current", 7200);
    assertTrue(config.getJsapiTickets().containsKey("old"));

    Field next = WxOpenInMemoryConfigStorage.class.getDeclaredField("nextTokenCleanup");
    next.setAccessible(true);
    ((AtomicLong) next.get(config)).set(0);
    config.updateAuthorizerAccessToken("live", "new", 7200);
    assertFalse(config.getAuthorizerAccessTokens().containsKey("old"));
    assertFalse(config.getJsapiTickets().containsKey("old"));
    assertTrue(config.getCardApiTickets().isEmpty());
    assertEquals(config.getJsapiTicket("live"), "current");
    assertEquals(config.getAuthorizerAccessToken("live"), "new");
    assertEquals(config.getAuthorizerRefreshToken("app"), "permanent");
  }
}
