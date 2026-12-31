package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.after.SyncWorkOrderParam;
import com.binarywang.wxjava.store.bean.supplier.DropshipAssignRequest;
import com.binarywang.wxjava.store.bean.supplier.DropshipDetailResponse;
import com.binarywang.wxjava.store.bean.supplier.DropshipInfo;
import com.binarywang.wxjava.store.bean.supplier.DropshipListRequest;
import com.binarywang.wxjava.store.bean.supplier.DropshipListResponse;
import com.binarywang.wxjava.store.bean.supplier.DropshipResponse;
import com.binarywang.wxjava.store.bean.supplier.DropshipSearchRequest;
import com.binarywang.wxjava.store.bean.supplier.ProductDistributeRequest;
import com.binarywang.wxjava.store.bean.warehouse.PriorityLocationParam;
import com.binarywang.wxjava.store.bean.warehouse.WarehouseLocation;
import com.binarywang.wxjava.store.bean.warehouse.WarehouseParam;
import com.binarywang.wxjava.store.bean.warehouse.WarehouseStockParam;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants;
import java.util.Collections;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

/**
 * 微信小店供货商、代发订单与区域仓库（Audit3 子域 4 及 P2 回归）单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreSupplierAndWarehouseAudit3Test extends WxStoreJsonRequestTestSupport {

  @Test
  public void testSupplierAndDropshipSensitiveChannelValidationAndDesensitization() throws Exception {
    assertThrows(IllegalArgumentException.class, () -> service.getSupplierService().setAllDistribute(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getSupplierService().setProductDistribute(null));
    assertThrows(IllegalArgumentException.class,
      () -> service.getSupplierService().getProductDefaultDistribute(""));
    assertThrows(IllegalArgumentException.class, () -> service.getSupplierService().getProductList(null));
    assertThrows(IllegalArgumentException.class, () -> service.getSupplierService().assignOrder(null));
    assertThrows(IllegalArgumentException.class, () -> service.getSupplierService().cancelDropship(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getSupplierService().getDropship(""));
    assertThrows(IllegalArgumentException.class, () -> service.getSupplierService().listDropship(null));
    assertThrows(IllegalArgumentException.class, () -> service.getSupplierService().searchDropship(null));

    ProductDistributeRequest distReq = new ProductDistributeRequest();
    distReq.setSupplierId("sup_01");
    distReq.setProductIdList(Collections.singletonList("spu_01"));
    assertTrue(service.getSupplierService().setProductDistribute(distReq).isSuccess());
    verifyPost("/channels/ec/supplier/relation/set_product_distribute",
      "{\"supplier_id\":\"sup_01\",\"product_id_list\":[\"spu_01\"]}");

    DropshipAssignRequest assignReq = new DropshipAssignRequest();
    assignReq.setOrderId("secret_order_1001");
    assignReq.setSupplierAppid("wx_sup_appid_01");
    assignReq.setDropshipProductList(Collections.singletonList(
      new DropshipAssignRequest.DropshipProduct("spu_01", "sku_01", 2)));
    assertFalse(assignReq.toString().contains("secret_order_1001"));
    assertFalse(assignReq.toString().contains("wx_sup_appid_01"));
    assertFalse(assignReq.toString().contains("spu_01"));

    response = "{\"errcode\":0,\"order_id\":\"secret_order_1001\",\"supplier_id\":\"sup_01\",\"dropship_id\":\"ds_999\"}";
    DropshipResponse assignResp = service.getSupplierService().assignOrder(assignReq);
    assertEquals(assignResp.getDropshipId(), "ds_999");
    assertFalse(assignResp.toString().contains("secret_order_1001"));
    assertFalse(assignResp.toString().contains("sup_01"));
    assertFalse(assignResp.toString().contains("ds_999"));
    verifyPost("/channels/ec/order/dropship/assign",
      "{\"order_id\":\"secret_order_1001\",\"supplier_appid\":\"wx_sup_appid_01\","
        + "\"dropship_product_list\":[{\"spu_id\":\"spu_01\",\"sku_id\":\"sku_01\",\"product_cnt\":2}]}");

    response = "{\"errcode\":0,\"dropship_info\":{\"order_id\":\"secret_order_1001\",\"supplier_id\":\"sup_01\",\"ds_order_id\":\"ds_999\"}}";
    DropshipDetailResponse detailResp = service.getSupplierService().getDropship("secret_order_1001");
    assertEquals(detailResp.getDropshipInfo().getDropshipId(), "ds_999");
    assertFalse(detailResp.toString().contains("secret_order_1001"));
    assertFalse(detailResp.toString().contains("ds_999"));
    assertFalse(detailResp.getDropshipInfo().toString().contains("secret_order_1001"));
    verifyPost("/channels/ec/order/dropship/get", "{\"order_id\":\"secret_order_1001\"}");

    DropshipListRequest listReq = new DropshipListRequest();
    listReq.setSupplierId("sup_secret_01");
    listReq.setPageSize(10);
    assertFalse(listReq.toString().contains("sup_secret_01"));

    response = "{\"errcode\":0,\"dropship_list\":[{\"order_id\":\"secret_order_1001\",\"ds_order_id\":\"ds_999\"}],\"has_more\":false}";
    DropshipListResponse listResp = service.getSupplierService().listDropship(listReq);
    assertEquals(listResp.getDropshipList().size(), 1);
    assertFalse(listResp.toString().contains("secret_order_1001"));
    verifyPost("/channels/ec/order/dropship/list", "{\"supplier_id\":\"sup_secret_01\",\"page_size\":10}");

    DropshipSearchRequest searchReq = new DropshipSearchRequest();
    searchReq.setSupplierId("sup_secret_01");
    searchReq.setOrderId("secret_order_1001");
    searchReq.setDropshipId("ds_999");
    assertFalse(searchReq.toString().contains("sup_secret_01"));
    assertFalse(searchReq.toString().contains("secret_order_1001"));
    assertFalse(searchReq.toString().contains("ds_999"));
    service.getSupplierService().searchDropship(searchReq);
    verifyPost("/channels/ec/order/dropship/search",
      "{\"supplier_id\":\"sup_secret_01\",\"order_id\":\"secret_order_1001\",\"dropship_id\":\"ds_999\"}");

    response = "{\"errcode\":0}";
    assertTrue(service.getSupplierService().cancelDropship("secret_order_1001").isSuccess());
    verifyPost("/channels/ec/order/dropship/cancel", "{\"order_id\":\"secret_order_1001\"}");

    // 验证代发接口显式走 postSensitive 敏感通道
    BaseWxStoreServiceImpl<?, ?> mockSvc = mock(BaseWxStoreServiceImpl.class);
    when(mockSvc.postSensitive(any(String.class), any(String.class), any(Class.class)))
      .thenReturn(new DropshipResponse());
    WxStoreSupplierServiceImpl supplierImpl = new WxStoreSupplierServiceImpl(mockSvc);
    supplierImpl.assignOrder(assignReq);
    verify(mockSvc).postSensitive(eq(WxStoreApiUrlConstants.Supplier.ASSIGN_DROPSHIP_URL),
      any(String.class), eq(DropshipResponse.class));

    DropshipInfo info = new DropshipInfo();
    info.setOrderId("ord_01");
    info.setSupplierId("sup_01");
    info.setDropshipId("ds_01");
    assertFalse(info.toString().contains("ord_01"));
    assertFalse(info.toString().contains("sup_01"));
    assertFalse(info.toString().contains("ds_01"));
  }

  @Test
  public void testWarehouseJsonSafetyAndValidation() throws Exception {
    assertThrows(IllegalArgumentException.class, () -> service.getWarehouseService().createWarehouse(null));
    assertThrows(IllegalArgumentException.class, () -> service.getWarehouseService().listWarehouse(0, null));
    assertThrows(IllegalArgumentException.class, () -> service.getWarehouseService().getWarehouse(" "));
    assertThrows(IllegalArgumentException.class,
      () -> service.getWarehouseService().updateWarehouse(" ", "n", "i"));
    assertThrows(IllegalArgumentException.class,
      () -> service.getWarehouseService().addWarehouseArea("wh1", Collections.emptyList()));
    assertThrows(IllegalArgumentException.class,
      () -> service.getWarehouseService().deleteWarehouseArea(" ", Collections.singletonList(new WarehouseLocation())));
    assertThrows(IllegalArgumentException.class, () -> service.getWarehouseService().setWarehousePriority(null));
    assertThrows(IllegalArgumentException.class,
      () -> service.getWarehouseService().getWarehousePriority(null, null, null, null));
    assertThrows(IllegalArgumentException.class, () -> service.getWarehouseService().updateWarehouseStock(null));
    assertThrows(IllegalArgumentException.class,
      () -> service.getWarehouseService().getWarehouseStock("", "sku1", "wh1"));

    WarehouseParam createParam = new WarehouseParam();
    createParam.setOutWarehouseId("wh_01");
    createParam.setName("华东仓");
    createParam.setIntro("江浙沪专线");
    assertTrue(service.getWarehouseService().createWarehouse(createParam).isSuccess());
    verifyPost("/channels/ec/warehouse/create",
      "{\"out_warehouse_id\":\"wh_01\",\"name\":\"华东仓\",\"intro\":\"江浙沪专线\"}");

    // 含双引号防 JSON 注入验证
    assertTrue(service.getWarehouseService().updateWarehouse("wh\"01", "仓\"名", "简\"介").isSuccess());
    verifyPost("/channels/ec/warehouse/detail/update",
      "{\"out_warehouse_id\":\"wh\\\"01\",\"name\":\"仓\\\"名\",\"intro\":\"简\\\"介\"}");

    PriorityLocationParam priorityParam = new PriorityLocationParam();
    priorityParam.setAddressId1(310000);
    priorityParam.setPrioritySort(Collections.singletonList("wh_01"));
    assertTrue(service.getWarehouseService().setWarehousePriority(priorityParam).isSuccess());
    verifyPost("/channels/ec/warehouse/address/prioritysort/set",
      "{\"address_id1\":310000,\"priority_sort\":[\"wh_01\"]}");

    WarehouseStockParam stockParam = new WarehouseStockParam();
    stockParam.setOutWarehouseId("wh_01");
    stockParam.setProductId("p_01");
    stockParam.setSkuId("s_01");
    stockParam.setDiffType(1);
    stockParam.setNum(5);
    assertTrue(service.getWarehouseService().updateWarehouseStock(stockParam).isSuccess());
    verifyPost("/channels/ec/warehouse/stock/update",
      "{\"product_id\":\"p_01\",\"sku_id\":\"s_01\",\"diff_type\":1,\"num\":5,\"out_warehouse_id\":\"wh_01\"}");
  }

  @Test
  public void testSyncWorkOrderParamDesensitizationP2Regression() {
    SyncWorkOrderParam.WorkOrderPicture picture = new SyncWorkOrderParam.WorkOrderPicture();
    picture.setTmpMediaId("SECRET_MEDIA_TOKEN_9988");

    SyncWorkOrderParam.WorkOrderMedia media = new SyncWorkOrderParam.WorkOrderMedia();
    media.setType(1);
    media.setPicture(picture);

    SyncWorkOrderParam.WorkOrderItem item = new SyncWorkOrderParam.WorkOrderItem();
    item.setStatus(2);
    item.setDesc("用户手机号13800138000投诉隐私描述");
    item.setMediaList(Collections.singletonList(media));

    SyncWorkOrderParam.WorkOrderInfo info = new SyncWorkOrderParam.WorkOrderInfo();
    info.setVersion(1);
    info.setWorkOrderId("wo_1001");
    info.setItems(Collections.singletonList(item));

    SyncWorkOrderParam param = new SyncWorkOrderParam();
    param.setComplaintId("cmp_1001");
    param.setWorkOrderInfo(info);

    assertFalse(picture.toString().contains("SECRET_MEDIA_TOKEN_9988"));
    assertFalse(media.toString().contains("SECRET_MEDIA_TOKEN_9988"));
    assertFalse(item.toString().contains("13800138000"));
    assertFalse(item.toString().contains("SECRET_MEDIA_TOKEN_9988"));
    assertFalse(info.toString().contains("13800138000"));
    assertFalse(param.toString().contains("13800138000"));
    assertFalse(param.toString().contains("SECRET_MEDIA_TOKEN_9988"));
    assertTrue(JsonUtils.encode(param).contains("SECRET_MEDIA_TOKEN_9988"));
  }
}
