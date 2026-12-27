package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;

import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopInsightCategoryListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopMarketMerchantRecommendResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopMarketProductRecommendResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopMarketRankParam;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopMarketSearchWordResponse;
import java.util.Arrays;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

public class WxStoreCompassMarketV2Test extends WxStoreJsonRequestTestSupport {
  private static final String BASE = "/channels/ec/compass/shop/market/";
  private static final String RANK_QUERY = "\"begin_date\":\"20261124\",\"end_date\":\"20261129\","
    + "\"cat_id\":[10000183,10000184],\"limit\":10,\"offset\":0";

  @Test
  public void shouldReadRecursiveCategoryTreeAndBusinessId() throws WxErrorException {
    response = "{\"errcode\":0,\"biz_id\":\"offline-business\",\"list\":[{\"categoryId\":10000183,"
      + "\"categoryName\":\"一级\",\"sub\":[{\"categoryId\":10000184,\"categoryName\":\"二级\","
      + "\"sub\":[{\"categoryId\":6935,\"categoryName\":\"三级\"}]}]}]}";

    ShopInsightCategoryListResponse result = service.getCompassShopService().listInsightCategories();

    verifyPost(BASE + "insight/category/list", "{}");
    assertEquals(result.getBizId(), "offline-business");
    ShopInsightCategoryListResponse.CategoryNode first = result.getList().get(0);
    assertEquals(first.getCategoryId(), Long.valueOf(10000183L));
    assertEquals(first.getSub().get(0).getCategoryName(), "二级");
    assertEquals(first.getSub().get(0).getSub().get(0).getCategoryId(), Long.valueOf(6935));
    assertEquals(first.getSub().get(0).getSub().get(0).getCategoryName(), "三级");
  }

  @Test
  public void shouldListRecommendedMerchantsWithCategoryIdsAndGrowthMetrics() throws WxErrorException {
    response = "{\"errcode\":0,\"total\":300,\"list\":[{\"rank_no\":1,\"shop_info\":{"
      + "\"shop_id\":\"offline-shop\",\"shop_name\":\"商家\",\"head_img_url\":\"https://example.org/icon.png\"},"
      + "\"metric\":{\"exposure_heat_index\":\"66-70\",\"pay_heat_index\":\"73-75\",\"pay_growth_index\":\"96-100\"}}]}";

    ShopMarketMerchantRecommendResponse result = service.getCompassShopService().listMerchantRecommendations(rank(2));

    verifyPost(BASE + "merchant/recommend", "{" + RANK_QUERY + ",\"rank_type\":2}");
    assertEquals(result.getTotal(), Long.valueOf(300));
    ShopMarketMerchantRecommendResponse.Entry entry = result.getList().get(0);
    assertEquals(entry.getRankNo(), Integer.valueOf(1));
    assertEquals(entry.getShopInfo().getShopId(), "offline-shop");
    assertEquals(entry.getShopInfo().getShopName(), "商家");
    assertEquals(entry.getMetric().getExposureHeatIndex(), "66-70");
    assertEquals(entry.getMetric().getPayGrowthIndex(), "96-100");
  }

  @Test
  public void shouldListRecommendedProductsAndReturnShopName() throws WxErrorException {
    response = "{\"errcode\":0,\"total\":500,\"list\":[{\"rank_no\":1,\"product_info\":{"
      + "\"product_id\":\"1511623042521344001\",\"shop_name\":\"小店\",\"selling_price\":\"999900\"},"
      + "\"metric\":{\"exposure_heat_index\":\"61-65\",\"pay_heat_index\":\"91-95\"}}]}";

    ShopMarketProductRecommendResponse result = service.getCompassShopService().listProductRecommendations(rank(1));

    verifyPost(BASE + "product/recommend", "{" + RANK_QUERY + ",\"rank_type\":1}");
    assertEquals(result.getTotal(), Long.valueOf(500));
    ShopMarketProductRecommendResponse.Entry entry = result.getList().get(0);
    assertEquals(entry.getProductInfo().getShopName(), "小店");
    assertEquals(entry.getProductInfo().getProductId(), "1511623042521344001");
    assertEquals(entry.getProductInfo().getSellingPrice(), "999900");
    assertEquals(entry.getMetric().getPayHeatIndex(), "91-95");
  }

  @Test
  public void shouldPreserveSearchWordIndexAndClickRateBuckets() throws WxErrorException {
    response = "{\"errcode\":0,\"total\":42,\"list\":[{\"rank_no\":2,\"metric\":{\"query\":\"雨衣\","
      + "\"expose_uv_index\":\"91-95\",\"expose_uv_growth_rate_index\":\"86-90\",\"click_rate_bucket\":\"5%-7.5%\"}}]}";

    ShopMarketSearchWordResponse.Entry entry = service.getCompassShopService().listMarketSearchWords(rank(2))
      .getList().get(0);

    verifyPost(BASE + "search/word", "{" + RANK_QUERY + ",\"rank_type\":2}");
    assertEquals(entry.getRankNo(), Integer.valueOf(2));
    assertEquals(entry.getMetric().getQuery(), "雨衣");
    assertEquals(entry.getMetric().getExposeUvIndex(), "91-95");
    assertEquals(entry.getMetric().getExposeUvGrowthRateIndex(), "86-90");
    assertEquals(entry.getMetric().getClickRateBucket(), "5%-7.5%");
  }

  private static ShopMarketRankParam rank(int type) {
    ShopMarketRankParam param = new ShopMarketRankParam();
    param.setBeginDate("20261124");
    param.setEndDate("20261129");
    param.setCategoryIds(Arrays.asList(10000183L, 10000184L));
    param.setRankType(type);
    param.setLimit(10);
    param.setOffset(0L);
    return param;
  }
}
