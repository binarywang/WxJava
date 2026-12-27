package me.chanjar.weixin.qidian.config.impl;

import me.chanjar.weixin.common.enums.TicketType;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.Lock;

import static org.testng.Assert.*;

public class WxQidianDefaultConfigImplTicketTest {
  @Test
  public void testIndependentTicketsAndSerialization() throws Exception {
    WxQidianDefaultConfigImpl config = new WxQidianDefaultConfigImpl();
    Set<Lock> locks = new HashSet<>();
    for (TicketType type : TicketType.values()) {
      assertTrue(config.isTicketExpired(type));
      assertNotNull(config.getTicketLock(type));
      assertTrue(locks.add(config.getTicketLock(type)));
      config.updateTicket(type, type.name(), 3600);
      assertFalse(config.isTicketExpired(type));
    }
    assertSame(config.getTicketLock(TicketType.SDK), config.getSdkTicketLock());
    assertSame(config.getTicketLock(TicketType.WX_CARD), config.getCardApiTicketLock());
    assertEquals(config.getJsapiTicket(), "JSAPI");
    config.setTicket(TicketType.SDK, "updated");
    assertFalse(config.isTicketExpired(TicketType.SDK));
    config.expireTicket(TicketType.SDK);
    config.updateTicket(TicketType.WX_CARD, "card", 199);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
      out.writeObject(config);
    }
    try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
      WxQidianDefaultConfigImpl restored = (WxQidianDefaultConfigImpl) in.readObject();
      assertTrue(restored.isTicketExpired(TicketType.SDK));
      assertEquals(restored.getTicket(TicketType.SDK), "updated");
      assertTrue(restored.isTicketExpired(TicketType.WX_CARD));
      assertEquals(restored.getTicket(TicketType.WX_CARD), "card");
      assertFalse(restored.isTicketExpired(TicketType.JSAPI));
      assertEquals(restored.getTicket(TicketType.JSAPI), "JSAPI");
    }
  }

  @Test
  public void testDelegatingSubclass() {
    WxQidianDefaultConfigImpl config = new WxQidianDefaultConfigImpl() {
      @Override
      public String getJsapiTicket() {
        return getTicket(TicketType.JSAPI);
      }

      @Override
      public void setJsapiTicket(String value) {
        setTicket(TicketType.JSAPI, value);
      }

      @Override
      public Lock getJsapiTicketLock() {
        return getTicketLock(TicketType.JSAPI);
      }
    };
    config.setJsapiTicket("one");
    assertEquals(config.getJsapiTicket(), "one");
    config.updateTicket(TicketType.JSAPI, "two", 3600);
    assertEquals(config.getJsapiTicket(), "two");
    assertNotNull(config.getJsapiTicketLock());
  }
}
