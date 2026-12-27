package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaClientVersionListResult;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaSceneListResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class WxMaAnalysisOptionsTest {

  @Test
  public void handlesNumericAndTextSceneValues() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.get("https://api.weixin.qq.com/wxaapi/log/get_scene", null))
      .thenReturn("{\"errcode\":0,\"scene\":[{\"name\":\"全部\",\"value\":\"@_all\"},"
        + "{\"name\":\"历史列表\",\"value\":1}]}");
    WxMaSceneListResult result = new WxMaAnalysisServiceImpl(service).getSceneList();
    assertEquals(result.getScene().get(0).getValue(), "@_all");
    assertEquals(result.getScene().get(1).getValue(), "1");
  }

  @Test
  public void preservesSeparateVersionGroupsAndEmptyLists() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.get("https://api.weixin.qq.com/wxaapi/log/get_client_version", null))
      .thenReturn("{\"errcode\":0,\"cvlist\":[{\"type\":1,\"client_version_list\":[\"8.0.1\"]},"
        + "{\"type\":2,\"client_version_list\":[]}]}");
    WxMaClientVersionListResult result = new WxMaAnalysisServiceImpl(service).getClientVersionList();
    assertEquals(result.getCvList().get(0).getClientVersionList().get(0), "8.0.1");
    assertEquals(result.getCvList().get(1).getType().intValue(), 2);
    assertTrue(result.getCvList().get(1).getClientVersionList().isEmpty());
  }
}
