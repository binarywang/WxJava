package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.fail;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.charge.WxMaChargeRecentAverageResult;
import cn.binarywang.wx.miniapp.bean.charge.WxMaChargeUsageDetailResult;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

/** {@link WxMaChargeServiceImpl} 单元测试。 */
public class WxMaChargeServiceImplTest {

  private static final String USAGE_DETAIL_URL =
      "https://api.weixin.qq.com/wxa/charge/usage/get";
  private static final String RECENT_AVERAGE_URL =
      "https://api.weixin.qq.com/wxa/charge/usage/get_recent_average";

  @Test
  public void testGetUsageDetail() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String json =
        "{\"errcode\":0,\"errmsg\":\"ok\",\"all\":\"10\",\"effectiveAll\":\"10\","
            + "\"effectiveUse\":\"0\",\"startServiceTime\":1669129510,"
            + "\"endServiceTime\":1709450190,\"total\":2,\"detailList\":[{"
            + "\"pkgId\":\"ZY2823973277692477440\",\"startTime\":1677914190,"
            + "\"endTime\":1709450190,\"used\":\"0\",\"all\":\"4\",\"status\":1,"
            + "\"spuId\":\"10000057\",\"skuId\":\"20000059\",\"source\":2},"
            + "{\"pkgId\":\"ZY2676590816357400576\",\"startTime\":1669129510,"
            + "\"endTime\":1700665510,\"used\":\"0\",\"all\":\"6\",\"status\":1,"
            + "\"spuId\":\"10000057\",\"skuId\":\"20000060\",\"source\":1}]}";
    when(service.get(USAGE_DETAIL_URL, "spuId=10000057&offset=0&limit=10")).thenReturn(json);

    WxMaChargeUsageDetailResult result =
        new WxMaChargeServiceImpl(service).getUsageDetail("10000057", 0, 10);
    assertEquals(result.getAll(), "10");
    assertEquals(result.getEffectiveAll(), "10");
    assertEquals(result.getEffectiveUse(), "0");
    assertEquals(result.getStartServiceTime().longValue(), 1669129510L);
    assertEquals(result.getEndServiceTime().longValue(), 1709450190L);
    assertEquals(result.getTotal().intValue(), 2);
    assertNotNull(result.getDetailList());
    assertEquals(result.getDetailList().size(), 2);

    WxMaChargeUsageDetailResult.UsageDetail first = result.getDetailList().get(0);
    assertEquals(first.getPkgId(), "ZY2823973277692477440");
    assertEquals(first.getStatus().intValue(), 1);
    assertEquals(first.getStartTime().longValue(), 1677914190L);
    assertEquals(first.getEndTime().longValue(), 1709450190L);
    assertEquals(first.getAll(), "4");
    assertEquals(first.getUsed(), "0");
    assertEquals(first.getSpuId(), "10000057");
    assertEquals(first.getSkuId(), "20000059");
    assertEquals(first.getSource().intValue(), 2);
  }

  @Test
  public void testGetUsageDetailError() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.get(anyString(), anyString()))
        .thenReturn("{\"errcode\":10120700,\"errmsg\":\"spuId非法\"}");
    try {
      new WxMaChargeServiceImpl(service).getUsageDetail("invalid", 0, 10);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 10120700);
    }
  }

  @Test
  public void testGetRecentAverageUsage() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.get(RECENT_AVERAGE_URL, "spuId=10000077"))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"averageData\":260000}");

    WxMaChargeRecentAverageResult result =
        new WxMaChargeServiceImpl(service).getRecentAverageUsage("10000077");
    assertEquals(result.getAverageData().longValue(), 260000L);
  }

  @Test
  public void testGetRecentAverageUsageError() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.get(anyString(), anyString()))
        .thenReturn("{\"errcode\":10122000,\"errmsg\":\"该商品没有最近使用数据\"}");
    try {
      new WxMaChargeServiceImpl(service).getRecentAverageUsage("10000077");
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 10122000);
    }
  }

  @Test
  public void testServiceInstanceCached() {
    WxMaServiceImpl service = new WxMaServiceImpl();
    assertSame(service.getChargeService(), service.getChargeService());
  }
}
