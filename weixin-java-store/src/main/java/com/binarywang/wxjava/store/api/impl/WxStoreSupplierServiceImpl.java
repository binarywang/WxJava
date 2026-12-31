package com.binarywang.wxjava.store.api.impl;

import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreSupplierService;
import com.binarywang.wxjava.store.bean.base.StreamPageParam;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.supplier.DistributeTypeResponse;
import com.binarywang.wxjava.store.bean.supplier.DropshipAssignRequest;
import com.binarywang.wxjava.store.bean.supplier.DropshipDetailResponse;
import com.binarywang.wxjava.store.bean.supplier.DropshipListRequest;
import com.binarywang.wxjava.store.bean.supplier.DropshipListResponse;
import com.binarywang.wxjava.store.bean.supplier.DropshipResponse;
import com.binarywang.wxjava.store.bean.supplier.DropshipSearchRequest;
import com.binarywang.wxjava.store.bean.supplier.InviteSupplierRequest;
import com.binarywang.wxjava.store.bean.supplier.ProductDistributeRequest;
import com.binarywang.wxjava.store.bean.supplier.ProductListResponse;
import com.binarywang.wxjava.store.bean.supplier.SupplierInfoResponse;
import com.binarywang.wxjava.store.bean.supplier.SupplierListResponse;
import com.binarywang.wxjava.store.bean.supplier.SupplyOrderDetailResponse;
import com.binarywang.wxjava.store.bean.supplier.SupplyOrderListRequest;
import com.binarywang.wxjava.store.bean.supplier.SupplyOrderListResponse;
import com.binarywang.wxjava.store.bean.supplier.SupplyOrderSearchRequest;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonHelper;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.ASSIGN_DROPSHIP_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.CANCEL_DROPSHIP_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.GET_DISTRIBUTE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.GET_DROPSHIP_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.GET_DROPSHIP_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.GET_PRODUCT_DEFAULT_DISTRIBUTE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.GET_PRODUCT_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.GET_SUPPLIER_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.GET_SUPPLY_ORDER_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.INVITE_SUPPLIER_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.LIST_SUPPLY_ORDER_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.SEARCH_DROPSHIP_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.SEARCH_SUPPLY_ORDER_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.SET_ALL_DISTRIBUTION_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.SET_MANUALLY_DISTRIBUTE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Supplier.SET_PRODUCT_DISTRIBUTE_URL;

/**
 * 微信小店代发管理服务。
 *
 * @author <a href="https://github.com/github-copilot">GitHub Copilot</a>
 */
@Slf4j
public class WxStoreSupplierServiceImpl implements WxStoreSupplierService {

  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreSupplierServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public SupplierListResponse getSupplierList() throws WxErrorException {
    return getSupplierList(null, null);
  }

  @Override
  public SupplierListResponse getSupplierList(Integer pageSize, String nextKey) throws WxErrorException {
    StreamPageParam param = new StreamPageParam(pageSize, nextKey);
    String respJson = shopService.post(GET_SUPPLIER_LIST_URL, param);
    return ResponseUtils.decode(respJson, SupplierListResponse.class);
  }

  @Override
  public DistributeTypeResponse getDistribute() throws WxErrorException {
    String respJson = shopService.post(GET_DISTRIBUTE_URL, "{}");
    return ResponseUtils.decode(respJson, DistributeTypeResponse.class);
  }

  @Override
  public WxStoreBaseResponse setManuallyDistribute() throws WxErrorException {
    String respJson = shopService.post(SET_MANUALLY_DISTRIBUTE_URL, "{}");
    return ResponseUtils.decode(respJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse setAllDistribute(String supplierId) throws WxErrorException {
    if (StringUtils.isBlank(supplierId)) {
      throw new IllegalArgumentException("supplierId不能为空");
    }
    JsonObject req = GsonHelper.buildJsonObject("supplier_id", supplierId);
    String respJson = shopService.post(SET_ALL_DISTRIBUTION_URL, req);
    return ResponseUtils.decode(respJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse setProductDistribute(ProductDistributeRequest req) throws WxErrorException {
    if (req == null || StringUtils.isBlank(req.getSupplierId())
      || req.getProductIdList() == null || req.getProductIdList().isEmpty()) {
      throw new IllegalArgumentException("req、supplierId与productIdList不能为空");
    }
    String respJson = shopService.post(SET_PRODUCT_DISTRIBUTE_URL, req);
    return ResponseUtils.decode(respJson, WxStoreBaseResponse.class);
  }

  @Override
  public SupplierInfoResponse getProductDefaultDistribute(String productId) throws WxErrorException {
    if (StringUtils.isBlank(productId)) {
      throw new IllegalArgumentException("productId不能为空");
    }
    JsonObject req = GsonHelper.buildJsonObject("product_id", productId);
    String respJson = shopService.post(GET_PRODUCT_DEFAULT_DISTRIBUTE_URL, req);
    return ResponseUtils.decode(respJson, SupplierInfoResponse.class);
  }

  @Override
  public ProductListResponse getProductList(String supplierId) throws WxErrorException {
    if (StringUtils.isBlank(supplierId)) {
      throw new IllegalArgumentException("supplierId不能为空");
    }
    JsonObject req = GsonHelper.buildJsonObject("supplier_id", supplierId);
    String respJson = shopService.post(GET_PRODUCT_LIST_URL, req);
    return ResponseUtils.decode(respJson, ProductListResponse.class);
  }

  @Override
  public DropshipResponse assignOrder(DropshipAssignRequest req) throws WxErrorException {
    if (req == null || StringUtils.isBlank(req.getOrderId())
      || (StringUtils.isBlank(req.getSupplierId()) && StringUtils.isBlank(req.getSupplierAppid()))) {
      throw new IllegalArgumentException("req、orderId与supplierId/supplierAppid不能为空");
    }
    return shopService.postSensitive(ASSIGN_DROPSHIP_URL, JsonUtils.encode(req), DropshipResponse.class);
  }

  @Override
  public WxStoreBaseResponse cancelDropship(String orderId) throws WxErrorException {
    if (StringUtils.isBlank(orderId)) {
      throw new IllegalArgumentException("orderId不能为空");
    }
    JsonObject req = GsonHelper.buildJsonObject("order_id", orderId);
    return shopService.postSensitive(CANCEL_DROPSHIP_URL, req.toString(), WxStoreBaseResponse.class);
  }

  @Override
  public DropshipDetailResponse getDropship(String orderId) throws WxErrorException {
    if (StringUtils.isBlank(orderId)) {
      throw new IllegalArgumentException("orderId不能为空");
    }
    JsonObject req = GsonHelper.buildJsonObject("order_id", orderId);
    return shopService.postSensitive(GET_DROPSHIP_URL, req.toString(), DropshipDetailResponse.class);
  }

  @Override
  public DropshipListResponse listDropship(DropshipListRequest req) throws WxErrorException {
    if (req == null) {
      throw new IllegalArgumentException("req不能为空");
    }
    return shopService.postSensitive(GET_DROPSHIP_LIST_URL, JsonUtils.encode(req), DropshipListResponse.class);
  }

  @Override
  public DropshipListResponse searchDropship(DropshipSearchRequest req) throws WxErrorException {
    if (req == null) {
      throw new IllegalArgumentException("req不能为空");
    }
    return shopService.postSensitive(SEARCH_DROPSHIP_URL, JsonUtils.encode(req), DropshipListResponse.class);
  }

  @Override
  public WxStoreBaseResponse inviteSupplier(InviteSupplierRequest req) throws WxErrorException {
    if (req == null || StringUtils.isBlank(req.getSupplierAppid())) {
      throw new IllegalArgumentException("req与supplierAppid不能为空");
    }
    if (req.getServiceId() != null && req.getServiceId() <= 0L) {
      throw new IllegalArgumentException("serviceId若传入则必须为正整数");
    }
    return shopService.postSensitive(INVITE_SUPPLIER_URL, JsonUtils.encode(req), WxStoreBaseResponse.class);
  }

  @Override
  public SupplyOrderListResponse listSupplyOrder(SupplyOrderListRequest req) throws WxErrorException {
    if (req == null) {
      throw new IllegalArgumentException("req不能为空");
    }
    if (StringUtils.isBlank(req.getOrderId())
      && req.getCreateTimeRange() == null && req.getUpdateTimeRange() == null) {
      throw new IllegalArgumentException("createTimeRange与updateTimeRange至少填写一个");
    }
    validateTimeRange(req.getCreateTimeRange(), "createTimeRange");
    validateTimeRange(req.getUpdateTimeRange(), "updateTimeRange");
    validatePageInfo(req.getPageInfo(), false);
    return shopService.postSensitive(LIST_SUPPLY_ORDER_URL, JsonUtils.encode(req), SupplyOrderListResponse.class);
  }

  @Override
  public SupplyOrderDetailResponse getSupplyOrder(String supplyOrderId) throws WxErrorException {
    if (StringUtils.isBlank(supplyOrderId)) {
      throw new IllegalArgumentException("supplyOrderId不能为空");
    }
    String reqJson = JsonUtils.encode(Collections.singletonMap("supply_order_id", supplyOrderId));
    return shopService.postSensitive(GET_SUPPLY_ORDER_URL, reqJson, SupplyOrderDetailResponse.class);
  }

  @Override
  public SupplyOrderListResponse searchSupplyOrder(SupplyOrderSearchRequest req) throws WxErrorException {
    if (req == null || req.getSearchCondition() == null) {
      throw new IllegalArgumentException("req与searchCondition不能为空");
    }
    SupplyOrderSearchRequest.SearchCondition cond = req.getSearchCondition();
    boolean hasCondition = cond.getOrderId() != null
      || StringUtils.isNotBlank(cond.getSupplierAppid())
      || cond.getStatus() != null
      || cond.getCreateTimeRange() != null
      || StringUtils.isNotBlank(cond.getWaybillId())
      || cond.getOrderCreateTimeRange() != null
      || StringUtils.isNotBlank(cond.getProductCode())
      || StringUtils.isNotBlank(cond.getSpuName())
      || StringUtils.isNotBlank(cond.getTelLast4())
      || StringUtils.isNotBlank(cond.getUserName())
      || StringUtils.isNotBlank(cond.getSupplierAppname())
      || StringUtils.isNotBlank(cond.getMerchantNotes())
      || cond.getUpdateTimeRange() != null;
    if (!hasCondition) {
      throw new IllegalArgumentException("searchCondition至少需要设置一个查询字段");
    }
    validateTimeRange(cond.getCreateTimeRange(), "createTimeRange");
    validateTimeRange(cond.getOrderCreateTimeRange(), "orderCreateTimeRange");
    validateTimeRange(cond.getUpdateTimeRange(), "updateTimeRange");
    validatePageInfo(req.getPageInfo(), true);
    if (req.getPageInfo().getOffset() == null) {
      throw new IllegalArgumentException("pageInfo.offset不能为空");
    }
    return shopService.postSensitive(SEARCH_SUPPLY_ORDER_URL, JsonUtils.encode(req), SupplyOrderListResponse.class);
  }

  static void validateTimeRange(SupplyOrderListRequest.TimeRange range, String name) {
    if (range == null) {
      return;
    }
    if (range.getStartTime() == null || range.getEndTime() == null
      || range.getStartTime() < 0L || range.getEndTime() < 0L
      || range.getEndTime() < range.getStartTime()
      || range.getEndTime() - range.getStartTime() > 7L * 24 * 3600) {
      throw new IllegalArgumentException(name + "起止时间非法或跨度超过7天");
    }
  }

  static void validatePageInfo(SupplyOrderListRequest.PageInfo page, boolean required) {
    if (page == null) {
      if (required) {
        throw new IllegalArgumentException("pageInfo不能为空");
      }
      return;
    }
    if (page.getLimit() == null || page.getLimit() <= 0
      || (page.getOffset() != null && page.getOffset() < 0)) {
      throw new IllegalArgumentException("pageInfo.limit必须为正整数且offset不能为负数");
    }
  }
}
