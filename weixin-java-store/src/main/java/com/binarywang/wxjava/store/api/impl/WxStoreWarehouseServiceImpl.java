package com.binarywang.wxjava.store.api.impl;


import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Warehouse.ADD_COVER_AREA_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Warehouse.ADD_WAREHOUSE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Warehouse.DELETE_COVER_AREA_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Warehouse.GET_WAREHOUSE_PRIORITY_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Warehouse.GET_WAREHOUSE_STOCK_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Warehouse.GET_WAREHOUSE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Warehouse.LIST_WAREHOUSE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Warehouse.SET_WAREHOUSE_PRIORITY_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Warehouse.UPDATE_WAREHOUSE_STOCK_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Warehouse.UPDATE_WAREHOUSE_URL;

import com.google.gson.JsonObject;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import com.binarywang.wxjava.store.api.WxStoreWarehouseService;
import com.binarywang.wxjava.store.bean.base.StreamPageParam;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.warehouse.LocationPriorityResponse;
import com.binarywang.wxjava.store.bean.warehouse.PriorityLocationParam;
import com.binarywang.wxjava.store.bean.warehouse.StockGetParam;
import com.binarywang.wxjava.store.bean.warehouse.UpdateLocationParam;
import com.binarywang.wxjava.store.bean.warehouse.WarehouseIdsResponse;
import com.binarywang.wxjava.store.bean.warehouse.WarehouseLocation;
import com.binarywang.wxjava.store.bean.warehouse.WarehouseLocationParam;
import com.binarywang.wxjava.store.bean.warehouse.WarehouseParam;
import com.binarywang.wxjava.store.bean.warehouse.WarehouseResponse;
import com.binarywang.wxjava.store.bean.warehouse.WarehouseStockParam;
import com.binarywang.wxjava.store.bean.warehouse.WarehouseStockResponse;
import com.binarywang.wxjava.store.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonHelper;

/**
 * 微信小店 区域仓库服务实现
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxStoreWarehouseServiceImpl implements WxStoreWarehouseService {

  /** 微信商店服务 */
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreWarehouseServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public WxStoreBaseResponse createWarehouse(WarehouseParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getOutWarehouseId())
      || StringUtils.isBlank(param.getName()) || StringUtils.isBlank(param.getIntro())) {
      throw new IllegalArgumentException("param、outWarehouseId、name与intro不能为空");
    }
    String resJson = shopService.post(ADD_WAREHOUSE_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WarehouseIdsResponse listWarehouse(Integer pageSize, String nextKey) throws WxErrorException {
    if (pageSize != null && pageSize <= 0) {
      throw new IllegalArgumentException("pageSize必须为正整数");
    }
    StreamPageParam param = new StreamPageParam(pageSize, nextKey);
    String resJson = shopService.post(LIST_WAREHOUSE_URL, param);
    return ResponseUtils.decode(resJson, WarehouseIdsResponse.class);
  }

  @Override
  public WarehouseResponse getWarehouse(String outWarehouseId) throws WxErrorException {
    if (StringUtils.isBlank(outWarehouseId)) {
      throw new IllegalArgumentException("outWarehouseId不能为空");
    }
    String reqJson = GsonHelper.buildJsonObject("out_warehouse_id", outWarehouseId).toString();
    String resJson = shopService.post(GET_WAREHOUSE_URL, reqJson);
    return ResponseUtils.decode(resJson, WarehouseResponse.class);
  }

  @Override
  public WxStoreBaseResponse updateWarehouse(String outWarehouseId, String name, String intro)
    throws WxErrorException {
    if (StringUtils.isBlank(outWarehouseId) || StringUtils.isBlank(name) || StringUtils.isBlank(intro)) {
      throw new IllegalArgumentException("outWarehouseId、name与intro不能为空");
    }
    JsonObject req = new JsonObject();
    req.addProperty("out_warehouse_id", outWarehouseId);
    req.addProperty("name", name);
    req.addProperty("intro", intro);
    String resJson = shopService.post(UPDATE_WAREHOUSE_URL, req.toString());
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse addWarehouseArea(String outWarehouseId, List<WarehouseLocation> coverLocations)
    throws WxErrorException {
    if (StringUtils.isBlank(outWarehouseId) || coverLocations == null || coverLocations.isEmpty()) {
      throw new IllegalArgumentException("outWarehouseId与coverLocations不能为空");
    }
    UpdateLocationParam param = new UpdateLocationParam(outWarehouseId, coverLocations);
    String resJson = shopService.post(ADD_COVER_AREA_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse deleteWarehouseArea(String outWarehouseId, List<WarehouseLocation> coverLocations)
    throws WxErrorException {
    if (StringUtils.isBlank(outWarehouseId) || coverLocations == null || coverLocations.isEmpty()) {
      throw new IllegalArgumentException("outWarehouseId与coverLocations不能为空");
    }
    UpdateLocationParam param = new UpdateLocationParam(outWarehouseId, coverLocations);
    String resJson = shopService.post(DELETE_COVER_AREA_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse setWarehousePriority(PriorityLocationParam param) throws WxErrorException {
    if (param == null || param.getPrioritySort() == null || param.getPrioritySort().isEmpty()) {
      throw new IllegalArgumentException("param与prioritySort不能为空");
    }
    String resJson = shopService.post(SET_WAREHOUSE_PRIORITY_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public LocationPriorityResponse getWarehousePriority(Integer addressId1, Integer addressId2, Integer addressId3,
    Integer addressId4) throws WxErrorException {
    if (addressId1 == null && addressId2 == null && addressId3 == null && addressId4 == null) {
      throw new IllegalArgumentException("区域地址编码至少传入一个");
    }
    WarehouseLocationParam param = new WarehouseLocationParam(addressId1, addressId2, addressId3, addressId4);
    String resJson = shopService.post(GET_WAREHOUSE_PRIORITY_URL, param);
    return ResponseUtils.decode(resJson, LocationPriorityResponse.class);
  }

  @Override
  public WxStoreBaseResponse updateWarehouseStock(WarehouseStockParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getOutWarehouseId())
      || StringUtils.isBlank(param.getProductId()) || StringUtils.isBlank(param.getSkuId())) {
      throw new IllegalArgumentException("param、outWarehouseId、productId与skuId不能为空");
    }
    String resJson = shopService.post(UPDATE_WAREHOUSE_STOCK_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WarehouseStockResponse getWarehouseStock(String productId, String skuId, String outWarehouseId)
    throws WxErrorException {
    if (StringUtils.isBlank(productId) || StringUtils.isBlank(skuId) || StringUtils.isBlank(outWarehouseId)) {
      throw new IllegalArgumentException("productId、skuId与outWarehouseId不能为空");
    }
    StockGetParam param = new StockGetParam(productId, skuId, outWarehouseId);
    String resJson = shopService.post(GET_WAREHOUSE_STOCK_URL, param);
    return ResponseUtils.decode(resJson, WarehouseStockResponse.class);
  }
}
