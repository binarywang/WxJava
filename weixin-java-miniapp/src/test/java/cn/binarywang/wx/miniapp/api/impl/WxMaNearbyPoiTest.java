package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiListResult;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiRequest;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiResult;
import com.google.gson.JsonObject;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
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

public class WxMaNearbyPoiTest {

  @Test
  public void addsLocationWithNestedJsonStringsAndNoNearbyId() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/wxa/addnearbypoi";
    when(service.post(eq(url), anyString())).thenReturn("{\"errcode\":0,\"data\":{\"audit_id\":3000000001,"
      + "\"poi_id\":3000000002,\"related_credential\":\"credential\"}}");
    WxMaNearbyPoiRequest request = new WxMaNearbyPoiRequest().setKfInfo("{\"open_kf\":false}")
      .setPictureUrls(Collections.singletonList("https://img.example/1"))
      .setServices(Collections.singletonList(new WxMaNearbyPoiRequest.ServiceInfo()
        .setId("1").setType("1").setName("外卖").setAppId("test-app").setPath("/pages/index").setDesc("优惠")))
      .setStoreName("门店").setContractPhone("test-phone").setHour("09:00-18:00").setCompanyName("主体")
      .setCredential("credential").setAddress("地址").setQualificationList("media").setMapPoiId("map-1");
    WxMaNearbyPoiResult.Data data = new WxMaNearbyPoiServiceImpl(service).addNearbyPoi(request).getData();
    assertEquals(data.getAuditId().longValue(), 3000000001L);
    assertEquals(data.getPoiId().longValue(), 3000000002L);
    assertEquals(data.getRelatedCredential(), "credential");
    ArgumentCaptor<String> payload = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), payload.capture());
    JsonObject body = GsonParser.parse(payload.getValue());
    assertEquals(body.get("is_comm_nearby").getAsString(), "1");
    assertFalse(body.has("poi_id"));
    assertEquals(body.get("map_poi_id").getAsString(), "map-1");
    assertEquals(body.get("contract_phone").getAsString(), "test-phone");
    assertEquals(body.get("pic_list").getAsString(), "{\"list\":[\"https://img.example/1\"]}");
    JsonObject item = GsonParser.parse(body.get("service_infos").getAsString())
      .getAsJsonArray("service_infos").get(0).getAsJsonObject();
    assertEquals(item.get("appid").getAsString(), "test-app");
    assertEquals(item.get("desc").getAsString(), "优惠");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(url));
    assertTrue(new WxMaServiceImpl().getNearbyPoiService() instanceof WxMaNearbyPoiServiceImpl);
  }

  @Test
  public void updatesByNearbyIdAndKeepsOriginalMapId() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post("https://api.weixin.qq.com/wxa/addnearbypoi",
      "{\"is_comm_nearby\":\"1\",\"poi_id\":\"009\",\"map_poi_id\":\"010\"}"))
      .thenReturn("{\"errcode\":0,\"data\":{\"poi_id\":9}}");
    WxMaNearbyPoiRequest update = new WxMaNearbyPoiRequest().setPoiId("009").setMapPoiId("010");
    assertEquals(new WxMaNearbyPoiServiceImpl(service).addNearbyPoi(update).getData().getPoiId().longValue(), 9L);
  }

  @Test
  public void deletesByStringId() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post("https://api.weixin.qq.com/wxa/delnearbypoi", "{\"poi_id\":\"0009\"}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(new WxMaNearbyPoiServiceImpl(service).deleteNearbyPoi("0009").getErrcode().intValue(), 0);
  }

  @Test
  public void readsQuotaAndJsonEncodedPoiList() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post("https://api.weixin.qq.com/wxa/getnearbypoilist", "{\"page\":1,\"page_rows\":100}"))
      .thenReturn("{\"errcode\":0,\"data\":{\"left_apply_num\":9,\"max_apply_num\":10,"
        + "\"data\":\"{\\\"poi_list\\\":[{\\\"poi_id\\\":\\\"0009\\\",\\\"audit_status\\\":3,"
        + "\\\"display_status\\\":0,\\\"qualification_address\\\":\\\"地址\\\"}]}\"}}")
      .thenReturn("{\"errcode\":0,\"data\":{\"left_apply_num\":10,\"data\":\"\"}}");
    WxMaNearbyPoiServiceImpl places = new WxMaNearbyPoiServiceImpl(service);
    WxMaNearbyPoiListResult result = places.getNearbyPoiList(1, 100);
    assertEquals(result.getData().getLeftApplyNum().intValue(), 9);
    assertEquals(result.getData().getMaxApplyNum().intValue(), 10);
    WxMaNearbyPoiListResult.Poi poi = result.getPoiList().get(0);
    assertEquals(poi.getPoiId(), "0009");
    assertEquals(poi.getQualificationAddress(), "地址");
    assertEquals(poi.getDisplayStatus().intValue(), 0);
    assertTrue(places.getNearbyPoiList(1, 100).getPoiList().isEmpty());
  }

  @Test
  public void sendsNumericVisibilityAndReportsPendingReview() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/wxa/setnearbypoishowstatus";
    when(service.post(url, "{\"poi_id\":\"0009\",\"status\":0}")).thenReturn("{\"errcode\":0}");
    when(service.post(url, "{\"poi_id\":\"0009\",\"status\":1}"))
      .thenReturn("{\"errcode\":92005,\"errmsg\":\"pending\"}");
    WxMaNearbyPoiServiceImpl places = new WxMaNearbyPoiServiceImpl(service);
    assertEquals(places.setNearbyPoiShowStatus("0009", false).getErrcode().intValue(), 0);
    try {
      places.setNearbyPoiShowStatus("0009", true);
      fail("Expected pending review");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 92005);
    }
  }
}
