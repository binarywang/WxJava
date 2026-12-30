package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.productcoupon.*;
import com.github.binarywang.wxpay.exception.WxPayException;

import java.io.File;
import java.io.IOException;

/** 微信支付服务商商品券，支持单券和券组。 */
public interface ProductCouponService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781289">创建商品券（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016434630">创建商品券（多次优惠）</a>。
   *
   * @param request 创建商品券参数
   * @return 创建商品券结果
   * @throws WxPayException 微信支付接口调用失败
   */
  ProductCoupon createCoupon(CreateCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781296">修改商品券（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016434633">修改商品券（多次优惠）</a>。
   *
   * @param productCouponId 商品券 ID
   * @param request 修改商品券参数
   * @return 修改商品券结果
   * @throws WxPayException 微信支付接口调用失败
   */
  ProductCoupon updateCoupon(String productCouponId, UpdateCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781292">查询商品券（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016434632">查询商品券（多次优惠）</a>。
   *
   * @param productCouponId 商品券 ID
   * @param request 查询商品券参数
   * @return 查询商品券结果
   * @throws WxPayException 微信支付接口调用失败
   */
  ProductCoupon getCoupon(String productCouponId, GetCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781290">失效商品券（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016434631">失效商品券（多次优惠）</a>。
   *
   * @param productCouponId 商品券 ID
   * @param request 失效商品券参数
   * @return 失效商品券结果
   * @throws WxPayException 微信支付接口调用失败
   */
  ProductCoupon deactivateCoupon(String productCouponId, DeactivateCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781304">添加商品券批次</a>。
   *
   * @param productCouponId 商品券 ID
   * @param request 添加商品券批次参数
   * @return 添加商品券批次结果
   * @throws WxPayException 微信支付接口调用失败
   */
  CouponStock createStock(String productCouponId, CreateStockRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781553">查询商品券批次列表（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016434641">查询商品券批次列表（多次优惠）</a>。
   *
   * @param productCouponId 商品券 ID
   * @param request 查询商品券批次列表参数
   * @return 查询商品券批次列表结果
   * @throws WxPayException 微信支付接口调用失败
   */
  CouponStockPage listStocks(String productCouponId, ListStocksRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781542">查询商品券指定批次（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016434649">查询商品券指定批次（多次优惠）</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockId 批次 ID
   * @param request 查询商品券指定批次参数
   * @return 查询商品券指定批次结果
   * @throws WxPayException 微信支付接口调用失败
   */
  CouponStock getStock(String productCouponId, String stockId, GetStockRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781556">修改商品券批次</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockId 批次 ID
   * @param request 修改商品券批次参数
   * @return 修改商品券批次结果
   * @throws WxPayException 微信支付接口调用失败
   */
  CouponStock updateStock(String productCouponId, String stockId, UpdateStockRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781561">修改商品券批次发放预算</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockId 批次 ID
   * @param request 修改商品券批次发放预算参数
   * @return 修改商品券批次发放预算结果
   * @throws WxPayException 微信支付接口调用失败
   */
  CouponStock updateStockBudget(String productCouponId, String stockId, UpdateStockBudgetRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781532">失效商品券批次</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockId 批次 ID
   * @param request 失效商品券批次参数
   * @return 失效商品券批次结果
   * @throws WxPayException 微信支付接口调用失败
   */
  CouponStock deactivateStock(String productCouponId, String stockId, DeactivateCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781302">批次关联门店</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockId 批次 ID
   * @param request 批次关联门店参数
   * @return 批次关联门店结果
   * @throws WxPayException 微信支付接口调用失败
   */
  StoreAssociationResult associateStores(String productCouponId, String stockId, AssociateStoresRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781546">查询批次关联门店列表（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016434665">查询批次关联门店列表（多次优惠）</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockId 批次 ID
   * @param request 查询批次关联门店列表参数
   * @return 查询批次关联门店列表结果
   * @throws WxPayException 微信支付接口调用失败
   */
  CouponStorePage listStores(String productCouponId, String stockId, ListStoresRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781537">批次取消关联门店</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockId 批次 ID
   * @param request 批次取消关联门店参数
   * @return 批次取消关联门店结果
   * @throws WxPayException 微信支付接口调用失败
   */
  StoreAssociationResult disassociateStores(String productCouponId, String stockId, AssociateStoresRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781572">预上传券Code（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016434668">预上传券Code（多次优惠）</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockId 批次 ID
   * @param request 预上传券Code参数
   * @return 预上传券Code结果
   * @throws WxPayException 微信支付接口调用失败
   */
  UploadCouponCodesResult uploadCouponCodes(String productCouponId, String stockId, UploadCouponCodesRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781605">向用户发放商品券</a>。
   *
   * @param openid 用户 OpenID
   * @param request 向用户发放商品券参数
   * @return 向用户发放商品券结果
   * @throws WxPayException 微信支付接口调用失败
   */
  UserCoupon sendCoupon(String openid, SendCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781575">确认发放用户商品券（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016435562">确认发放用户商品券（多次优惠）</a>。
   *
   * @param openid 用户 OpenID
   * @param couponCode 用户券码
   * @param request 确认发放用户商品券参数
   * @return 确认发放用户商品券结果
   * @throws WxPayException 微信支付接口调用失败
   */
  UserCoupon confirmCoupon(String openid, String couponCode, ConfirmCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016434365">向用户预发放商品券</a>。
   *
   * @param openid 用户 OpenID
   * @param request 向用户预发放商品券参数
   * @return 向用户预发放商品券结果
   * @throws WxPayException 微信支付接口调用失败
   */
  PreSendCouponResult preSendCoupon(String openid, PreSendCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781608">核销用户商品券（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016435636">核销用户商品券（多次优惠）</a>。
   *
   * @param openid 用户 OpenID
   * @param couponCode 用户券码
   * @param request 核销用户商品券参数
   * @return 核销用户商品券结果
   * @throws WxPayException 微信支付接口调用失败
   */
  UserCoupon useCoupon(String openid, String couponCode, UseCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781582">查询用户商品券详情（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016435702">查询用户商品券详情（多次优惠）</a>。
   *
   * @param openid 用户 OpenID
   * @param couponCode 用户券码
   * @param request 查询用户商品券详情参数
   * @return 查询用户商品券详情结果
   * @throws WxPayException 微信支付接口调用失败
   */
  UserCoupon getUserCoupon(String openid, String couponCode, GetUserCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781590">指定券状态查询用户商品券列表（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016435703">指定券状态查询用户商品券列表（多次优惠）</a>。
   *
   * @param openid 用户 OpenID
   * @param request 指定券状态查询用户商品券列表参数
   * @return 指定券状态查询用户商品券列表结果
   * @throws WxPayException 微信支付接口调用失败
   */
  UserCouponPage listUserCoupons(String openid, ListUserCouponsRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781578">失效用户商品券</a>。
   *
   * @param openid 用户 OpenID
   * @param couponCode 用户券码
   * @param request 失效用户商品券参数
   * @return 失效用户商品券结果
   * @throws WxPayException 微信支付接口调用失败
   */
  UserCoupon deactivateUserCoupon(String openid, String couponCode, DeactivateUserCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781599">退券（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016435674">退券（多次优惠）</a>。
   *
   * @param openid 用户 OpenID
   * @param couponCode 用户券码
   * @param request 退券参数
   * @return 退券结果
   * @throws WxPayException 微信支付接口调用失败
   */
  UserCoupon returnCoupon(String openid, String couponCode, ConfirmCouponRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781284">获取商品券事件通知地址（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016435718">获取商品券事件通知地址（多次优惠）</a>。
   *
   * @return 获取商品券事件通知地址结果
   * @throws WxPayException 微信支付接口调用失败
   */
  CouponNotifyConfig getNotifyConfig() throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781286">设置商品券事件通知地址（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016435719">设置商品券事件通知地址（多次优惠）</a>。
   *
   * @param request 设置商品券事件通知地址参数
   * @return 设置商品券事件通知地址结果
   * @throws WxPayException 微信支付接口调用失败
   */
  CouponNotifyConfig setNotifyConfig(SetNotifyConfigRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4017327735">提交图片生成任务（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4017327752">提交图片生成任务（多次优惠）</a>。
   *
   * @param request 提交图片生成任务参数
   * @return 提交图片生成任务结果
   * @throws WxPayException 微信支付接口调用失败
   */
  SubmitImageTaskResult submitImageTask(SubmitImageTaskRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4017327739">查询图片生成任务执行结果（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4017327753">查询图片生成任务执行结果（多次优惠）</a>。
   *
   * @param taskId 任务 ID
   * @param request 查询图片生成任务执行结果参数
   * @return 查询图片生成任务执行结果
   * @throws WxPayException 微信支付接口调用失败
   */
  ImageTaskResult getImageTask(String taskId, GetImageTaskRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015781275">图片上传（单券）</a>。
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016435731">图片上传（多次优惠）</a>。
   *
   * @param image 待上传的 JPG、BMP 或 PNG 图片
   * @return 图片上传结果
   * @throws WxPayException 微信支付接口调用失败
   * @throws IOException 读取图片失败
   */
  CouponImageResult uploadImage(File image) throws WxPayException, IOException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016280622">添加商品券批次组</a>。
   *
   * @param productCouponId 商品券 ID
   * @param request 添加商品券批次组参数
   * @return 添加商品券批次组结果
   * @throws WxPayException 微信支付接口调用失败
   */
  StockBundleResult createStockBundle(String productCouponId, CreateStockBundleRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016280633">修改商品券批次组</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockBundleId 批次组 ID
   * @param request 修改商品券批次组参数
   * @return 修改商品券批次组结果
   * @throws WxPayException 微信支付接口调用失败
   */
  StockBundleResult updateStockBundle(String productCouponId, String stockBundleId, UpdateStockRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016280642">修改商品券批次组发放预算</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockBundleId 批次组 ID
   * @param request 修改商品券批次组发放预算参数
   * @return 修改商品券批次组发放预算结果
   * @throws WxPayException 微信支付接口调用失败
   */
  StockBundleResult updateStockBundleBudget(String productCouponId, String stockBundleId, UpdateStockBudgetRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016280620">批次组批量关联门店</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockBundleId 批次组 ID
   * @param request 批次组批量关联门店参数
   * @return 批次组批量关联门店结果
   * @throws WxPayException 微信支付接口调用失败
   */
  StoreAssociationResult associateBundleStores(String productCouponId, String stockBundleId, AssociateStoresRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016280629">批次组批量取消关联门店</a>。
   *
   * @param productCouponId 商品券 ID
   * @param stockBundleId 批次组 ID
   * @param request 批次组批量取消关联门店参数
   * @return 批次组批量取消关联门店结果
   * @throws WxPayException 微信支付接口调用失败
   */
  StoreAssociationResult disassociateBundleStores(String productCouponId, String stockBundleId, AssociateStoresRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016280664">向用户发放商品券批次组</a>。
   *
   * @param openid 用户 OpenID
   * @param request 向用户发放商品券批次组参数
   * @return 向用户发放商品券批次组结果
   * @throws WxPayException 微信支付接口调用失败
   */
  UserCouponBundle sendCouponBundle(String openid, SendCouponBundleRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016280670">向用户预发放商品券批次组</a>。
   *
   * @param openid 用户 OpenID
   * @param request 向用户预发放商品券批次组参数
   * @return 向用户预发放商品券批次组结果
   * @throws WxPayException 微信支付接口调用失败
   */
  PreSendCouponResult preSendCouponBundle(String openid, PreSendCouponBundleRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016280658">失效用户商品券组</a>。
   *
   * @param openid 用户 OpenID
   * @param userCouponBundleId 用户券组 ID
   * @param request 失效用户商品券组参数
   * @return 失效用户商品券组结果
   * @throws WxPayException 微信支付接口调用失败
   */
  UserCouponBundle deactivateCouponBundle(String openid, String userCouponBundleId, DeactivateCouponBundleRequest request) throws WxPayException;

  /**
   * <pre>
   * 解析品牌商品券领券回调通知（PRODUCT_COUPON_SP.SEND）
   * 完成请求头签名校验并使用 APIv3 密钥解密领券业务数据，同时支持单券与多次优惠（券组）模式。
   * 文档详见:
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015780862">商品券（单券）领券回调通知</a>、
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016435717">商品券（多次优惠）领券回调通知</a>
   * </pre>
   *
   * @param notifyData 回调通知报文体（JSON）
   * @param header     微信支付回调请求头（可选；传入时强制校验签名）
   * @return 解析并解密后的领券回调通知结果
   * @throws WxPayException 签名校验或解密失败时抛出
   * @throws UnsupportedOperationException 当前实现未覆写该方法时抛出
   */
  default ProductCouponSendNotifyResult parseSendNotification(String notifyData, SignatureHeader header)
    throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持解析品牌商品券领券回调通知");
  }

  /**
   * <pre>
   * 解析品牌商品券图片生成回调通知（PRODUCT_COUPON_SP.IMAGE_GENERATION）
   * 完成请求头签名校验并使用 APIv3 密钥解密图片生成任务结果，同时支持单券与多次优惠模式。
   * 文档详见:
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4017327744">商品券（单券）图片生成回调通知</a>、
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4017327759">商品券（多次优惠）图片生成回调通知</a>
   * </pre>
   *
   * @param notifyData 回调通知报文体（JSON）
   * @param header     微信支付回调请求头（可选；传入时强制校验签名）
   * @return 解析并解密后的图片生成回调通知结果
   * @throws WxPayException 签名校验或解密失败时抛出
   * @throws UnsupportedOperationException 当前实现未覆写该方法时抛出
   */
  default ProductCouponImageNotifyResult parseImageGenerationNotification(String notifyData, SignatureHeader header)
    throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持解析品牌商品券图片生成回调通知");
  }
}
