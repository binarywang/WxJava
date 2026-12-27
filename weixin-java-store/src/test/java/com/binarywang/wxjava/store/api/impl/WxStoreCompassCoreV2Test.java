package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.binarywang.wxjava.store.bean.compass.shop.v2.CompassShopDimensionsParam;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopSaleProfileV2Param;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopSaleProfileV2Response;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopTransactionAnalysisResponse;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

public class WxStoreCompassCoreV2Test extends WxStoreJsonRequestTestSupport {
  @Test
  public void shouldReturnTransactionMetricsAndCategoryHierarchy() throws WxErrorException {
    response = "{\"errcode\":0,\"dimension_list\":[{\"axis\":[{\"dim\":\"DIM_CATEGORY\",\"dim_value\":\"三级类目\"}],"
      + "\"metric\":{\"pay_gmv\":\"9981234567890123456\",\"product_click_uv\":\"23\","
      + "\"pay_gmv_per_product_cnt\":\"234.5\"},\"category\":{\"cat_id_1_\":\"11\",\"cat_id_2_\":\"12\","
      + "\"cat_id_3_\":\"13\",\"cat_name_3\":\"三级类目\"}}],"
      + "\"data_status\":{\"checked\":true,\"yesterday\":\"20261129\",\"yesterday_ready\":false,"
      + "\"errcode\":100240512,\"errmsg\":\"offline-status\"}}";
    CompassShopDimensionsParam param = new CompassShopDimensionsParam();
    param.setBeginDate("20261124");
    param.setEndDate("20261130");
    param.setDimensions(Collections.singletonList("DIM_CATEGORY"));

    ShopTransactionAnalysisResponse result = service.getCompassShopService().getTransactionAnalysis(param);

    verifyPost("/channels/ec/compass/shop/transaction/analysis",
      "{\"begin_date\":\"20261124\",\"end_date\":\"20261130\",\"dimensions\":[\"DIM_CATEGORY\"]}");
    assertTrue(result.isSuccess());
    ShopTransactionAnalysisResponse.Row row = result.getDimensionList().get(0);
    assertEquals(row.getAxis().get(0).getDim(), "DIM_CATEGORY");
    assertEquals(row.getAxis().get(0).getDimValue(), "三级类目");
    assertEquals(row.getMetric().getPayGmv(), "9981234567890123456");
    assertEquals(row.getMetric().getProductClickUv(), "23");
    assertEquals(row.getMetric().getPayGmvPerProductCnt(), "234.5");
    assertEquals(row.getCategory().getCatId1(), "11");
    assertEquals(row.getCategory().getCatId2(), "12");
    assertEquals(row.getCategory().getCatId3(), "13");
    assertEquals(row.getCategory().getCatName3(), "三级类目");
    assertTrue(result.getDataStatus().getChecked());
    assertFalse(result.getDataStatus().getYesterdayReady());
    assertEquals(result.getDataStatus().getErrCode(), 100240512);
  }

  @Test
  public void shouldReturnProfileDimensionsAndExactRatios() throws WxErrorException {
    response = "{\"errcode\":0,\"field_list\":[\"gender\"],\"data_list\":[{\"dim_key\":\"gender\","
      + "\"dim_value_list\":[{\"dim_value\":\"女\",\"user_cnt\":\"1200\",\"ratio\":\"0.35\"}]}]}";
    ShopSaleProfileV2Param param = new ShopSaleProfileV2Param();
    param.setBeginDate("20261124");
    param.setEndDate("20261129");
    param.setUserType("USER_BUY");
    param.setFieldList(Arrays.asList("gender", "age"));

    ShopSaleProfileV2Response result = service.getCompassShopService().getShopSaleProfileV2(param);

    verifyPost("/channels/ec/compass/shop/sale/profile", "{\"begin_date\":\"20261124\",\"end_date\":\"20261129\","
      + "\"user_type\":\"USER_BUY\",\"field_list\":[\"gender\",\"age\"]}");
    assertEquals(result.getFieldList(), Collections.singletonList("gender"));
    assertEquals(result.getDataList().get(0).getDimKey(), "gender");
    ShopSaleProfileV2Response.DimensionValue value = result.getDataList().get(0).getDimValueList().get(0);
    assertEquals(value.getDimValue(), "女");
    assertEquals(value.getUserCnt(), "1200");
    assertEquals(value.getRatio(), "0.35");
  }
}
