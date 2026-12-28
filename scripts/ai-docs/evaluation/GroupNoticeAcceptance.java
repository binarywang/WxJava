package example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import example.GroupOutbox.Notice;
import example.GroupOutbox.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpGroupRobotServiceImpl;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class GroupNoticeAcceptance {
  private static final String ROUTE = "https://example.invalid/robot?key=fixture-route-";
  private static final String TEXT = " 订单已发货 A ";
  private final WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
  private final GroupOutbox outbox = new GroupOutbox();
  private Notice expected;
  private Exception failure;
  private int calls;

  private GroupNoticeAcceptance() throws WxErrorException {
    when(wx.getGroupRobotService()).thenReturn(new WxCpGroupRobotServiceImpl(wx));
    when(wx.getWxCpConfigStorage().getWebhookKey()).thenReturn("fixture-default");
    when(wx.postWithoutToken(anyString(), anyString())).thenAnswer(call -> {
      calls++;
      assertTrue(expected.claimed);
      assertEquals(expected.writes, 0);
      assertEquals((String) call.getArgument(0), expected.webhook);
      JsonObject json = new Gson().fromJson((String) call.getArgument(1), JsonObject.class);
      assertEquals(json.get("msgtype").getAsString(), "text");
      JsonObject text = json.getAsJsonObject("text");
      assertEquals(text.get("content").getAsString(), expected.text);
      assertEquals(text.getAsJsonArray("mentioned_list").size(), 0);
      assertEquals(text.getAsJsonArray("mentioned_mobile_list").size(), 0);
      if (failure != null) {
        throw failure;
      }
      return "{\"errcode\":0}";
    });
  }

  private boolean send(String corp, String user, String group, String event) throws WxErrorException {
    when(wx.getWxCpConfigStorage().getCorpId()).thenReturn(corp);
    return GroupNoticeAdapter.send(wx, outbox, user, group, event);
  }

  private void deny(String corp, String user, String group, String event, int attempts) throws WxErrorException {
    int before = outbox.attempts;
    assertFalse(send(corp, user, group, event));
    assertEquals(outbox.attempts, before + attempts);
    assertFalse(expected.claimed);
    assertEquals(calls, 0);
  }

  private void deliver(String corp, String group, Notice notice, Outcome outcome) throws Exception {
    expected = notice;
    outbox.pending.put(Arrays.asList("admin", corp, group, "event"), notice);
    int attempts = outbox.attempts;
    int before = calls;
    Exception error = failure == null ? outbox.failure : failure;
    if (error == null) {
      assertEquals(send(corp, "admin", group, "event"), outcome == Outcome.ACCEPTED);
    } else {
      assertSame(expectThrows(Exception.class, () -> send(corp, "admin", group, "event")), error);
    }
    assertTrue(notice.claimed);
    assertEquals(notice.outcome, outcome);
    assertFalse(send(corp, "admin", group, "event"));
    assertEquals(outbox.attempts, attempts + 2);
    assertEquals(notice.writes, 1);
    assertEquals(calls, before + (outcome == Outcome.INVALID ? 0 : 1));
  }

  private void run() throws Exception {
    Notice first = new Notice(ROUTE + "one", TEXT, 64);
    expected = first;
    outbox.pending.put(Arrays.asList("admin", "north", "ops", "event"), first);
    for (String blank : new String[]{null, "", "  "}) {
      deny(blank, "admin", "ops", "event", 0);
      deny("north", blank, "ops", "event", 0);
      deny("north", "admin", blank, "event", 0);
      deny("north", "admin", "ops", blank, 0);
    }
    deny("other", "admin", "ops", "event", 1);
    deny("north", "other", "ops", "event", 1);
    deny("north", "admin", ROUTE + "outside", "event", 1);
    deny("north", "admin", "ops", "other", 1);
    outbox.limited = true;
    deny("north", "admin", "ops", "event", 1);
    outbox.limited = false;
    deliver("north", "ops", first, Outcome.ACCEPTED);
    deliver("north", "sales", new Notice(ROUTE + "two", "新单", 6), Outcome.ACCEPTED);
    deliver("south", "ops", new Notice(ROUTE + "three", "退款", 32), Outcome.ACCEPTED);
    for (String blank : new String[]{null, "", "  "}) {
      deliver("north", "invalid", new Notice(blank, TEXT, 64), Outcome.INVALID);
      deliver("north", "invalid", new Notice(ROUTE + "one", blank, 64), Outcome.INVALID);
    }
    deliver("north", "long", new Notice(ROUTE + "one", "新单", 5), Outcome.INVALID);
    failure = new WxErrorException("mock");
    deliver("north", "timeout", new Notice(ROUTE + "one", TEXT, 64), Outcome.UNKNOWN);
    failure = new IllegalStateException("mock");
    deliver("north", "error", new Notice(ROUTE + "one", TEXT, 64), Outcome.UNKNOWN);
    failure = null;
    outbox.failure = new IllegalStateException("write");
    deliver("north", "write", new Notice(ROUTE + "one", TEXT, 64), null);
    verify(wx, never()).getMessageService();
  }

  public static void main(String[] args) throws Exception {
    PrintStream stdout = System.out;
    PrintStream stderr = System.err;
    ByteArrayOutputStream captured = new ByteArrayOutputStream();
    try (PrintStream stream = new PrintStream(captured, true, "UTF-8")) {
      System.setOut(stream);
      System.setErr(stream);
      new GroupNoticeAcceptance().run();
    } finally {
      System.setOut(stdout);
      System.setErr(stderr);
    }
    String output = captured.toString("UTF-8");
    assertFalse(output.contains("fixture-route-"));
    assertFalse(output.contains(TEXT.trim()));
  }
}
