package com.binarywang.wxjava.store.api.impl;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop.FINDER_AUTH_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop.FINDER_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop.GET_FINDER_OVERALL_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop.GET_FINDER_PRODUCT_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop.GET_FINDER_PRODUCT_OVERALL_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop.GET_LIVE_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop.GET_SHOP_OVERALL_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop.GET_SHOP_PRODUCT_DATA_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop.GET_SHOP_PRODUCT_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop.GET_SHOP_SALE_PROFILE_DATA_URL;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreCompassShopService;
import com.binarywang.wxjava.store.bean.compass.CompassFinderBaseParam;
import com.binarywang.wxjava.store.bean.compass.shop.CompassFinderIdParam;
import com.binarywang.wxjava.store.bean.compass.shop.FinderAuthListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.FinderListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.FinderOverallResponse;
import com.binarywang.wxjava.store.bean.compass.shop.FinderProductListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.FinderProductOverallResponse;
import com.binarywang.wxjava.store.bean.compass.shop.ShopLiveListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.ShopOverallResponse;
import com.binarywang.wxjava.store.bean.compass.shop.ShopProductDataParam;
import com.binarywang.wxjava.store.bean.compass.shop.ShopProductDataResponse;
import com.binarywang.wxjava.store.bean.compass.shop.ShopProductListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.ShopSaleProfileDataParam;
import com.binarywang.wxjava.store.bean.compass.shop.ShopSaleProfileDataResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.*;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.CompassShop;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信小店 罗盘商家版 服务实现
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxStoreCompassShopServiceImpl implements WxStoreCompassShopService {

  /**
   * 微信商店服务
   */
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreCompassShopServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {this.shopService = shopService;}

  @Override
  public ShopOverallResponse getShopOverall(String ds) throws WxErrorException {
    if (StringUtils.isBlank(ds)) {
      throw new IllegalArgumentException("ds不能为空");
    }
    CompassFinderBaseParam param = new CompassFinderBaseParam(ds);
    String resJson = shopService.post(GET_SHOP_OVERALL_URL, param);
    return ResponseUtils.decode(resJson, ShopOverallResponse.class);
  }

  @Override
  public FinderAuthListResponse getFinderAuthorizationList() throws WxErrorException {
    String resJson = shopService.post(FINDER_AUTH_LIST_URL, "{}");
    return ResponseUtils.decode(resJson, FinderAuthListResponse.class);
  }

  @Override
  public FinderListResponse getFinderList(String ds) throws WxErrorException {
    if (StringUtils.isBlank(ds)) {
      throw new IllegalArgumentException("ds不能为空");
    }
    CompassFinderBaseParam param = new CompassFinderBaseParam(ds);
    String resJson = shopService.post(FINDER_LIST_URL, param);
    return ResponseUtils.decode(resJson, FinderListResponse.class);
  }

  @Override
  public FinderOverallResponse getFinderOverall(String ds) throws WxErrorException {
    if (StringUtils.isBlank(ds)) {
      throw new IllegalArgumentException("ds不能为空");
    }
    CompassFinderBaseParam param = new CompassFinderBaseParam(ds);
    String resJson = shopService.post(GET_FINDER_OVERALL_URL, param);
    return ResponseUtils.decode(resJson, FinderOverallResponse.class);
  }

  @Override
  public FinderProductListResponse getFinderProductList(String ds, String finderId) throws WxErrorException {
    if (StringUtils.isBlank(ds) || StringUtils.isBlank(finderId)) {
      throw new IllegalArgumentException("ds与finderId不能为空");
    }
    CompassFinderIdParam param = new CompassFinderIdParam(ds, finderId);
    String resJson = shopService.post(GET_FINDER_PRODUCT_LIST_URL, param);
    return ResponseUtils.decode(resJson, FinderProductListResponse.class);
  }

  @Override
  public FinderProductOverallResponse getFinderProductOverall(String ds, String finderId) throws WxErrorException {
    if (StringUtils.isBlank(ds) || StringUtils.isBlank(finderId)) {
      throw new IllegalArgumentException("ds与finderId不能为空");
    }
    CompassFinderIdParam param = new CompassFinderIdParam(ds, finderId);
    String resJson = shopService.post(GET_FINDER_PRODUCT_OVERALL_URL, param);
    return ResponseUtils.decode(resJson, FinderProductOverallResponse.class);
  }

  @Override
  public ShopLiveListResponse getShopLiveList(String ds, String finderId) throws WxErrorException {
    if (StringUtils.isBlank(ds) || StringUtils.isBlank(finderId)) {
      throw new IllegalArgumentException("ds与finderId不能为空");
    }
    CompassFinderIdParam param = new CompassFinderIdParam(ds, finderId);
    String resJson = shopService.post(GET_LIVE_LIST_URL, param);
    return ResponseUtils.decode(resJson, ShopLiveListResponse.class);
  }

  @Override
  public ShopProductDataResponse getShopProductData(String ds, String productId) throws WxErrorException {
    if (StringUtils.isBlank(ds) || StringUtils.isBlank(productId)) {
      throw new IllegalArgumentException("ds与productId不能为空");
    }
    ShopProductDataParam param = new ShopProductDataParam(ds, productId);
    String resJson = shopService.post(GET_SHOP_PRODUCT_DATA_URL, param);
    return ResponseUtils.decode(resJson, ShopProductDataResponse.class);
  }

  @Override
  public ShopProductListResponse getShopProductList(String ds) throws WxErrorException {
    if (StringUtils.isBlank(ds)) {
      throw new IllegalArgumentException("ds不能为空");
    }
    CompassFinderBaseParam param = new CompassFinderBaseParam(ds);
    String resJson = shopService.post(GET_SHOP_PRODUCT_LIST_URL, param);
    return ResponseUtils.decode(resJson, ShopProductListResponse.class);
  }

  @Override
  public ShopSaleProfileDataResponse getShopSaleProfileData(String ds, Integer type) throws WxErrorException {
    if (StringUtils.isBlank(ds) || type == null) {
      throw new IllegalArgumentException("ds与type不能为空");
    }
    ShopSaleProfileDataParam param = new ShopSaleProfileDataParam(ds, type);
    String resJson = shopService.post(GET_SHOP_SALE_PROFILE_DATA_URL, param);
    return ResponseUtils.decode(resJson, ShopSaleProfileDataResponse.class);
  }

  @Override
  public ShopTransactionAnalysisResponse getTransactionAnalysis(CompassShopDimensionsParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.TRANSACTION_ANALYSIS_URL, JsonUtils.encode(param), ShopTransactionAnalysisResponse.class);
  }

  @Override
  public ShopSaleProfileV2Response getShopSaleProfileV2(ShopSaleProfileV2Param param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.SALE_PROFILE_V2_URL, JsonUtils.encode(param), ShopSaleProfileV2Response.class);
  }

  @Override
  public ShopLiveAnalysisResponse getLiveAnalysis(CompassShopDimensionsParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.LIVE_ANALYSIS_V2_URL, JsonUtils.encode(param), ShopLiveAnalysisResponse.class);
  }

  @Override
  public ShopLiveDetailResponse getLiveDetail(CompassShopDimensionsParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.LIVE_DETAIL_V2_URL, JsonUtils.encode(param), ShopLiveDetailResponse.class);
  }

  @Override
  public ShopLiveInsightResponse getLiveInsight(ShopMediaInsightParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.LIVE_INSIGHT_V2_URL, mediaInsightBody(param), ShopLiveInsightResponse.class);
  }

  @Override
  public ShopVideoAnalysisResponse getVideoAnalysis(CompassShopDimensionsParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.VIDEO_ANALYSIS_V2_URL, JsonUtils.encode(param), ShopVideoAnalysisResponse.class);
  }

  @Override
  public ShopVideoDetailResponse getVideoDetail(CompassShopDimensionsParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.VIDEO_DETAIL_V2_URL, JsonUtils.encode(param), ShopVideoDetailResponse.class);
  }

  @Override
  public ShopVideoInsightResponse getVideoInsight(ShopMediaInsightParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.VIDEO_INSIGHT_V2_URL, mediaInsightBody(param), ShopVideoInsightResponse.class);
  }

  private static String mediaInsightBody(ShopMediaInsightParam param) {
    if (param.getCategoryId() != null && param.getCategoryIdPath() != null) {
      throw new IllegalArgumentException("单个类目 ID 与类目路径只能填写一种");
    }
    JsonObject body = JsonParser.parseString(JsonUtils.encode(param)).getAsJsonObject();
    if (param.getCategoryIdPath() != null) {
      JsonArray categoryIds = new JsonArray();
      param.getCategoryIdPath().forEach(categoryIds::add);
      body.add("cat_id", categoryIds);
    } else if (param.getCategoryId() != null) {
      body.addProperty("cat_id", param.getCategoryId());
    }
    return body.toString();
  }

  @Override
  public ShopProductAnalysisResponse getProductAnalysis(ShopProductAnalysisParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.PRODUCT_ANALYSIS_V2_URL, JsonUtils.encode(param), ShopProductAnalysisResponse.class);
  }

  @Override
  public ShopProductCardRecommendResponse getProductCardRecommendation(CompassShopPagedDimensionsParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.PRODUCT_CARD_RECOMMEND_V2_URL, JsonUtils.encode(param), ShopProductCardRecommendResponse.class);
  }

  @Override
  public ShopProductCardSearchResponse getProductCardSearch(CompassShopPagedDimensionsParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.PRODUCT_CARD_SEARCH_V2_URL, JsonUtils.encode(param), ShopProductCardSearchResponse.class);
  }

  @Override
  public ShopProductDetailV2Response getProductDetail(ShopProductDetailV2Param param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.PRODUCT_DETAIL_V2_URL, JsonUtils.encode(param), ShopProductDetailV2Response.class);
  }

  @Override
  public ShopInsightCategoryListResponse listInsightCategories() throws WxErrorException {
    return shopService.postSensitive(CompassShop.INSIGHT_CATEGORY_LIST_V2_URL, "{}", ShopInsightCategoryListResponse.class);
  }

  @Override
  public ShopMarketMerchantRecommendResponse listMerchantRecommendations(ShopMarketRankParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.MARKET_MERCHANT_RECOMMEND_V2_URL, JsonUtils.encode(param), ShopMarketMerchantRecommendResponse.class);
  }

  @Override
  public ShopMarketProductRecommendResponse listProductRecommendations(ShopMarketRankParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.MARKET_PRODUCT_RECOMMEND_V2_URL, JsonUtils.encode(param), ShopMarketProductRecommendResponse.class);
  }

  @Override
  public ShopMarketSearchWordResponse listMarketSearchWords(ShopMarketRankParam param) throws WxErrorException {
    return shopService.postSensitive(CompassShop.MARKET_SEARCH_WORD_V2_URL, JsonUtils.encode(param), ShopMarketSearchWordResponse.class);
  }
}
