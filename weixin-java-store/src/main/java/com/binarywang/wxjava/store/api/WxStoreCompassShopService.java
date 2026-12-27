package com.binarywang.wxjava.store.api;

import com.binarywang.wxjava.store.bean.compass.shop.FinderAuthListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.FinderListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.FinderOverallResponse;
import com.binarywang.wxjava.store.bean.compass.shop.FinderProductListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.FinderProductOverallResponse;
import com.binarywang.wxjava.store.bean.compass.shop.ShopLiveListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.ShopOverallResponse;
import com.binarywang.wxjava.store.bean.compass.shop.ShopProductDataResponse;
import com.binarywang.wxjava.store.bean.compass.shop.ShopProductListResponse;
import com.binarywang.wxjava.store.bean.compass.shop.ShopSaleProfileDataResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.*;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信小店 罗盘商家版服务
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
public interface WxStoreCompassShopService {

  /**
   * 获取电商概览数据
   *
   * @param ds 日期，格式 yyyyMMdd
   * @return 电商概览数据
   *
   * @throws WxErrorException 异常
   */
  ShopOverallResponse getShopOverall(String ds) throws WxErrorException;

  /**
   * 获取授权视频号列表
   *
   * @return 获取授权视频号列表
   *
   * @throws WxErrorException 异常
   */
  FinderAuthListResponse getFinderAuthorizationList() throws WxErrorException;

  /**
   * 获取带货达人列表
   *
   * @param ds 日期，格式 yyyyMMdd
   * @return 带货达人列表
   *
   * @throws WxErrorException 异常
   */
  FinderListResponse getFinderList(String ds) throws WxErrorException;

  /**
   * 获取带货数据概览
   *
   * @param ds 日期，格式 yyyyMMdd
   * @return 带货数据概览
   *
   * @throws WxErrorException 异常
   */
  FinderOverallResponse getFinderOverall(String ds) throws WxErrorException;

  /**
   * 获取带货达人商品列表
   *
   * @param ds       日期，格式YYYYMMDD
   * @param finderId 视频号ID
   * @return 带货达人商品列表
   *
   * @throws WxErrorException 异常
   */
  FinderProductListResponse getFinderProductList(String ds, String finderId) throws WxErrorException;

  /**
   * 获取带货达人详情
   *
   * @param ds       日期，格式YYYYMMDD
   * @param finderId 视频号ID
   * @return 带货达人详情
   *
   * @throws WxErrorException 异常
   */
  FinderProductOverallResponse getFinderProductOverall(String ds, String finderId) throws WxErrorException;

  /**
   * 获取店铺开播列表
   *
   * @param ds       日期，格式YYYYMMDD
   * @param finderId 视频号ID
   * @return 店铺开播列表
   *
   * @throws WxErrorException 异常
   */
  ShopLiveListResponse getShopLiveList(String ds, String finderId) throws WxErrorException;

  /**
   * 获取商品详细信息
   *
   * @param ds        日期，格式YYYYMMDD
   * @param productId 商品id
   * @return 商品详细信息
   *
   * @throws WxErrorException 异常
   */
  ShopProductDataResponse getShopProductData(String ds, String productId) throws WxErrorException;

  /**
   * 获取商品列表
   *
   * @param ds 日期，格式YYYYMMDD
   * @return 商品列表
   *
   * @throws WxErrorException 异常
   */
  ShopProductListResponse getShopProductList(String ds) throws WxErrorException;

  /**
   * 获取店铺人群数据
   *
   * @param ds   日期，格式 yyyyMMdd
   * @param type 用户类型，1商品曝光用户 2商品点击用户 3购买用户 4首购用户 5复购用户
   * @return 店铺人群数据
   *
   * @throws WxErrorException 异常
   */
  ShopSaleProfileDataResponse getShopSaleProfileData(String ds, Integer type) throws WxErrorException;


  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_transaction-analysis-v2.html">成交分析</a>。
   *
   * @param param 查询日期区间及拆分维度，可查询当天实时数据
   * @return 成交指标、维度和数据准备状态
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopTransactionAnalysisResponse getTransactionAnalysis(CompassShopDimensionsParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_sale-profile-v2.html">获取店铺人群数据</a>。
   *
   * @param param 查询日期区间、人群类型和维度，结束日期最晚为昨天
   * @return 各维度的人群数量和占比
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopSaleProfileV2Response getShopSaleProfileV2(ShopSaleProfileV2Param param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_live-analysis-v2.html">直播分析</a>。
   *
   * @param param 查询日期区间和拆分维度，可查询当天实时数据
   * @return 各维度的直播指标和帐号信息
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopLiveAnalysisResponse getLiveAnalysis(CompassShopDimensionsParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_live-detail-v2.html">直播明细</a>。
   *
   * @param param 查询日期区间和拆分维度，可查询当天实时数据
   * @return 直播详情及各维度的直播指标
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopLiveDetailResponse getLiveDetail(CompassShopDimensionsParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_live-insight-v2.html">直播洞察</a>。
   *
   * @param param 日期区间、类目、交易来源和分页条件，结束日期最晚为昨天
   * @return 直播洞察榜单
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopLiveInsightResponse getLiveInsight(ShopMediaInsightParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_video-analysis-v2.html">短视频分析</a>。
   *
   * @param param 查询日期区间和拆分维度，可查询当天实时数据
   * @return 各维度的短视频指标和帐号信息
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopVideoAnalysisResponse getVideoAnalysis(CompassShopDimensionsParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_video-detail-v2.html">短视频明细</a>。
   *
   * @param param 查询日期区间和拆分维度，可查询当天实时数据
   * @return 短视频详情及各维度的指标
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopVideoDetailResponse getVideoDetail(CompassShopDimensionsParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_video-insight-v2.html">短视频洞察</a>。
   *
   * @param param 日期区间、类目、交易来源和分页条件，结束日期最晚为昨天
   * @return 短视频洞察榜单
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopVideoInsightResponse getVideoInsight(ShopMediaInsightParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_product-analysis-v2.html">商品分析</a>。
   *
   * @param param 查询日期区间、拆分维度及可选商品 ID，按商品维度查询可分页
   * @return 商品分析指标及分页总数
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopProductAnalysisResponse getProductAnalysis(ShopProductAnalysisParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_product-card-recommend-v2.html">小店与卡包推荐数据</a>。
   *
   * @param param 查询日期区间、拆分维度和分页，可查询当天实时数据
   * @return 小店与卡包推荐的商品卡数据
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopProductCardRecommendResponse getProductCardRecommendation(CompassShopPagedDimensionsParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_product-card-search-v2.html">商品卡搜索</a>。
   *
   * @param param 查询日期区间、拆分维度和分页，结束日期最晚为昨天
   * @return 商品卡搜索数据，含搜索词或商品信息
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopProductCardSearchResponse getProductCardSearch(CompassShopPagedDimensionsParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_product-detail-v2.html">商品详情</a>。
   *
   * @param param 商品 ID、日期区间和拆分维度，可查询当天实时数据
   * @return 商品详情、指标及所请求维度的帐号或 SKU 信息
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopProductDetailV2Response getProductDetail(ShopProductDetailV2Param param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_insight-category-v2.html">洞察类目列表</a>。
   *
   * @return 小店有权限使用的分级类目树
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopInsightCategoryListResponse listInsightCategories() throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_merchant-recommend-v2.html">商家推荐</a>。
   *
   * @param param 日期区间、类目路径、榜单类型和分页，结束日期最晚为昨天
   * @return 商家推荐及各热度指标
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopMarketMerchantRecommendResponse listMerchantRecommendations(ShopMarketRankParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_product-recommend-v2.html">商品推荐</a>。
   *
   * @param param 日期区间、类目路径、榜单类型和分页，结束日期最晚为昨天
   * @return 市场商品推荐和各热度指标
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopMarketProductRecommendResponse listProductRecommendations(ShopMarketRankParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/compass/v2/api_search-word-v2.html">搜索词</a>。
   *
   * @param param 日期区间、类目路径、榜单类型和分页，结束日期最晚为昨天
   * @return 搜索词及曝光和点击指标
   * @throws WxErrorException 微信接口调用失败
   */
  default ShopMarketSearchWordResponse listMarketSearchWords(ShopMarketRankParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }
}
