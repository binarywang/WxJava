package com.binarywang.wxjava.store.api;

import java.util.List;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.product.SkuStockBatchParam;
import com.binarywang.wxjava.store.bean.product.SkuStockBatchResponse;
import com.binarywang.wxjava.store.bean.product.SkuStockResponse;
import com.binarywang.wxjava.store.bean.product.stock.StockBatchV2Response;
import com.binarywang.wxjava.store.bean.product.stock.StockFlowParam;
import com.binarywang.wxjava.store.bean.product.stock.StockFlowResponse;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信小店商品库存服务。
 */
public interface WxStoreProductStockService {

  /**
   * 更新商品库存。
   *
   * @param productId 商品ID
   * @param skuId 商品sku_id
   * @param diffType 修改类型 1增加 2减少 3设置
   * @param num 增加、减少或者设置的库存值
   * @return 操作响应
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse updateStock(String productId, String skuId, Integer diffType, Integer num)
    throws WxErrorException;

  /**
   * 获取商品实时库存。
   *
   * @param productId 商品ID
   * @param skuId 商品sku_id
   * @return 库存响应
   * @throws WxErrorException 异常
   */
  SkuStockResponse getSkuStock(String productId, String skuId) throws WxErrorException;

  /**
   * 批量获取库存信息。
   *
   * @param productIds 商品ID列表，单次请求不超过50个
   * @return 库存信息
   * @throws WxErrorException 异常
   */
  SkuStockBatchResponse getSkuStockBatch(List<String> productIds) throws WxErrorException;

  /**
   * 获取商品库存流水。
   *
   * @param param 库存流水查询参数
   * @return 库存流水响应
   * @throws WxErrorException 异常
   */
  StockFlowResponse getStockFlow(StockFlowParam param) throws WxErrorException;

  /**
   * 批量获取商品全量库存.
   * 根据商品 ID 列表获取商品全量库存，并按库存类型拆分返回（单次最多 50 个商品 ID）。
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/channels/ec/product/stock/batchgetv2?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-product/stock/api_batchgetstockv2.html
   * </pre>
   *
   * @param productIds 商品 ID 列表，上限为 50
   * @return 商品全量库存响应
   * @throws IllegalArgumentException 参数为空、超过 50 个或包含空商品 ID 时抛出
   * @throws WxErrorException 微信接口调用失败
   */
  default StockBatchV2Response batchGetStockV2(List<String> productIds) throws WxErrorException {
    throw new UnsupportedOperationException("Product stock batchgetv2 is not supported by this implementation");
  }

  /**
   * 批量获取商品库存信息（支持指定库存类型 stock_type / finder_id / stock_type_id）.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/channels/ec/product/stock/batchget?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-product/stock/api_batchgetstock.html
   * </pre>
   *
   * @param param 批量查库存请求参数
   * @return 批量库存信息响应
   * @throws WxErrorException 微信接口调用失败
   */
  default SkuStockBatchResponse batchGetSkuStock(SkuStockBatchParam param) throws WxErrorException {
    throw new UnsupportedOperationException("Product stock batchget is not supported by this implementation");
  }
}
