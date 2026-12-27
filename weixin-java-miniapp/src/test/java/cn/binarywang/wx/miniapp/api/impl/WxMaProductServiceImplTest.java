package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.product.WxMinishopAddGoodsSkuData;
import cn.binarywang.wx.miniapp.bean.product.WxMinishopResult;
import cn.binarywang.wx.miniapp.bean.product.WxMinishopSku;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Product.Sku.PRODUCT_BATCH_ADD_SKU_URL;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

/**
 * {@link WxMaProductServiceImpl} 单元测试。
 */
public class WxMaProductServiceImplTest {

  @Test
  public void testMinishopGoodsBatchAddSku() throws WxErrorException {
    WxMaService wxMaService = mock(WxMaService.class);
    when(wxMaService.post(anyString(), any(JsonObject.class))).thenReturn("{\"errcode\":0,\"data\":["
      + "{\"sku_id\":11,\"out_sku_id\":\"sku-1\",\"create_time\":\"2020-01-01 00:00:00\"},"
      + "{\"sku_id\":12,\"out_sku_id\":\"sku-2\",\"create_time\":\"2020-01-01 00:00:00\"}]}");

    WxMinishopResult<List<WxMinishopAddGoodsSkuData>> result = new WxMaProductServiceImpl(wxMaService)
      .minishopGoodsBatchAddSku(Arrays.asList(newSku("sku-1", 1300), newSku("sku-2", 1500)));

    ArgumentCaptor<JsonObject> requestBody = ArgumentCaptor.forClass(JsonObject.class);
    verify(wxMaService).post(eq(PRODUCT_BATCH_ADD_SKU_URL), requestBody.capture());
    assertEquals(requestBody.getValue().toString(), "{\"skus\":["
      + "{\"out_sku_id\":\"sku-1\",\"sale_price\":1300},"
      + "{\"out_sku_id\":\"sku-2\",\"sale_price\":1500}]}");
    assertEquals(result.getData().size(), 2);
    assertEquals(result.getData().get(1).getOutSkuId(), "sku-2");
  }

  private WxMinishopSku newSku(String outSkuId, Integer salePrice) {
    WxMinishopSku sku = new WxMinishopSku();
    sku.setOutSkuId(outSkuId);
    sku.setSalePrice(salePrice);
    return sku;
  }
}
