package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;

import com.binarywang.wxjava.store.bean.compass.shop.v2.CompassShopDimensionsParam;
import com.binarywang.wxjava.store.bean.compass.shop.v2.CompassShopPagedDimensionsParam;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopProductAnalysisParam;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopProductAnalysisResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopProductCardRecommendResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopProductCardSearchResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopProductDetailV2Param;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopProductDetailV2Response;
import java.util.Arrays;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

public class WxStoreCompassProductV2Test extends WxStoreJsonRequestTestSupport {
  private static final String BASE = "/channels/ec/compass/shop/product/";
  private static final String PRODUCT = "1511623042521344001";
  private static final String DATES = "\"begin_date\":\"20261124\",\"end_date\":\"20261129\"";

  @Test
  public void shouldReadProductMetricsAndPagination() throws WxErrorException {
    response = "{\"errcode\":0,\"total\":41,\"dimension_list\":[{\"axis\":[],"
      + "\"product_info\":{\"product_id\":\"" + PRODUCT + "\",\"selling_price\":\"9900\"},"
      + "\"metric\":{\"product_click_uv\":\"30\",\"add_shop_cart_pay_ratio\":\"0.2500\","
      + "\"platform_predict_commission\":\"250\",\"captain_actual_commission\":\"5400\",\"refund_order_cnt\":\"7\"}}]}";
    ShopProductAnalysisParam param = dimensions(new ShopProductAnalysisParam(), "DIM_PRODUCT");
    param.setProductId(PRODUCT);
    param.setLimit(10);
    param.setOffset(0L);

    ShopProductAnalysisResponse response = service.getCompassShopService().getProductAnalysis(param);

    verifyPost(BASE + "analysis", "{" + DATES + ",\"dimensions\":[\"DIM_PRODUCT\"],\"product_id\":\""
      + PRODUCT + "\",\"limit\":10,\"offset\":0}");
    assertEquals(response.getTotal(), Long.valueOf(41));
    ShopProductAnalysisResponse.Row row = response.getDimensionList().get(0);
    assertEquals(row.getProductInfo().getProductId(), PRODUCT);
    assertEquals(row.getProductInfo().getSellingPrice(), "9900");
    assertEquals(row.getMetric().getAddShopCartPayRatio(), "0.2500");
    assertEquals(row.getMetric().getPlatformPredictCommission(), "250");
    assertEquals(row.getMetric().getCaptainActualCommission(), "5400");
    assertEquals(row.getMetric().getRefundOrderCnt(), "7");
  }

  @Test
  public void shouldReadShopAndCardRecommendation() throws WxErrorException {
    response = "{\"errcode\":0,\"total\":100,\"dimension_list\":[{\"axis\":[],"
      + "\"product_info\":{\"product_id\":\"" + PRODUCT + "\",\"product_name\":\"离线商品\"},"
      + "\"metric\":{\"product_view_uv\":\"20\",\"product_view_to_click_uv_ratio\":\"0.12\","
      + "\"product_click_to_pay_cnt_ratio\":\"0.111\"}}]}";
    CompassShopPagedDimensionsParam param = dimensions(new CompassShopPagedDimensionsParam(), "DIM_PRODUCT");
    param.setLimit(5);
    param.setOffset(7L);

    ShopProductCardRecommendResponse.Row row = service.getCompassShopService().getProductCardRecommendation(param)
      .getDimensionList().get(0);

    verifyPost(BASE + "card/recommend", "{" + DATES + ",\"dimensions\":[\"DIM_PRODUCT\"],\"limit\":5,\"offset\":7}");
    assertEquals(row.getProductInfo().getProductName(), "离线商品");
    assertEquals(row.getMetric().getProductViewUv(), "20");
    assertEquals(row.getMetric().getProductViewToClickUvRatio(), "0.12");
    assertEquals(row.getMetric().getProductClickToPayCntRatio(), "0.111");
  }

  @Test
  public void shouldSearchProductCardsAndDecodeQueryRanking() throws WxErrorException {
    response = "{\"errcode\":0,\"total\":12,\"dimension_list\":["
      + "{\"axis\":[{\"dim\":\"DIM_SEARCH_WORD\",\"dim_value\":\"雨衣\"}],"
      + "\"search_word_info\":{\"query\":\"雨衣\",\"rank_index\":2},\"metric\":{\"pay_gmv\":\"9980\"}}]}";
    CompassShopPagedDimensionsParam param = dimensions(new CompassShopPagedDimensionsParam(), "DIM_DAY", "DIM_SEARCH_WORD");

    ShopProductCardSearchResponse.Row row = service.getCompassShopService().getProductCardSearch(param)
      .getDimensionList().get(0);

    verifyPost(BASE + "card/search", "{" + DATES + ",\"dimensions\":[\"DIM_DAY\",\"DIM_SEARCH_WORD\"]}");
    assertEquals(row.getAxis().get(0).getDimValue(), "雨衣");
    assertEquals(row.getSearchWordInfo().getQuery(), "雨衣");
    assertEquals(row.getSearchWordInfo().getRankIndex(), Integer.valueOf(2));
    assertEquals(row.getMetric().getPayGmv(), "9980");
  }

  @Test
  public void shouldReadProductDetailsWithAdditionalRatesAndSkuInfo() throws WxErrorException {
    response = "{\"errcode\":0,\"product_info\":{\"product_id\":\"" + PRODUCT + "\"},\"dimension_list\":["
      + "{\"axis\":[],\"account_info\":{\"account_id\":\"offline-account\",\"account_type\":3},"
      + "\"sku_info\":{\"sku_name\":\"标准\",\"pay_gmv\":\"9980\",\"pay_refund_product_cnt\":\"2\"},"
      + "\"metric\":{\"quality_refund_rate\":\"0.121\",\"complaint_rate\":\"0.011\",\"pay_uv\":\"23\"}}]}";
    ShopProductDetailV2Param param = dimensions(new ShopProductDetailV2Param(), "DIM_SKU");
    param.setProductId(PRODUCT);

    ShopProductDetailV2Response result = service.getCompassShopService().getProductDetail(param);

    verifyPost(BASE + "detail", "{" + DATES + ",\"dimensions\":[\"DIM_SKU\"],\"product_id\":\"" + PRODUCT + "\"}");
    assertEquals(result.getProductInfo().getProductId(), PRODUCT);
    ShopProductDetailV2Response.Row row = result.getDimensionList().get(0);
    assertEquals(row.getAccountInfo().getAccountType(), Integer.valueOf(3));
    assertEquals(row.getSkuInfo().getSkuName(), "标准");
    assertEquals(row.getSkuInfo().getPayRefundProductCnt(), "2");
    assertEquals(row.getMetric().getQualityRefundRate(), "0.121");
    assertEquals(row.getMetric().getComplaintRate(), "0.011");
    assertEquals(row.getMetric().getPayUv(), "23");
  }

  private static <T extends CompassShopDimensionsParam> T dimensions(T param, String... values) {
    param.setBeginDate("20261124");
    param.setEndDate("20261129");
    param.setDimensions(Arrays.asList(values));
    return param;
  }
}
