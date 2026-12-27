package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaImmediateDeliveryService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.delivery.WaybillGoodsInfo;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressUpdateFollowWaybillGoodsRequest;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaExpressFollowWaybillGoodsTest {

  @Test
  public void updateFollowWaybillGoodsUsesOfficialRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/express/delivery/open_msg/update_follow_waybill_goods";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaImmediateDeliveryService express = new WxMaImmediateDeliveryServiceImpl(service);
    WxMaBaseResponse result = express.updateFollowWaybillGoods(WxMaExpressUpdateFollowWaybillGoodsRequest.builder()
        .waybillToken("FAKE_WAYBILL_TOKEN").openid("FAKE_OPENID").goodsInfo(goods()).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"waybill_token\":\"FAKE_WAYBILL_TOKEN\",\"openid\":\"FAKE_OPENID\","
        + "\"goods_info\":{\"detail_list\":[{\"goods_name\":\"示例商品\",\"goods_img_url\":\"https://example.test/goods\"}]}}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }


  private WaybillGoodsInfo goods() {
    WaybillGoodsInfo.GoodsItem item = new WaybillGoodsInfo.GoodsItem();
    item.setGoodsName("示例商品");
    item.setGoodsImgUrl("https://example.test/goods");
    return new WaybillGoodsInfo(Collections.singletonList(item));
  }
}
