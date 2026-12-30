package com.github.binarywang.wxpay.service.impl;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.github.binarywang.wxpay.bean.complaint.ResponseImmediateServiceRequest;
import com.github.binarywang.wxpay.bean.complaint.ResponseImmediateServiceResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

/**
 * 消费者投诉 2.0 回复需要即时服务的投诉单单元测试.
 */
public class ComplaintImmediateServiceTest {

  @Test
  public void respondsWithRichMessageBlocksAndLogsSafelyOnBothClients() throws Exception {
    String respJson = "{\"log_id\":\"300285320210322170000071077\"}";
    String secretCustomData = "private-custom-data-001";
    String secretReplyContent = "用户投诉即时处理内容";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();

      WxPayConfig config = new WxPayConfig();
      config.setApiV3HttpClient(new MockHttpClient(methodRef, uriRef, bodyRef, 200, respJson));
      service.setConfig(config);

      ResponseImmediateServiceRequest request = ResponseImmediateServiceRequest.newBuilder()
        .complaintId("200231020220320120496109901")
        .complaintedMchid("1900000109")
        .idempotentId("idem-2026-0001")
        .message(ResponseImmediateServiceRequest.NormalMessage.newBuilder()
          .senderIdentity("MANUAL")
          .customData(secretCustomData)
          .blocks(Arrays.asList(
            ResponseImmediateServiceRequest.Block.newBuilder()
              .type("TEXT")
              .text(ResponseImmediateServiceRequest.Text.newBuilder()
                .text(secretReplyContent)
                .color("DEFAULT")
                .isBold(true)
                .build())
              .build(),
            ResponseImmediateServiceRequest.Block.newBuilder()
              .type("IMAGE")
              .image(ResponseImmediateServiceRequest.Image.newBuilder()
                .mediaId("media-123")
                .imageStyleType("IMAGE_STYLE_TYPE_WIDE")
                .build())
              .build(),
            ResponseImmediateServiceRequest.Block.newBuilder()
              .type("LINK")
              .link(ResponseImmediateServiceRequest.Link.newBuilder()
                .text("查看进度")
                .action(ResponseImmediateServiceRequest.ClickAction.newBuilder()
                  .actionType("ACTION_TYPE_JUMP_URL")
                  .jumpUrl("https://example.com/progress")
                  .actionId("act-link-1")
                  .build())
                .invalidInfo(ResponseImmediateServiceRequest.InvalidInfo.newBuilder()
                  .expiredTime("2026-12-31T23:59:59+08:00")
                  .multiClickable(false)
                  .build())
                .build())
              .build(),
            ResponseImmediateServiceRequest.Block.newBuilder()
              .type("FAQ_LIST")
              .faqList(ResponseImmediateServiceRequest.FaqList.newBuilder()
                .faqs(Collections.singletonList(ResponseImmediateServiceRequest.FaqListItem.newBuilder()
                  .faqId("faq-1")
                  .faqTitle("如何申请退款")
                  .action(ResponseImmediateServiceRequest.ClickAction.newBuilder()
                    .actionType("ACTION_TYPE_SEND_MESSAGE")
                    .messageInfo(ResponseImmediateServiceRequest.MessageInfo.newBuilder()
                      .content("申请退款")
                      .customData("faq-meta")
                      .build())
                    .actionId("act-faq-1")
                    .build())
                  .build()))
                .build())
              .build(),
            ResponseImmediateServiceRequest.Block.newBuilder()
              .type("BUTTON")
              .button(ResponseImmediateServiceRequest.Button.newBuilder()
                .text("去小程序处理")
                .action(ResponseImmediateServiceRequest.ClickAction.newBuilder()
                  .actionType("ACTION_TYPE_JUMP_MINI_PROGRAM")
                  .miniProgramJumpInfo(ResponseImmediateServiceRequest.MiniProgramJump.newBuilder()
                    .appid("wx123456")
                    .path("/pages/complaint/index")
                    .build())
                  .build())
                .build())
              .build(),
            ResponseImmediateServiceRequest.Block.newBuilder()
              .type("BUTTON_GROUP")
              .buttonGroup(ResponseImmediateServiceRequest.ButtonGroup.newBuilder()
                .buttonLayout("LAYOUT_HORIZONTAL")
                .buttons(Collections.singletonList(ResponseImmediateServiceRequest.InnerButton.newBuilder()
                  .text("已解决")
                  .action(ResponseImmediateServiceRequest.ClickAction.newBuilder()
                    .actionType("ACTION_TYPE_SEND_MESSAGE")
                    .messageInfo(ResponseImmediateServiceRequest.MessageInfo.newBuilder()
                      .content("确认已解决")
                      .build())
                    .build())
                  .build()))
                .build())
              .build()
          ))
          .build())
        .build();

      Logger logger = (Logger) LoggerFactory.getLogger(service.getClass());
      ListAppender<ILoggingEvent> appender = new ListAppender<>();
      appender.start();
      logger.addAppender(appender);
      try {
        ResponseImmediateServiceResult result = service.getComplaintsService().responseImmediateService(request);

        assertEquals(methodRef.get(), "POST");
        assertEquals(uriRef.get(),
          "https://api.mch.weixin.qq.com/v3/merchant-service/complaints-v2/200231020220320120496109901/response-immediate-service");

        JsonObject json = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
        assertFalse(json.has("complaint_id"));
        assertEquals(json.get("complainted_mchid").getAsString(), "1900000109");
        assertEquals(json.get("idempotent_id").getAsString(), "idem-2026-0001");
        JsonObject message = json.getAsJsonObject("message");
        assertEquals(message.get("sender_identity").getAsString(), "MANUAL");
        assertEquals(message.get("custom_data").getAsString(), secretCustomData);
        JsonArray blocks = message.getAsJsonArray("blocks");
        assertEquals(blocks.size(), 6);
        assertEquals(blocks.get(0).getAsJsonObject().getAsJsonObject("text").get("text").getAsString(), secretReplyContent);
        assertEquals(blocks.get(4).getAsJsonObject().getAsJsonObject("button")
          .getAsJsonObject("action").getAsJsonObject("mini_program_jump_info").get("appid").getAsString(), "wx123456");

        assertEquals(request.getComplaintId(), "200231020220320120496109901");
        assertEquals(result.getLogId(), "300285320210322170000071077");

        assertFalse(request.toString().contains(secretCustomData));
        assertFalse(request.toString().contains(secretReplyContent));

        StringBuilder logs = new StringBuilder();
        for (ILoggingEvent event : appender.list) {
          logs.append(event.getFormattedMessage()).append('\n');
        }
        String logText = logs.toString();
        assertTrue(logText.contains("[complaint-response-immediate-service]"));
        assertFalse(logText.contains(secretCustomData));
        assertFalse(logText.contains(secretReplyContent));
      } finally {
        logger.detachAppender(appender);
        appender.stop();
      }
    }
  }

  @Test
  public void encodesPathIdentifierAndRejectsInvalidInputs() throws Exception {
    AtomicReference<String> methodRef = new AtomicReference<>();
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();

    WxPayServiceApacheHttpImpl service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3HttpClient(new MockHttpClient(methodRef, uriRef, bodyRef, 200, "{\"log_id\":\"log-1\"}"));
    service.setConfig(config);

    ResponseImmediateServiceRequest req = ResponseImmediateServiceRequest.newBuilder()
      .complaintedMchid("1900000109")
      .idempotentId("idem-1")
      .message(ResponseImmediateServiceRequest.NormalMessage.newBuilder().senderIdentity("MACHINE").build())
      .build();

    ResponseImmediateServiceResult result = service.getComplaintsService().responseImmediateService("cid &+", req);
    assertEquals(uriRef.get(),
      "https://api.mch.weixin.qq.com/v3/merchant-service/complaints-v2/cid%20%26%2B/response-immediate-service");
    assertEquals(result.getLogId(), "log-1");

    String tooLong = new String(new char[65]).replace('\0', 'a');
    for (String badId : new String[]{null, "", "  ", ".", "..", tooLong}) {
      try {
        service.getComplaintsService().responseImmediateService(badId, req);
        fail("非法 complaintId 应当被拒绝: " + badId);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("complaintId"));
      }
    }

    try {
      service.getComplaintsService().responseImmediateService("cid-1", ResponseImmediateServiceRequest.newBuilder()
        .complaintedMchid("1900000109").build());
      fail("缺少必填参数应当抛出异常");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("必填参数"));
    }
  }

  private static class MockHttpClient extends CloseableHttpClient {
    private final AtomicReference<String> methodRef;
    private final AtomicReference<String> uriRef;
    private final AtomicReference<String> bodyRef;
    private final int status;
    private final String respJson;

    MockHttpClient(AtomicReference<String> methodRef, AtomicReference<String> uriRef,
                   AtomicReference<String> bodyRef, int status, String respJson) {
      this.methodRef = methodRef;
      this.uriRef = uriRef;
      this.bodyRef = bodyRef;
      this.status = status;
      this.respJson = respJson;
    }

    @Override
    protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
      methodRef.set(request.getRequestLine().getMethod());
      uriRef.set(request.getRequestLine().getUri());
      if (request instanceof HttpEntityEnclosingRequest) {
        bodyRef.set(EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8));
      }
      BasicHttpResponse response = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), status, "OK");
      response.setEntity(new StringEntity(respJson, "application/json", "UTF-8"));
      return new CloseableResponse(response);
    }

    @Override
    public void close() {
    }

    @Override
    public org.apache.http.params.HttpParams getParams() {
      return null;
    }

    @Override
    public org.apache.http.conn.ClientConnectionManager getConnectionManager() {
      return null;
    }
  }

  private static class CloseableResponse extends BasicHttpResponse implements CloseableHttpResponse {
    CloseableResponse(BasicHttpResponse delegate) {
      super(delegate.getStatusLine());
      setEntity(delegate.getEntity());
    }

    @Override
    public void close() {
    }
  }
}
