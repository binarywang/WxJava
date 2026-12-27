package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.productcoupon.*;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.testng.Assert.assertEquals;

public class ProductCouponStockServiceTest {

  @Test
  public void createStock() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"stock_id\":\"stock\"}");
    CreateStockRequest request = new CreateStockRequest()
      .setOutRequestNo("request")
      .setStock(new StockSettings()
        .setRemark("stock"))
      .setBrandId("brand");
    CouponStock result = client.getProductCouponService().createStock("product_coupon_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "s",
      "{\"out_request_no\":\"request\",\"stock\":{\"remark\":\"stock\"},\"brand_id\":\"brand\"}");
    assertEquals(result.getStockId(), "stock");
  }

  @Test
  public void listStocks() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"stock_list\":[{\"stock_id\":\"id\"}]}");
    ListStocksRequest request = new ListStocksRequest()
      .setPageSize(20)
      .setPageToken("下页 &+")
      .setBrandId("brand");
    CouponStockPage result = client.getProductCouponService().listStocks("product_coupon_id /+", request);
    client.check("GET", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "s?page_size=20&page_token=%E4%B8%8B%E9%A1%B5%20%26%2B&brand_id=brand",
      null);
    assertEquals(result.getStockList().get(0).getStockId(), "id");
  }

  @Test
  public void getStock() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"stock_id\":\"stock\"}");
    GetStockRequest request = new GetStockRequest()
      .setBrandId("brand");
    CouponStock result = client.getProductCouponService().getStock("product_coupon_id /+", "stock_id /+", request);
    client.check("GET", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "s/stock_id%20%2F%2B?brand_id=brand",
      null);
    assertEquals(result.getStockId(), "stock");
  }

  @Test
  public void updateStock() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"stock_id\":\"stock\"}");
    UpdateStockRequest request = new UpdateStockRequest()
      .setOutRequestNo("request")
      .setNotifyConfig(new NotifyConfig()
        .setNotifyAppid("app"))
      .setBrandId("brand");
    CouponStock result = client.getProductCouponService().updateStock("product_coupon_id /+", "stock_id /+", request);
    client.check("PATCH", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "s/stock_id%20%2F%2B",
      "{\"out_request_no\":\"request\",\"notify_config\":{\"notify_appid\":\"app\"},"
      + "\"brand_id\":\"brand\"}");
    assertEquals(result.getStockId(), "stock");
  }

  @Test
  public void updateStockBudget() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"stock_id\":\"stock\"}");
    UpdateStockBudgetRequest request = new UpdateStockBudgetRequest()
      .setOutRequestNo("request")
      .setUpdateMode("INCREASE")
      .setTargetMaxCount(10000L)
      .setBrandId("brand");
    CouponStock result = client.getProductCouponService().updateStockBudget("product_coupon_id /+", "stock_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "s/stock_id%20%2F%2B/update-budget",
      "{\"out_request_no\":\"request\",\"update_mode\":\"INCREASE\",\"target_max_count\":10000,"
      + "\"brand_id\":\"brand\"}");
    assertEquals(result.getStockId(), "stock");
  }

  @Test
  public void deactivateStock() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"stock_id\":\"stock\"}");
    DeactivateCouponRequest request = new DeactivateCouponRequest()
      .setOutRequestNo("request")
      .setDeactivateReason("expired")
      .setBrandId("brand");
    CouponStock result = client.getProductCouponService().deactivateStock("product_coupon_id /+", "stock_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "s/stock_id%20%2F%2B/deactivate",
      "{\"out_request_no\":\"request\",\"deactivate_reason\":\"expired\",\"brand_id\":\"brand\"}");
    assertEquals(result.getStockId(), "stock");
  }

  @Test
  public void associateStores() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"failed_store_list\":[{\"code\":\"fail\"}]}");
    AssociateStoresRequest request = new AssociateStoresRequest()
      .setStoreList(Collections.singletonList(new CouponStore()
        .setStoreId("shop")))
      .setBrandId("brand");
    StoreAssociationResult result = client.getProductCouponService().associateStores("product_coupon_id /+", "stock_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "s/stock_id%20%2F%2B/associate-stores",
      "{\"store_list\":[{\"store_id\":\"shop\"}],\"brand_id\":\"brand\"}");
    assertEquals(result.getFailedStoreList().get(0).getCode(), "fail");
  }

  @Test
  public void listStores() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"store_list\":[{\"store_id\":\"id\"}]}");
    ListStoresRequest request = new ListStoresRequest()
      .setPageSize(20)
      .setPageToken("下页 &+")
      .setBrandId("brand");
    CouponStorePage result = client.getProductCouponService().listStores("product_coupon_id /+", "stock_id /+", request);
    client.check("GET", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "s/stock_id%20%2F%2B/associated-stores?page_size=20&"
      + "page_token=%E4%B8%8B%E9%A1%B5%20%26%2B&brand_id=brand",
      null);
    assertEquals(result.getStoreList().get(0).getStoreId(), "id");
  }

  @Test
  public void disassociateStores() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"failed_store_list\":[{\"code\":\"fail\"}]}");
    AssociateStoresRequest request = new AssociateStoresRequest()
      .setStoreList(Collections.singletonList(new CouponStore()
        .setStoreId("shop")))
      .setBrandId("brand");
    StoreAssociationResult result = client.getProductCouponService().disassociateStores("product_coupon_id /+", "stock_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "s/stock_id%20%2F%2B/disassociate-stores",
      "{\"store_list\":[{\"store_id\":\"shop\"}],\"brand_id\":\"brand\"}");
    assertEquals(result.getFailedStoreList().get(0).getCode(), "fail");
  }

  @Test
  public void uploadCouponCodes() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient("{\"failed_code_list\":[{\"message\":\"duplicate\"}]}");
    UploadCouponCodesRequest request = new UploadCouponCodesRequest()
      .setOutRequestNo("request")
      .setCodeList(Collections.singletonList("c1"))
      .setBrandId("brand");
    UploadCouponCodesResult result = client.getProductCouponService().uploadCouponCodes("product_coupon_id /+", "stock_id /+", request);
    client.check("POST", "/v3/marketing/partner/product-coupon/product-coupons/product_coupon_id%20%2F%2B/stock"
      + "s/stock_id%20%2F%2B/upload-coupon-codes",
      "{\"out_request_no\":\"request\",\"code_list\":[\"c1\"],\"brand_id\":\"brand\"}");
    assertEquals(result.getFailedCodeList().get(0).getMessage(), "duplicate");
  }
}
