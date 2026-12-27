package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.productcoupon.*;
import com.github.binarywang.wxpay.exception.WxPayException;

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
}
