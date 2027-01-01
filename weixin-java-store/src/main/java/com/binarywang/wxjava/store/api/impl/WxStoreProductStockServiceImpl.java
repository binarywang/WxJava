package com.binarywang.wxjava.store.api.impl;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Spu.SPU_GET_STOCK_BATCH_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Spu.SPU_GET_STOCK_BATCH_V2_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Spu.SPU_GET_STOCK_FLOW_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Spu.SPU_GET_STOCK_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Spu.SPU_UPDATE_STOCK_URL;

import java.util.List;
import com.binarywang.wxjava.store.api.WxStoreProductStockService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.product.SkuStockBatchParam;
import com.binarywang.wxjava.store.bean.product.SkuStockBatchResponse;
import com.binarywang.wxjava.store.bean.product.SkuStockParam;
import com.binarywang.wxjava.store.bean.product.SkuStockResponse;
import com.binarywang.wxjava.store.bean.product.stock.StockBatchV2Response;
import com.binarywang.wxjava.store.bean.product.stock.StockFlowParam;
import com.binarywang.wxjava.store.bean.product.stock.StockFlowResponse;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信小店商品库存服务实现。
 */
public class WxStoreProductStockServiceImpl implements WxStoreProductStockService {

  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreProductStockServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public WxStoreBaseResponse updateStock(String productId, String skuId, Integer diffType, Integer num)
    throws WxErrorException {
    if (StringUtils.isBlank(productId) || StringUtils.isBlank(skuId) || diffType == null || num == null) {
      throw new IllegalArgumentException("productId、skuId、diffType与num不能为空");
    }
    SkuStockParam param = new SkuStockParam(productId, skuId, diffType, num);
    String reqJson = JsonUtils.encode(param);
    String resJson = shopService.post(SPU_UPDATE_STOCK_URL, reqJson);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public SkuStockResponse getSkuStock(String productId, String skuId) throws WxErrorException {
    if (StringUtils.isBlank(productId) || StringUtils.isBlank(skuId)) {
      throw new IllegalArgumentException("productId与skuId不能为空");
    }
    JsonObject req = new JsonObject();
    req.addProperty("product_id", productId);
    req.addProperty("sku_id", skuId);
    String resJson = shopService.post(SPU_GET_STOCK_URL, req.toString());
    return ResponseUtils.decode(resJson, SkuStockResponse.class);
  }

  @Override
  public SkuStockBatchResponse getSkuStockBatch(List<String> productIds) throws WxErrorException {
    if (productIds == null || productIds.isEmpty() || productIds.size() > 50) {
      throw new IllegalArgumentException("商品ID列表不能为空且单次请求不能超过50个");
    }
    SkuStockBatchParam param = new SkuStockBatchParam(productIds);
    String reqJson = JsonUtils.encode(param);
    String resJson = shopService.post(SPU_GET_STOCK_BATCH_URL, reqJson);
    return ResponseUtils.decode(resJson, SkuStockBatchResponse.class);
  }

  @Override
  public StockFlowResponse getStockFlow(StockFlowParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getProductId()) || StringUtils.isBlank(param.getSkuId())) {
      throw new IllegalArgumentException("param、productId与skuId不能为空");
    }
    String reqJson = JsonUtils.encode(param);
    String resJson = shopService.post(SPU_GET_STOCK_FLOW_URL, reqJson);
    return ResponseUtils.decode(resJson, StockFlowResponse.class);
  }

  @Override
  public StockBatchV2Response batchGetStockV2(List<String> productIds) throws WxErrorException {
    if (productIds == null || productIds.isEmpty() || productIds.size() > 50) {
      throw new IllegalArgumentException("商品ID列表不能为空且单次请求不能超过50个");
    }
    for (String productId : productIds) {
      if (StringUtils.isBlank(productId)) {
        throw new IllegalArgumentException("商品ID不能为空");
      }
    }
    SkuStockBatchParam param = new SkuStockBatchParam(productIds);
    String reqJson = JsonUtils.encode(param);
    String resJson = shopService.post(SPU_GET_STOCK_BATCH_V2_URL, reqJson);
    return ResponseUtils.decode(resJson, StockBatchV2Response.class);
  }

  @Override
  public SkuStockBatchResponse batchGetSkuStock(SkuStockBatchParam param) throws WxErrorException {
    if (param == null || param.getProductIds() == null || param.getProductIds().isEmpty()
      || param.getProductIds().size() > 50) {
      throw new IllegalArgumentException("商品ID列表不能为空且单次请求不能超过50个");
    }
    for (String productId : param.getProductIds()) {
      if (StringUtils.isBlank(productId)) {
        throw new IllegalArgumentException("商品ID不能为空");
      }
    }
    if (Integer.valueOf(1).equals(param.getStockType()) && StringUtils.isBlank(param.getFinderId())) {
      throw new IllegalArgumentException("stockType为1时finderId不能为空");
    }
    if (param.getStockType() != null && param.getStockType() != 0 && param.getStockType() != 1
      && StringUtils.isBlank(param.getStockTypeId())) {
      throw new IllegalArgumentException("stockType为非0/1类型时stockTypeId不能为空");
    }
    String reqJson = JsonUtils.encode(param);
    String resJson = shopService.post(SPU_GET_STOCK_BATCH_URL, reqJson);
    return ResponseUtils.decode(resJson, SkuStockBatchResponse.class);
  }
}
