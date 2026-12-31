package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.complaint.ComplaintDetailRequest;
import com.github.binarywang.wxpay.bean.complaint.ComplaintDetailResult;
import com.github.binarywang.wxpay.bean.complaint.ComplaintNotifyUrlRequest;
import com.github.binarywang.wxpay.bean.complaint.ComplaintNotifyUrlResult;
import com.github.binarywang.wxpay.bean.complaint.ComplaintRequest;
import com.github.binarywang.wxpay.bean.complaint.ComplaintResult;
import com.github.binarywang.wxpay.bean.complaint.CompleteRequest;
import com.github.binarywang.wxpay.bean.complaint.NegotiationHistoryRequest;
import com.github.binarywang.wxpay.bean.complaint.NegotiationHistoryResult;
import com.github.binarywang.wxpay.bean.complaint.ResponseRequest;
import com.github.binarywang.wxpay.bean.complaint.UpdateRefundProgressRequest;
import com.github.binarywang.wxpay.bean.media.ImageUploadResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 消费者投诉 2.0 V3 契约、新增字段、解密与脱敏单元测试.
 */
public class ComplaintV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();

  @Test
  public void shouldHandleComplaintsQueryDetailHistoryAndMasking() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair mchPair = generator.generateKeyPair();
    String encryptedPhone = RsaCryptoUtil.encryptOAEP(
      "13800138000",
      new com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier(mchPair.getPublic(), "PUB_KEY_CMP").getValidCertificate());

    AtomicReference<String> methodRef = new AtomicReference<>();
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setPrivateKey(mchPair.getPrivate());
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        methodRef.set(request.getRequestLine().getMethod());
        uriRef.set(request.getRequestLine().getUri());
        if (request instanceof HttpEntityEnclosingRequest) {
          org.apache.http.HttpEntity entity = ((HttpEntityEnclosingRequest) request).getEntity();
          java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
          entity.writeTo(baos);
          bodyRef.set(new String(baos.toByteArray(), StandardCharsets.UTF_8));
        }
        BasicHttpResponse resp = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
        String respText = respJsonRef.get() == null ? "{}" : respJsonRef.get();
        resp.setEntity(new StringEntity(respText, ContentType.APPLICATION_JSON));
        return new CloseableResponse(resp);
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
    });
    service.setConfig(config);

    // #7 查询投诉单列表：可选参数为空时不拼接 null，解密手机号，反序列化 is_agent_mode
    ComplaintRequest listReq = ComplaintRequest.newBuilder()
      .beginDate("2026-12-01")
      .endDate("2026-12-31")
      .build();
    respJsonRef.set("{\"limit\":10,\"offset\":0,\"total_count\":1,\"data\":[{"
      + "\"complaint_id\":\"CMP001\",\"payer_openid\":\"secret_cmp_openid\","
      + "\"payer_phone\":\"" + encryptedPhone + "\",\"is_agent_mode\":true}]}");
    ComplaintResult listRes = service.getComplaintsService().queryComplaints(listReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant-service/complaints-v2?begin_date=2026-12-01&end_date=2026-12-31");
    assertFalse(uriRef.get().contains("complainted_mchid=null"));
    assertEquals(listRes.getData().get(0).getPayerPhone(), "13800138000");
    assertEquals(listRes.getData().get(0).getIsAgentMode(), Boolean.TRUE);
    assertFalse(listRes.getData().get(0).toString().contains("13800138000"));
    assertFalse(listRes.getData().get(0).toString().contains("secret_cmp_openid"));

    // #8 查询投诉单详情
    respJsonRef.set("{\"complaint_id\":\"CMP 01\",\"payer_openid\":\"secret_detail_openid\","
      + "\"payer_phone\":\"" + encryptedPhone + "\",\"is_agent_mode\":false}");
    ComplaintDetailResult detailRes = service.getComplaintsService().getComplaint(
      ComplaintDetailRequest.newBuilder().complaintId("CMP 01").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant-service/complaints-v2/CMP%2001");
    assertEquals(detailRes.getPayerPhone(), "13800138000");
    assertEquals(detailRes.getIsAgentMode(), Boolean.FALSE);
    assertFalse(detailRes.toString().contains("13800138000"));
    assertFalse(detailRes.toString().contains("secret_detail_openid"));

    // #9 查询协商历史（反序列化 normal_message 与 click_message 并脱敏）
    respJsonRef.set("{\"limit\":20,\"offset\":0,\"total_count\":1,\"data\":[{"
      + "\"log_id\":\"L001\",\"operate_type\":\"USER_CLICK_RESPONSE\","
      + "\"normal_message\":{\"blocks\":[{\"type\":\"TEXT\",\"text\":{\"text\":\"secret_normal_text\"}}],\"custom_data\":\"secret_custom_data\"},"
      + "\"click_message\":{\"message_content\":\"secret_click_msg\",\"action_id\":\"secret_action_1\",\"clicked_log_id\":\"LOG_000\"}}]}");
    NegotiationHistoryResult historyRes = service.getComplaintsService().queryNegotiationHistorys(
      NegotiationHistoryRequest.newBuilder().complaintId("CMP 01").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant-service/complaints-v2/CMP%2001/negotiation-historys");
    NegotiationHistoryResult.NegotiationHistory item = historyRes.getData().get(0);
    assertNotNull(item.getNormalMessage());
    assertEquals(item.getNormalMessage().getBlocks().get(0).getText().getText(), "secret_normal_text");
    assertEquals(item.getClickMessage().getClickedLogId(), "LOG_000");
    assertEquals(item.getClickMessage().getMessageContent(), "secret_click_msg");
    assertFalse(item.getNormalMessage().toString().contains("secret_normal_text"));
    assertFalse(item.getNormalMessage().toString().contains("secret_custom_data"));
    assertFalse(item.getClickMessage().toString().contains("secret_click_msg"));
    assertFalse(item.getClickMessage().toString().contains("secret_action_1"));

    // #10~#13 投诉回调地址增删查改
    respJsonRef.set("{\"mchid\":\"1900000109\",\"url\":\"https://example.com/cmp\"}");
    ComplaintNotifyUrlResult notifyAdd = service.getComplaintsService().addComplaintNotifyUrl(
      ComplaintNotifyUrlRequest.newBuilder().url("https://example.com/cmp").build());
    assertEquals(methodRef.get(), "POST");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant-service/complaint-notifications");
    assertEquals(notifyAdd.getUrl(), "https://example.com/cmp");

    service.getComplaintsService().getComplaintNotifyUrl();
    assertEquals(methodRef.get(), "GET");

    service.getComplaintsService().updateComplaintNotifyUrl(
      ComplaintNotifyUrlRequest.newBuilder().url("https://example.com/cmp2").build());
    assertEquals(methodRef.get(), "PUT");

    respJsonRef.set("");
    service.getComplaintsService().deleteComplaintNotifyUrl();
    assertEquals(methodRef.get(), "DELETE");

    // #14/#15/#16 回复用户、反馈处理完成、更新退款审批结果（不篡改入参 complaintId，请求体不含 complaint_id）
    ResponseRequest respReq = ResponseRequest.newBuilder()
      .complaintId("CMP_RESP_01")
      .complaintedMchid("1900000109")
      .responseContent("已核实并处理")
      .build();
    service.getComplaintsService().submitResponse(respReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant-service/complaints-v2/CMP_RESP_01/response");
    assertFalse(GSON.fromJson(bodyRef.get(), JsonObject.class).has("complaint_id"));
    assertEquals(respReq.getComplaintId(), "CMP_RESP_01");

    CompleteRequest completeReq = CompleteRequest.newBuilder()
      .complaintId("CMP_COMP_01")
      .complaintedMchid("1900000109")
      .build();
    service.getComplaintsService().complete(completeReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant-service/complaints-v2/CMP_COMP_01/complete");
    assertFalse(GSON.fromJson(bodyRef.get(), JsonObject.class).has("complaint_id"));
    assertEquals(completeReq.getComplaintId(), "CMP_COMP_01");

    UpdateRefundProgressRequest refundReq = UpdateRefundProgressRequest.newBuilder()
      .complaintId("CMP_REF_01")
      .action("APPROVE")
      .launchRefundDay(1)
      .build();
    service.getComplaintsService().updateRefundProgress(refundReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant-service/complaints-v2/CMP_REF_01/update-refund-progress");
    assertFalse(GSON.fromJson(bodyRef.get(), JsonObject.class).has("complaint_id"));
    assertEquals(refundReq.getComplaintId(), "CMP_REF_01");

    // #17 图片上传接口
    respJsonRef.set("{\"media_id\":\"MEDIA_IMG_001\"}");
    ImageUploadResult uploadRes = service.getComplaintsService().uploadResponseImage(
      new ByteArrayInputStream("fake-png-bytes".getBytes(StandardCharsets.UTF_8)), "proof.png");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant-service/images/upload");
    assertEquals(uploadRes.getMediaId(), "MEDIA_IMG_001");

    // 路径穿越拒绝与日志脱敏验证
    for (String bad : new String[]{null, "", "  ", ".", "..", "a/b"}) {
      try {
        service.getComplaintsService().getComplaint(ComplaintDetailRequest.newBuilder().complaintId(bad).build());
        fail("非法 complaintId 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("complaintId"));
      }
      try {
        service.getComplaintsService().downloadResponseImage(bad);
        fail("非法 mediaId 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("mediaId"));
      }
    }

    java.lang.reflect.Method isSensitiveV3Url = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("isSensitiveV3Url", String.class);
    isSensitiveV3Url.setAccessible(true);
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/merchant-service/complaints-v2/CMP001"));
    java.lang.reflect.Method logUrl = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("logUrl", String.class);
    logUrl.setAccessible(true);
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/merchant-service/complaints-v2"), "[complaints-v2]");
  }

  @Test
  public void shouldCloseUnderlyingResponseWhenClosingDownloadImageStream() throws Exception {
    final boolean[] closed = new boolean[]{false};
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) {
        BasicHttpResponse resp = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
        resp.setEntity(new ByteArrayEntity(new byte[]{1, 2, 3}, ContentType.APPLICATION_OCTET_STREAM));
        return new CloseableResponse(resp) {
          @Override
          public void close() {
            closed[0] = true;
          }
        };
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
    });
    service.setConfig(config);

    try (InputStream stream = service.getComplaintsService().downloadResponseImage("MEDIA_001")) {
      assertEquals(stream.read(), 1);
    }
    assertTrue(closed[0]);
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
