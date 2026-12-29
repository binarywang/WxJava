package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocSmartSheetWebhookRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocSmartSheetWebhookResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxCpSmartSheetWebhookTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void shouldAddRecordsViaWebhookUrlWithoutAccessToken() throws Exception {
    String webhookUrl = "https://qyapi.weixin.qq.com/cgi-bin/wedoc/smartsheet/webhook?key=WEBHOOK_KEY_1";
    String mockResponse = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"add_records\":[{"
      + "  \"record_id\":\"REC_001\","
      + "  \"values\":{\"FIELD_TEXT\":[{\"type\":\"text\",\"text\":\"文本内容\"}],\"FIELD_NUM\":88.5}"
      + "}]"
      + "}";
    when(cp.postWithoutToken(eq(webhookUrl), anyString())).thenReturn(mockResponse);

    WxCpDocSmartSheetWebhookRequest.AddRecord record = new WxCpDocSmartSheetWebhookRequest.AddRecord()
      .putValue("FIELD_TEXT", Collections.singletonList(
        new WxCpDocSmartSheetWebhookRequest.CellTextValue()
          .setType(WxCpDocSmartSheetWebhookRequest.CellTextValue.TYPE_TEXT)
          .setText("文本内容")))
      .putValue("FIELD_NUM", 88.5D)
      .putValue("FIELD_CHECK", Boolean.TRUE)
      .putValue("FIELD_LOC", Collections.singletonList(
        new WxCpDocSmartSheetWebhookRequest.CellLocationValue()
          .setSourceType(1L)
          .setId("14313005936863363130")
          .setLatitude("23.10647")
          .setLongitude("113.32446")
          .setTitle("广州塔")))
      .putValue("FIELD_REF", Collections.singletonList(
        new WxCpDocSmartSheetWebhookRequest.CellReferenceValue().setRecordId("REC_REF_1")));

    WxCpDocSmartSheetWebhookRequest request = new WxCpDocSmartSheetWebhookRequest()
      .setAddRecords(Collections.singletonList(record));

    WxCpDocSmartSheetWebhookResult result = new WxCpOaWeDocServiceImpl(cp)
      .smartSheetWebhookAddRecords(webhookUrl, request);

    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).postWithoutToken(eq(webhookUrl), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    JsonArray sentRecords = sent.getAsJsonArray("add_records");
    assertEquals(sentRecords.size(), 1);
    JsonObject values = sentRecords.get(0).getAsJsonObject().getAsJsonObject("values");
    assertEquals(values.getAsJsonArray("FIELD_TEXT").get(0).getAsJsonObject().get("text").getAsString(), "文本内容");
    assertEquals(values.get("FIELD_NUM").getAsDouble(), 88.5D);
    assertTrue(values.get("FIELD_CHECK").getAsBoolean());
    assertEquals(values.getAsJsonArray("FIELD_LOC").get(0).getAsJsonObject().get("title").getAsString(), "广州塔");
    assertEquals(values.getAsJsonArray("FIELD_REF").get(0).getAsJsonObject().get("record_id").getAsString(),
      "REC_REF_1");

    assertTrue(result.success());
    assertEquals(result.getAddRecords().size(), 1);
    assertEquals(result.getAddRecords().get(0).getRecordId(), "REC_001");
    assertEquals(result.getAddRecords().get(0).getValues().get("FIELD_NUM").getAsDouble(), 88.5D);
  }

  @Test
  public void shouldAddRecordsByKeyWithEncodedWebhookUrl() throws Exception {
    String expectedUrl = "https://api.test/cgi-bin/wedoc/smartsheet/webhook?key=k%2B1%2F2";
    when(cp.postWithoutToken(eq(expectedUrl), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"add_records\":[]}");

    WxCpDocSmartSheetWebhookRequest request = new WxCpDocSmartSheetWebhookRequest()
      .setAddRecords(Collections.singletonList(
        new WxCpDocSmartSheetWebhookRequest.AddRecord().putValue("FIELD_1", "Hello")));

    WxCpDocSmartSheetWebhookResult result = new WxCpOaWeDocServiceImpl(cp)
      .smartSheetWebhookAddRecordsByKey("k+1/2", request);

    verify(cp).postWithoutToken(eq(expectedUrl), anyString());
    assertTrue(result.success());
  }

  @Test
  public void shouldRejectInvalidParamsAndSanitizeSensitiveErrors() throws Exception {
    WxCpOaWeDocServiceImpl service = new WxCpOaWeDocServiceImpl(cp);
    WxCpDocSmartSheetWebhookRequest validRequest = new WxCpDocSmartSheetWebhookRequest()
      .setAddRecords(Collections.singletonList(
        new WxCpDocSmartSheetWebhookRequest.AddRecord().putValue("FIELD_1", "Hello")));

    try {
      service.smartSheetWebhookAddRecords("ftp://invalid?key=SECRET_KEY_001", validRequest);
      fail("Expected invalid webhookUrl failure");
    } catch (IllegalArgumentException e) {
      assertFalse(e.getMessage().contains("SECRET_KEY_001"));
    }

    String secretUrl = "https://qyapi.weixin.qq.com/cgi-bin/wedoc/smartsheet/webhook?key=SECRET_KEY_002";
    when(cp.postWithoutToken(eq(secretUrl), anyString()))
      .thenThrow(new WxErrorException(new WxError(40058, "failed for " + secretUrl)));
    try {
      service.smartSheetWebhookAddRecords(secretUrl, validRequest);
      fail("Expected sanitized WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("SECRET_KEY_002"));
    }
  }

  @Test
  public void shouldUpdateRecordsViaWebhookUrlAndByKey() throws Exception {
    String webhookUrl = "https://qyapi.weixin.qq.com/cgi-bin/wedoc/smartsheet/webhook?key=WEBHOOK_KEY_UPD";
    String mockResponse = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"update_records\":[{"
      + "  \"record_id\":\"REC_UPD_1\","
      + "  \"values\":{\"FIELD_TEXT\":[{\"type\":\"text\",\"text\":\"更新后内容\"}]}"
      + "}]"
      + "}";
    when(cp.postWithoutToken(eq(webhookUrl), anyString())).thenReturn(mockResponse);

    WxCpDocSmartSheetWebhookRequest request = new WxCpDocSmartSheetWebhookRequest()
      .setUpdateRecords(Collections.singletonList(
        new WxCpDocSmartSheetWebhookRequest.UpdateRecord()
          .setRecordId("REC_UPD_1")
          .putValue("FIELD_TEXT", Collections.singletonList(
            new WxCpDocSmartSheetWebhookRequest.CellTextValue()
              .setType(WxCpDocSmartSheetWebhookRequest.CellTextValue.TYPE_TEXT)
              .setText("更新后内容")))));

    WxCpDocSmartSheetWebhookResult result = new WxCpOaWeDocServiceImpl(cp)
      .smartSheetWebhookUpdateRecords(webhookUrl, request);

    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).postWithoutToken(eq(webhookUrl), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    JsonArray sentRecords = sent.getAsJsonArray("update_records");
    assertEquals(sentRecords.size(), 1);
    assertEquals(sentRecords.get(0).getAsJsonObject().get("record_id").getAsString(), "REC_UPD_1");
    assertEquals(sentRecords.get(0).getAsJsonObject().getAsJsonObject("values")
      .getAsJsonArray("FIELD_TEXT").get(0).getAsJsonObject().get("text").getAsString(), "更新后内容");
    assertTrue(result.success());
    assertEquals(result.getUpdateRecords().size(), 1);
    assertEquals(result.getUpdateRecords().get(0).getRecordId(), "REC_UPD_1");

    String expectedByKeyUrl = "https://api.test/cgi-bin/wedoc/smartsheet/webhook?key=k%3D2";
    when(cp.postWithoutToken(eq(expectedByKeyUrl), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"update_records\":[]}");
    WxCpDocSmartSheetWebhookResult byKeyResult = new WxCpOaWeDocServiceImpl(cp)
      .smartSheetWebhookUpdateRecordsByKey("k=2", request);
    verify(cp).postWithoutToken(eq(expectedByKeyUrl), anyString());
    assertTrue(byKeyResult.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectUpdateRecordWithoutRecordId() throws Exception {
    WxCpDocSmartSheetWebhookRequest badRequest = new WxCpDocSmartSheetWebhookRequest()
      .setUpdateRecords(Collections.singletonList(
        new WxCpDocSmartSheetWebhookRequest.UpdateRecord()
          .setRecordId("  ")
          .putValue("FIELD_1", "v")));
    new WxCpOaWeDocServiceImpl(cp).smartSheetWebhookUpdateRecords(
      "https://qyapi.weixin.qq.com/cgi-bin/wedoc/smartsheet/webhook?key=K1", badRequest);
  }
}
