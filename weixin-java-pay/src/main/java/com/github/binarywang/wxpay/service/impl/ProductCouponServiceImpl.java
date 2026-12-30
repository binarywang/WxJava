package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.productcoupon.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.ProductCouponService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.WechatPayUploadHttpPost;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RequiredArgsConstructor
public class ProductCouponServiceImpl implements ProductCouponService {
  private static final Gson GSON = new Gson();
  private final WxPayService payService;

  private static String encode(String value) {
    try {
      return URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20");
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
  }

  private String url(String path, String... identifiers) {
    Object[] encoded = new Object[identifiers.length];
    for (int i = 0; i < identifiers.length; i++) {
      encoded[i] = encode(identifiers[i]);
    }
    return payService.getPayBaseUrl() + String.format(path, encoded);
  }

  private String withQuery(String url, Object request) {
    StringBuilder result = new StringBuilder(url);
    char separator = '?';
    for (Map.Entry<String, JsonElement> field : GSON.toJsonTree(request).getAsJsonObject().entrySet()) {
      result.append(separator).append(field.getKey()).append('=').append(encode(field.getValue().getAsString()));
      separator = '&';
    }
    return result.toString();
  }

  @Override
  public ProductCoupon createCoupon(CreateCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons");
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), ProductCoupon.class);
  }

  @Override
  public ProductCoupon updateCoupon(String productCouponId, UpdateCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s",
      productCouponId);
    return GSON.fromJson(payService.patchV3(url, GSON.toJson(request)), ProductCoupon.class);
  }

  @Override
  public ProductCoupon getCoupon(String productCouponId, GetCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s",
      productCouponId);
    return GSON.fromJson(payService.getV3(withQuery(url, request)), ProductCoupon.class);
  }

  @Override
  public ProductCoupon deactivateCoupon(String productCouponId, DeactivateCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/deactivate",
      productCouponId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), ProductCoupon.class);
  }

  @Override
  public CouponStock createStock(String productCouponId, CreateStockRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stocks",
      productCouponId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), CouponStock.class);
  }

  @Override
  public CouponStockPage listStocks(String productCouponId, ListStocksRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stocks",
      productCouponId);
    return GSON.fromJson(payService.getV3(withQuery(url, request)), CouponStockPage.class);
  }

  @Override
  public CouponStock getStock(String productCouponId, String stockId, GetStockRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stocks/%s",
      productCouponId, stockId);
    return GSON.fromJson(payService.getV3(withQuery(url, request)), CouponStock.class);
  }

  @Override
  public CouponStock updateStock(String productCouponId, String stockId, UpdateStockRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stocks/%s",
      productCouponId, stockId);
    return GSON.fromJson(payService.patchV3(url, GSON.toJson(request)), CouponStock.class);
  }

  @Override
  public CouponStock updateStockBudget(String productCouponId, String stockId, UpdateStockBudgetRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stocks/%s/update-budget",
      productCouponId, stockId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), CouponStock.class);
  }

  @Override
  public CouponStock deactivateStock(String productCouponId, String stockId, DeactivateCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stocks/%s/deactivate",
      productCouponId, stockId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), CouponStock.class);
  }

  @Override
  public StoreAssociationResult associateStores(String productCouponId, String stockId, AssociateStoresRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stocks/%s/associate-stores",
      productCouponId, stockId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), StoreAssociationResult.class);
  }

  @Override
  public CouponStorePage listStores(String productCouponId, String stockId, ListStoresRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stocks/%s/associated-stores",
      productCouponId, stockId);
    return GSON.fromJson(payService.getV3(withQuery(url, request)), CouponStorePage.class);
  }

  @Override
  public StoreAssociationResult disassociateStores(String productCouponId, String stockId, AssociateStoresRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stocks/%s/disassociate-stores",
      productCouponId, stockId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), StoreAssociationResult.class);
  }

  @Override
  public UploadCouponCodesResult uploadCouponCodes(String productCouponId, String stockId, UploadCouponCodesRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stocks/%s/upload-coupon-codes",
      productCouponId, stockId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), UploadCouponCodesResult.class);
  }

  @Override
  public UserCoupon sendCoupon(String openid, SendCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/coupons",
      openid);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), UserCoupon.class);
  }

  @Override
  public UserCoupon confirmCoupon(String openid, String couponCode, ConfirmCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/coupons/%s/confirm",
      openid, couponCode);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), UserCoupon.class);
  }

  @Override
  public PreSendCouponResult preSendCoupon(String openid, PreSendCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/pre-send-coupon",
      openid);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), PreSendCouponResult.class);
  }

  @Override
  public UserCoupon useCoupon(String openid, String couponCode, UseCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/coupons/%s/use",
      openid, couponCode);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), UserCoupon.class);
  }

  @Override
  public UserCoupon getUserCoupon(String openid, String couponCode, GetUserCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/coupons/%s",
      openid, couponCode);
    return GSON.fromJson(payService.getV3(withQuery(url, request)), UserCoupon.class);
  }

  @Override
  public UserCouponPage listUserCoupons(String openid, ListUserCouponsRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/coupons",
      openid);
    return GSON.fromJson(payService.getV3(withQuery(url, request)), UserCouponPage.class);
  }

  @Override
  public UserCoupon deactivateUserCoupon(String openid, String couponCode, DeactivateUserCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/coupons/%s/deactivate",
      openid, couponCode);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), UserCoupon.class);
  }

  @Override
  public UserCoupon returnCoupon(String openid, String couponCode, ConfirmCouponRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/coupons/%s/return",
      openid, couponCode);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), UserCoupon.class);
  }

  @Override
  public CouponNotifyConfig getNotifyConfig() throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/notify-configs");
    return GSON.fromJson(payService.getV3(url), CouponNotifyConfig.class);
  }

  @Override
  public CouponNotifyConfig setNotifyConfig(SetNotifyConfigRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/notify-configs");
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), CouponNotifyConfig.class);
  }

  @Override
  public SubmitImageTaskResult submitImageTask(SubmitImageTaskRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/image-generation-tasks");
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), SubmitImageTaskResult.class);
  }

  @Override
  public ImageTaskResult getImageTask(String taskId, GetImageTaskRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/image-generation-tasks/%s",
      taskId);
    return GSON.fromJson(payService.getV3(withQuery(url, request)), ImageTaskResult.class);
  }

  @Override
  public CouponImageResult uploadImage(File image) throws WxPayException, IOException {
    String url = url("/v3/marketing/partner/product-coupon/media/upload-image");
    String filename = image.getName();
    if (filename.indexOf('"') >= 0 || filename.indexOf('\\') >= 0 || filename.chars().anyMatch(Character::isISOControl)) {
      throw new IllegalArgumentException("Invalid image filename");
    }
    String digest;
    try (InputStream input = new FileInputStream(image)) {
      digest = DigestUtils.sha256Hex(input);
    }
    try (InputStream input = new FileInputStream(image)) {
      WechatPayUploadHttpPost post = new WechatPayUploadHttpPost.Builder(URI.create(url))
        .withImage(filename, digest, input).build();
      return GSON.fromJson(payService.postV3(url, post), CouponImageResult.class);
    }
  }

  @Override
  public StockBundleResult createStockBundle(String productCouponId, CreateStockBundleRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stock-bundles",
      productCouponId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), StockBundleResult.class);
  }

  @Override
  public StockBundleResult updateStockBundle(String productCouponId, String stockBundleId, UpdateStockRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stock-bundles/%s",
      productCouponId, stockBundleId);
    return GSON.fromJson(payService.patchV3(url, GSON.toJson(request)), StockBundleResult.class);
  }

  @Override
  public StockBundleResult updateStockBundleBudget(String productCouponId, String stockBundleId, UpdateStockBudgetRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stock-bundles/%s/update-budget",
      productCouponId, stockBundleId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), StockBundleResult.class);
  }

  @Override
  public StoreAssociationResult associateBundleStores(String productCouponId, String stockBundleId, AssociateStoresRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stock-bundles/%s/associate-stores",
      productCouponId, stockBundleId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), StoreAssociationResult.class);
  }

  @Override
  public StoreAssociationResult disassociateBundleStores(String productCouponId, String stockBundleId, AssociateStoresRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/product-coupons/%s/stock-bundles/%s/disassociate-stores",
      productCouponId, stockBundleId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), StoreAssociationResult.class);
  }

  @Override
  public UserCouponBundle sendCouponBundle(String openid, SendCouponBundleRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/coupon-bundles",
      openid);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), UserCouponBundle.class);
  }

  @Override
  public PreSendCouponResult preSendCouponBundle(String openid, PreSendCouponBundleRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/pre-send-coupon-bundle",
      openid);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), PreSendCouponResult.class);
  }

  @Override
  public UserCouponBundle deactivateCouponBundle(String openid, String userCouponBundleId, DeactivateCouponBundleRequest request) throws WxPayException {
    String url = url("/v3/marketing/partner/product-coupon/users/%s/coupon-bundles/%s/deactivate",
      openid, userCouponBundleId);
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), UserCouponBundle.class);
  }

  @Override
  public ProductCouponSendNotifyResult parseSendNotification(String notifyData, SignatureHeader header)
    throws WxPayException {
    return this.payService.baseParseOrderNotifyV3Result(notifyData, header,
      ProductCouponSendNotifyResult.class, ProductCouponSendNotifyResult.DecryptNotifyResult.class);
  }

  @Override
  public ProductCouponImageNotifyResult parseImageGenerationNotification(String notifyData, SignatureHeader header)
    throws WxPayException {
    return this.payService.baseParseOrderNotifyV3Result(notifyData, header,
      ProductCouponImageNotifyResult.class, ProductCouponImageNotifyResult.DecryptNotifyResult.class);
  }
}
