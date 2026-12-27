package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaSceneListResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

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
}
