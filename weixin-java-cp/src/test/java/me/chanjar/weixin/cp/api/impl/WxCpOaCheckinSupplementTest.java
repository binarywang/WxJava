package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.WxCpCheckinPunchCorrectionRequest;
import me.chanjar.weixin.cp.bean.oa.WxCpCheckinRecordAddRequest;
import me.chanjar.weixin.cp.bean.oa.WxCpHardwareCheckinDataResult;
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

public class WxCpOaCheckinSupplementTest {
  private WxCpService cp;
  private WxCpOaServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpOaServiceImpl(cp);
  }

  @Test
  public void shouldPunchCorrection() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/checkin/punch_correction"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpCheckinPunchCorrectionRequest req = new WxCpCheckinPunchCorrectionRequest()
      .setUserId("zhangsan")
      .setScheduleDateTime(1654444800L)
      .setScheduleCheckinTime(32400L)
      .setCheckinTime(1654486827L)
      .setRemark("出差补卡隐私");
    assertFalse(req.toString().contains("出差补卡隐私"));

    service.punchCorrection(req);

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/checkin/punch_correction"), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("userid").getAsString(), "zhangsan");
    assertEquals(sent.get("schedule_checkin_time").getAsLong(), 32400L);
  }

  @Test
  public void shouldAddCheckinRecord() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/checkin/add_checkin_record"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpCheckinRecordAddRequest.RecordItem item = new WxCpCheckinRecordAddRequest.RecordItem()
      .setUserId("zhangsan")
      .setCheckinTime(1705899000L)
      .setLocationTitle("总部大楼")
      .setLocationDetail("南山区xx路1号")
      .setNotes("外勤")
      .setWifiName("Corp-WiFi")
      .setWifiMac("a2:8b:7f:c0:27:4b")
      .setMediaIds(Collections.singletonList("MEDIA_1"))
      .setLat(22540000)
      .setLng(113930000)
      .setDeviceType(1)
      .setDeviceDetail("Hikvision");
    assertFalse(item.toString().contains("a2:8b:7f:c0:27:4b"));
    assertFalse(item.toString().contains("南山区xx路1号"));

    service.addCheckinRecord(new WxCpCheckinRecordAddRequest().setRecords(Collections.singletonList(item)));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/checkin/add_checkin_record"), captor.capture());
    JsonArray records = GsonParser.parse(captor.getValue()).getAsJsonArray("records");
    assertEquals(records.size(), 1);
    assertEquals(records.get(0).getAsJsonObject().get("wifimac").getAsString(), "a2:8b:7f:c0:27:4b");
  }

  @Test
  public void shouldGetHardwareCheckinData() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/hardware/get_hardware_checkin_data"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"checkindata\":[{"
        + "\"userid\":\"james\",\"checkin_time\":1492617610,\"device_sn\":\"SN_001\",\"device_name\":\"大门考勤机\"}]}");

    WxCpHardwareCheckinDataResult res = service.getHardwareCheckinData(
      1, new Date(1492617600000L), new Date(1492790400000L), Arrays.asList("james", "paul"));
    assertTrue(res.success());
    assertEquals(res.getCheckinData().size(), 1);
    assertEquals(res.getCheckinData().get(0).getUserId(), "james");
    assertEquals(res.getCheckinData().get(0).getDeviceSn(), "SN_001");
    assertFalse(res.toString().contains("SN_001"));
    assertFalse(res.getCheckinData().get(0).toString().contains("SN_001"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectInvalidWifiMac() throws Exception {
    service.addCheckinRecord(new WxCpCheckinRecordAddRequest().setRecords(Collections.singletonList(
      new WxCpCheckinRecordAddRequest.RecordItem()
        .setUserId("u1")
        .setCheckinTime(1705899000L)
        .setLocationTitle("t")
        .setLocationDetail("d")
        .setWifiName("WiFi")
        .setWifiMac("bad-mac")
        .setDeviceType(1)
        .setDeviceDetail("brand"))));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectTooManyMediaIds() throws Exception {
    service.addCheckinRecord(new WxCpCheckinRecordAddRequest().setRecords(Collections.singletonList(
      new WxCpCheckinRecordAddRequest.RecordItem()
        .setUserId("u1")
        .setCheckinTime(1705899000L)
        .setLocationTitle("t")
        .setLocationDetail("d")
        .setMediaIds(Arrays.asList("m1", "m2"))
        .setDeviceType(2)
        .setDeviceDetail("brand"))));
  }

  @Test
  public void shouldSanitizeCheckinException() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/checkin/punch_correction"), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40058).errorMsg("secret-checkin").build()));
    try {
      service.punchCorrection(new WxCpCheckinPunchCorrectionRequest()
        .setUserId("u1")
        .setScheduleDateTime(1654444800L)
        .setCheckinTime(1654486827L));
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40058);
      assertFalse(e.getMessage().contains("secret-checkin"));
    }
  }
}
