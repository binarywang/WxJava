package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenPcService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.result.WxOpenPcTicketResult;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台网站应用 PC OpenSDK 服务单元测试.
 */
public class WxOpenPcServiceImplTest {
  private static final String TOKEN_URL =
    "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=web-app&secret=web%2Bsecret";
  private static final String TICKET_URL_1 =
    "https://api.weixin.qq.com/cgi-bin/pcopensdk/ticket?access_token=token-1";
  private static final String TICKET_URL_2 =
    "https://api.weixin.qq.com/cgi-bin/pcopensdk/ticket?access_token=token-2";
  private static final String TICKET_BODY = "{\"ticket_type\":\"pcopensdk\"}";

  @Test
  public void testGetTicketWithAutoManagedTokenAndCache() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    when(openService.getWxOpenConfigStorage()).thenReturn(new WxOpenInMemoryConfigStorage());
    when(openService.get(TOKEN_URL, null)).thenReturn("{\"access_token\":\"token-1\",\"expires_in\":7200}");
    when(openService.post(TICKET_URL_1, TICKET_BODY))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"ticket\":\"secret-ticket-1\"}")
      .thenReturn("{\"ticket\":\"secret-ticket-2\"}");

    WxOpenPcService pcService = new WxOpenPcServiceImpl("web-app", "web+secret", openService);
    WxOpenPcTicketResult first = pcService.getTicket();
    WxOpenPcTicketResult second = pcService.getTicket();

    assertTrue(first.isSuccess());
    assertEquals(first.getTicket(), "secret-ticket-1");
    assertFalse(first.toString().contains("secret-ticket-1"));
    assertTrue(second.isSuccess());
    assertEquals(second.getTicket(), "secret-ticket-2");
    verify(openService, times(1)).get(TOKEN_URL, null);
    verify(openService, times(2)).post(TICKET_URL_1, TICKET_BODY);
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(TOKEN_URL));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(TICKET_URL_1));
  }

  @Test
  public void testGetTicketAutoRefreshesExpiredToken() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    when(openService.getWxOpenConfigStorage()).thenReturn(new WxOpenInMemoryConfigStorage());
    when(openService.get(TOKEN_URL, null))
      .thenReturn("{\"access_token\":\"token-1\",\"expires_in\":7200}")
      .thenReturn("{\"access_token\":\"token-2\",\"expires_in\":7200}");
    when(openService.post(TICKET_URL_1, TICKET_BODY))
      .thenThrow(new WxErrorException(new WxError(40001, "invalid credential")));
    when(openService.post(TICKET_URL_2, TICKET_BODY))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"ticket\":\"refreshed-ticket\"}");

    WxOpenPcService pcService = new WxOpenPcServiceImpl("web-app", "web+secret", openService);
    WxOpenPcTicketResult result = pcService.getTicket();

    assertTrue(result.isSuccess());
    assertEquals(result.getTicket(), "refreshed-ticket");
    verify(openService, times(2)).get(TOKEN_URL, null);
  }

  @Test
  public void testGetTicketWithExternalAccessToken() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    String url = "https://api.weixin.qq.com/cgi-bin/pcopensdk/ticket?access_token=ext%2Btok";
    when(openService.post(url, TICKET_BODY)).thenReturn("{\"ticket\":\"ext-ticket\"}");

    WxOpenPcService pcService = new WxOpenPcServiceImpl(openService);
    WxOpenPcTicketResult result = pcService.getTicket("ext+tok");

    assertTrue(result.isSuccess());
    assertEquals(result.getTicket(), "ext-ticket");
  }

  @Test
  public void testSanitizesSecretAndTicketOnFailure() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    when(openService.get(TOKEN_URL, null))
      .thenThrow(new WxErrorException(new WxError(40125, "invalid secret web+secret")));

    WxOpenPcService pcService = new WxOpenPcServiceImpl("web-app", "web+secret", openService);
    try {
      pcService.getAccessToken();
      fail("Expected token request failure");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40125);
      assertFalse(e.getMessage().contains("web+secret"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalStateException.class)
  public void testRequiresCredentialsForManagedAccessToken() throws Exception {
    new WxOpenPcServiceImpl(mock(WxOpenService.class)).getTicket();
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectsBlankExternalAccessToken() throws Exception {
    new WxOpenPcServiceImpl(mock(WxOpenService.class)).getTicket(" ");
  }

  @Test
  public void testConcurrentExpiredTokenRefreshesOnlyOnce() throws Exception {
    final int threads = 4;
    WxOpenService openService = mock(WxOpenService.class);
    when(openService.getWxOpenConfigStorage()).thenReturn(new WxOpenInMemoryConfigStorage());

    final AtomicInteger tokenCalls = new AtomicInteger(0);
    when(openService.get(TOKEN_URL, null)).thenAnswer(invocation -> {
      int count = tokenCalls.incrementAndGet();
      return count == 1
        ? "{\"access_token\":\"token-1\",\"expires_in\":7200}"
        : "{\"access_token\":\"token-2\",\"expires_in\":7200}";
    });

    final CountDownLatch allHitExpiredToken = new CountDownLatch(threads);
    when(openService.post(TICKET_URL_1, TICKET_BODY)).thenAnswer(invocation -> {
      allHitExpiredToken.countDown();
      assertTrue(allHitExpiredToken.await(5, TimeUnit.SECONDS));
      throw new WxErrorException(new WxError(40001, "invalid credential"));
    });
    when(openService.post(TICKET_URL_2, TICKET_BODY))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"ticket\":\"concurrent-ticket\"}");

    final WxOpenPcService pcService = new WxOpenPcServiceImpl("web-app", "web+secret", openService);
    ExecutorService executor = Executors.newFixedThreadPool(threads);
    try {
      final CountDownLatch startGate = new CountDownLatch(1);
      List<Future<WxOpenPcTicketResult>> futures = new ArrayList<>();
      for (int i = 0; i < threads; i++) {
        futures.add(executor.submit(new Callable<WxOpenPcTicketResult>() {
          @Override
          public WxOpenPcTicketResult call() throws Exception {
            assertTrue(startGate.await(5, TimeUnit.SECONDS));
            return pcService.getTicket();
          }
        }));
      }
      startGate.countDown();
      for (Future<WxOpenPcTicketResult> future : futures) {
        WxOpenPcTicketResult result = future.get(10, TimeUnit.SECONDS);
        assertTrue(result.isSuccess());
        assertEquals(result.getTicket(), "concurrent-ticket");
      }
    } finally {
      executor.shutdownNow();
    }

    assertEquals(tokenCalls.get(), 2);
    verify(openService, times(2)).get(TOKEN_URL, null);
    verify(openService, times(threads)).post(TICKET_URL_1, TICKET_BODY);
    verify(openService, times(threads)).post(TICKET_URL_2, TICKET_BODY);
  }
}
