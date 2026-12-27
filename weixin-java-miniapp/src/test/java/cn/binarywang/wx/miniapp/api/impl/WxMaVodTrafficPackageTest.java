package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaVodService;
import cn.binarywang.wx.miniapp.bean.vod.*;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaVodTrafficPackageTest {

  @Test
  public void listPackagesMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/listpackages";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"total_count\":2,\"package_list\":[{\"start_time\":2200000000,"
        + "\"end_time\":2200000500,\"used\":188.75,\"all\":100000,\"order_id\":2921020570379436032,\"status\":1,"
        + "\"is_deleted\":0,\"package_id\":\"FAKE_DIRECTED\"},{\"order_id\":\"FAKE_ORDER_2\"}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodListPackagesResponse result = vod.listPackages(WxMaVodListPackagesRequest.builder()
        .status(1).offset(0).limit(100).queryType(1).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"status\":1,\"offset\":0,\"limit\":100,\"query_type\":1}"));
    assertEquals(result.getTotalCount(), Long.valueOf(2));
    WxMaVodListPackagesResponse.PackageInfo pack = result.getPackageList().get(0);
    assertEquals(pack.getStartTime(), Long.valueOf(2200000000L));
    assertEquals(pack.getEndTime(), Long.valueOf(2200000500L));
    assertEquals(pack.getUsed().toPlainString(), "188.75");
    assertEquals(pack.getAll().toPlainString(), "100000");
    assertEquals(pack.getOrderId(), "2921020570379436032");
    assertEquals(pack.getStatus(), Integer.valueOf(1));
    assertEquals(pack.getIsDeleted(), Integer.valueOf(0));
    assertEquals(pack.getPackageId(), "FAKE_DIRECTED");
    assertEquals(result.getPackageList().get(1).getOrderId(), "FAKE_ORDER_2");
  }
}
