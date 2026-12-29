package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpSecurityTrustDeviceService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceBatchResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceImportRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceImportResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceListResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 安全管理可信设备（98920）离线单元测试。
 */
public class WxCpSecurityTrustDeviceServiceTest {
  private static final String HOST = "https://api.test/custom";
  private WxCpService cpService;
  private WxCpSecurityTrustDeviceService deviceService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> HOST + call.getArgument(0));
    deviceService = new WxCpSecurityTrustDeviceServiceImpl(cpService);
  }

  @Test
  public void importDevices() throws Exception {
    WxCpService client = new WxCpServiceImpl();
    assertSame(client.getSecurityTrustDeviceService(), client.getSecurityTrustDeviceService());
    assertTrue(client.getSecurityTrustDeviceService() instanceof WxCpSecurityTrustDeviceServiceImpl);

    WxCpSecurityTrustDeviceImportRequest.DeviceItem win = new WxCpSecurityTrustDeviceImportRequest.DeviceItem()
      .setSystem("Windows")
      .setMacAddr(Arrays.asList("50:81:40:29:33:CA", "36:27:51:DF:6E:80"))
      .setMotherboardUuid("MB_UUID")
      .setHarddiskUuid(Arrays.asList("HD_UUID1", "HD_UUID2"))
      .setDomain("WINDOWS_DOMAIN")
      .setPcName("PC_001");
    WxCpSecurityTrustDeviceImportRequest.DeviceItem mac = new WxCpSecurityTrustDeviceImportRequest.DeviceItem()
      .setSystem("Mac")
      .setSeqNo("SEQ_NO")
      .setMacAddr(Collections.singletonList("81:40:50:29:33:DB"));
    WxCpSecurityTrustDeviceImportRequest request = new WxCpSecurityTrustDeviceImportRequest()
      .setDeviceList(Arrays.asList(win, mac));

    when(cpService.post(eq(HOST + "/cgi-bin/security/trustdevice/import"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      JsonArray list = body.getAsJsonArray("device_list");
      assertEquals(list.size(), 2);
      assertEquals(list.get(0).getAsJsonObject().get("system").getAsString(), "Windows");
      assertEquals(list.get(0).getAsJsonObject().get("motherboard_uuid").getAsString(), "MB_UUID");
      assertEquals(list.get(1).getAsJsonObject().get("seq_no").getAsString(), "SEQ_NO");
      return "{\"errcode\":0,\"errmsg\":\"ok\",\"result\":["
        + "{\"device_index\":1,\"device_code\":\"49nNtYq\",\"status\":1},"
        + "{\"device_index\":2,\"duplicated_device_code\":\"49nNtYq\",\"status\":2}]}";
    });
    WxCpSecurityTrustDeviceImportResult result = deviceService.importDevices(request);
    assertTrue(result.success());
    assertEquals(result.getResult().size(), 2);
    assertEquals(result.getResult().get(0).getDeviceCode(), "49nNtYq");
    assertEquals(result.getResult().get(1).getDuplicatedDeviceCode(), "49nNtYq");
    assertEquals(result.getResult().get(1).getStatus().intValue(), 2);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void importDevicesRejectsMissingMacSeqNo() throws Exception {
    WxCpSecurityTrustDeviceImportRequest request = new WxCpSecurityTrustDeviceImportRequest()
      .setDeviceList(Collections.singletonList(
        new WxCpSecurityTrustDeviceImportRequest.DeviceItem().setSystem("Mac")));
    try {
      deviceService.importDevices(request);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void hidesHardwareDetailsOnError() throws Exception {
    when(cpService.post(anyString(), anyString()))
      .thenReturn("{\"errcode\":40058,\"errmsg\":\"secret-mac-50:81:40:29:33:CA\"}");
    WxCpSecurityTrustDeviceImportRequest request = new WxCpSecurityTrustDeviceImportRequest()
      .setDeviceList(Collections.singletonList(
        new WxCpSecurityTrustDeviceImportRequest.DeviceItem()
          .setSystem("Windows")
          .setMacAddr(Collections.singletonList("50:81:40:29:33:CA"))));
    try {
      deviceService.importDevices(request);
      fail("Expected WxErrorException");
    } catch (WxErrorException ex) {
      assertEquals(ex.getError().getErrorCode(), 40058);
      assertFalse(ex.getMessage().contains("50:81:40:29:33:CA"));
    }
  }

  @Test
  public void listDevices() throws Exception {
    when(cpService.post(eq(HOST + "/cgi-bin/security/trustdevice/list"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.get("type").getAsInt(), 1);
      assertEquals(body.get("cursor").getAsString(), "cur-1");
      assertEquals(body.get("limit").getAsInt(), 50);
      return "{\"errcode\":0,\"errmsg\":\"ok\",\"next_cursor\":\"cur-2\","
        + "\"device_list\":[{\"device_code\":\"49nNtYq\",\"system\":\"Windows\","
        + "\"mac_addr\":[\"50:81:40:29:33:CA\"],\"motherboard_uuid\":\"MB_UUID\","
        + "\"harddisk_uuid\":[\"HD_UUID1\"],\"domain\":\"WINDOWS_DOMAIN\",\"pc_name\":\"PC_001\","
        + "\"last_login_time\":1681722163,\"last_login_userid\":\"lisi\","
        + "\"confirm_timestamp\":1681722163,\"confirm_userid\":\"lisi\",\"approved_userid\":\"zhangsan\","
        + "\"source\":3,\"status\":5}]}";
    });
    WxCpSecurityTrustDeviceListResult result = deviceService.listDevices(1, "cur-1", 50);
    assertEquals(result.getNextCursor(), "cur-2");
    assertEquals(result.getDeviceList().size(), 1);
    assertEquals(result.getDeviceList().get(0).getDeviceCode(), "49nNtYq");
    assertEquals(result.getDeviceList().get(0).getLastLoginUserId(), "lisi");
    assertEquals(result.getDeviceList().get(0).getApprovedUserId(), "zhangsan");
    assertEquals(result.getDeviceList().get(0).getSource().intValue(), 3);
    assertEquals(result.getDeviceList().get(0).getStatus().intValue(), 5);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listDevicesRejectsInvalidType() throws Exception {
    try {
      deviceService.listDevices(4, null, null);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void getDevicesByUser() throws Exception {
    when(cpService.post(eq(HOST + "/cgi-bin/security/trustdevice/get_by_user"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.get("last_login_userid").getAsString(), "zhangsan");
      assertEquals(body.get("type").getAsInt(), 3);
      return "{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"device_list\":[{\"device_code\":\"rjDTnOh\",\"system\":\"Mac\",\"seq_no\":\"SEQ_NO1\","
        + "\"mac_addr\":[\"50:81:40:29:33:CA\"],\"source\":1,\"status\":6}]}";
    });
    WxCpSecurityTrustDeviceListResult result = deviceService.getDevicesByUser("zhangsan", 3);
    assertEquals(result.getDeviceList().size(), 1);
    assertEquals(result.getDeviceList().get(0).getDeviceCode(), "rjDTnOh");
    assertEquals(result.getDeviceList().get(0).getSeqNo(), "SEQ_NO1");
    assertEquals(result.getDeviceList().get(0).getStatus().intValue(), 6);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getDevicesByUserRejectsBlankUser() throws Exception {
    try {
      deviceService.getDevicesByUser(" ", 1);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void deleteDevices() throws Exception {
    when(cpService.post(eq(HOST + "/cgi-bin/security/trustdevice/delete"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.get("type").getAsInt(), 1);
      JsonArray codes = body.getAsJsonArray("device_code_list");
      assertEquals(codes.size(), 2);
      assertEquals(codes.get(0).getAsString(), "49nNtYq");
      assertEquals(codes.get(1).getAsString(), "rjDTnOh");
      return "{\"errcode\":0,\"errmsg\":\"ok\"}";
    });
    deviceService.deleteDevices(1, Arrays.asList("49nNtYq", "rjDTnOh"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void deleteDevicesRejectsEmptyCodes() throws Exception {
    try {
      deviceService.deleteDevices(1, Collections.<String>emptyList());
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void approveDevices() throws Exception {
    when(cpService.post(eq(HOST + "/cgi-bin/security/trustdevice/approve"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.getAsJsonArray("device_code_list").size(), 2);
      return "{\"errcode\":0,\"errmsg\":\"ok\",\"success_list\":[\"49nNtYq\"],\"fail_list\":[\"rjDTnOh\"]}";
    });
    WxCpSecurityTrustDeviceBatchResult result = deviceService.approveDevices(Arrays.asList("49nNtYq", "rjDTnOh"));
    assertEquals(result.getSuccessList(), Collections.singletonList("49nNtYq"));
    assertEquals(result.getFailList(), Collections.singletonList("rjDTnOh"));
  }

  @Test
  public void rejectDevices() throws Exception {
    when(cpService.post(eq(HOST + "/cgi-bin/security/trustdevice/reject"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.getAsJsonArray("device_code_list").size(), 2);
      return "{\"errcode\":0,\"errmsg\":\"ok\",\"success_list\":[\"49nNtYq\"],\"fail_list\":[\"rjDTnOh\"]}";
    });
    WxCpSecurityTrustDeviceBatchResult result = deviceService.rejectDevices(Arrays.asList("49nNtYq", "rjDTnOh"));
    assertEquals(result.getSuccessList(), Collections.singletonList("49nNtYq"));
    assertEquals(result.getFailList(), Collections.singletonList("rjDTnOh"));
  }
}
