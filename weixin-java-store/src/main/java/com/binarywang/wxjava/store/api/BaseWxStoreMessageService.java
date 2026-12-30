package com.binarywang.wxjava.store.api;

import java.util.Collections;
import java.util.Map;
import com.binarywang.wxjava.store.bean.message.after.AfterSaleMessage;
import com.binarywang.wxjava.store.bean.message.after.ComplaintMessage;
import com.binarywang.wxjava.store.bean.message.after.GuaranteeMessage;
import com.binarywang.wxjava.store.bean.message.common.ApiDiffMessage;
import com.binarywang.wxjava.store.bean.message.coupon.CouponActionMessage;
import com.binarywang.wxjava.store.bean.message.coupon.CouponReceiveMessage;
import com.binarywang.wxjava.store.bean.message.coupon.UserCouponExpireMessage;
import com.binarywang.wxjava.store.bean.message.fund.AccountNotifyMessage;
import com.binarywang.wxjava.store.bean.message.fund.QrNotifyMessage;
import com.binarywang.wxjava.store.bean.message.fund.WithdrawNotifyMessage;
import com.binarywang.wxjava.store.bean.message.kf.CommKfMsgEventMessage;
import com.binarywang.wxjava.store.bean.message.kf.PlatformKfTicketMessage;
import com.binarywang.wxjava.store.bean.message.order.EwaybillPushPathMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderCancelMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderConfirmMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderDeliveryMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderExtMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderIdMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderPayMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderSettleMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderStatusMessage;
import com.binarywang.wxjava.store.bean.message.product.BrandMessage;
import com.binarywang.wxjava.store.bean.message.product.CategoryAuditMessage;
import com.binarywang.wxjava.store.bean.message.product.SpuAuditMessage;
import com.binarywang.wxjava.store.bean.message.product.SpuStockMessage;
import com.binarywang.wxjava.store.bean.message.product.SpuTimingOnSaleMessage;
import com.binarywang.wxjava.store.bean.message.store.CloseStoreMessage;
import com.binarywang.wxjava.store.bean.message.store.HeadImgUpdateMessage;
import com.binarywang.wxjava.store.bean.message.store.NicknameUpdateMessage;
import com.binarywang.wxjava.store.bean.message.store.StoreStatusChangeMessage;
import com.binarywang.wxjava.store.bean.message.supplier.SupplierItemMessage;
import com.binarywang.wxjava.store.bean.message.vip.ExchangeInfoMessage;
import com.binarywang.wxjava.store.bean.message.vip.UserInfoMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipGenOrderInfoInitMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipGenOrderInfoInitReply;
import com.binarywang.wxjava.store.bean.message.vip.VipOrderUnuseDiscountMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipOrderUseDiscountMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipOrderUseDiscountReply;
import com.binarywang.wxjava.store.bean.message.vip.VipUserAutoAddMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipUserInfoGetMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipUserInfoGetReply;
import com.binarywang.wxjava.store.bean.message.voucher.VoucherMessage;
import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.binarywang.wxjava.store.message.WxStoreMessageRouterRule;
import me.chanjar.weixin.common.session.WxSessionManager;

/**
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
public interface BaseWxStoreMessageService {

  /**
   * 路由微信消息
   *
   * @param message 消息
   * @param content 消息原始内容
   * @param appId   appId
   * @param service 服务实例
   * @return Object
   */
  Object route(final WxStoreMessage message, final String content, final String appId,
    final WxStoreService service);

  /**
   * 添加一条规则进入路由器
   *
   * @param rule 规则
   */
  void addRule(WxStoreMessageRouterRule<? extends WxStoreMessage> rule);

  /**
   * 订单下单
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void orderNew(final OrderIdMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 订单取消
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void orderCancel(OrderCancelMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 订单支付成功
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void orderPay(OrderPayMessage message, final String content, final String appId, final Map<String, Object> context,
    final WxSessionManager sessionManager);

  /**
   * 订单待发货
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void orderWaitShipping(OrderIdMessage message, final String content, final String appId, final Map<String, Object> context,
    final WxSessionManager sessionManager);

  /**
   * 订单发货
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void orderDelivery(OrderDeliveryMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 订单确认收货
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void orderConfirm(OrderConfirmMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 订单结算成功
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void orderSettle(OrderSettleMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 订单其他信息更新
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void orderExtInfoUpdate(OrderExtMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 订单状态更新
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void orderStatusUpdate(OrderStatusMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 商品审核结果
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void spuAudit(SpuAuditMessage message, final String content, final String appId, final Map<String, Object> context,
    final WxSessionManager sessionManager);

  /**
   * 商品系统下架通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void spuStatusUpdate(SpuAuditMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 商品更新通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void spuUpdate(SpuAuditMessage message, final String content, final String appId, final Map<String, Object> context,
    final WxSessionManager sessionManager);

  /**
   * 商品库存不足通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void stockNoEnough(SpuStockMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 类目审核结果
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void categoryAudit(CategoryAuditMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 品牌更新
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void brandUpdate(BrandMessage message, final String content, final String appId, final Map<String, Object> context,
    final WxSessionManager sessionManager);

  /**
   * 售后单状态更新
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void afterSaleStatusUpdate(AfterSaleMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 纠纷回调
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void complaintNotify(ComplaintMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 用户领券通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void couponReceive(CouponReceiveMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 创建优惠券通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void couponCreate(CouponActionMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 优惠券删除通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void couponDelete(CouponActionMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 优惠券过期通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void couponExpire(CouponActionMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 更新优惠券信息通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void couponUpdate(CouponActionMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 优惠券作废通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void couponInvalid(CouponActionMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 用户优惠券过期通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void userCouponExpire(UserCouponExpireMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 用户优惠券使用通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void userCouponUse(UserCouponExpireMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 用户优惠券返还通知
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void userCouponUnuse(UserCouponExpireMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 发放团购优惠成功回调
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void voucherSendSucc(VoucherMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);
  /**
   * 结算账户变更回调
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void accountNotify(AccountNotifyMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 提现回调
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void withdrawNotify(WithdrawNotifyMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 提现二维码回调
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void qrNotify(QrNotifyMessage message, final String content, final String appId, final Map<String, Object> context,
    final WxSessionManager sessionManager);

  /**
   * 团长商品变更
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void supplierItemUpdate(SupplierItemMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);


  /**
   * 用户加入会员.
   *
   * @param message        the message
   * @param content        the content
   * @param appId          the app id
   * @param context        the context
   * @param sessionManager the session manager
   */
  public void vipJoin(UserInfoMessage message, final String content, final String appId,
                      final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 用户注销会员.
   *
   * @param message        the message
   * @param content        the content
   * @param appId          the app id
   * @param context        the context
   * @param sessionManager the session manager
   */
  void vipClose(UserInfoMessage message, final String content, final String appId,
                final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 用户等级更新.
   *
   * @param message        the message
   * @param content        the content
   * @param appId          the app id
   * @param context        the context
   * @param sessionManager the session manager
   */
  void vipGradeUpdate(UserInfoMessage message, final String content, final String appId,
                      final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 用户积分更新.
   *
   * @param message        the message
   * @param content        the content
   * @param appId          the app id
   * @param context        the context
   * @param sessionManager the session manager
   */
  void vipScoreUpdate(UserInfoMessage message, final String content, final String appId,
                      final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 用户积分兑换
   *
   * @param message        the message
   * @param content        the content
   * @param appId          the app id
   * @param context        the context
   * @param sessionManager the session manager
   */
  void vipScoreExchange(ExchangeInfoMessage message, final String content, final String appId,
                        final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 小店注销
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void closeStore(CloseStoreMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);


  /**
   * 小店修改名称
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  void updateNickname(NicknameUpdateMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * 默认消息处理
   *
   * @param message        消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   * @return Object
   */
  Object defaultMessageHandler(WxStoreMessage message, final String content, final String appId,
    final Map<String, Object> context, final WxSessionManager sessionManager);


  /**
   * 分享员变更
   *
   * @param message        the message
   * @param content        the content
   * @param appId          the app id
   * @param context        the context
   * @param sessionManager the session manager
   */
  void sharerChange(WxStoreMessage message, final String content, final String appId,
                    final Map<String, Object> context, final WxSessionManager sessionManager);

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/common_callback/API_change_log_callback.html">API 变更日志回调</a>（api_diff）.
   *
   * @param message        变更日志消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void apiDiff(ApiDiffMessage message, final String content, final String appId,
                       final Map<String, Object> context, final WxSessionManager sessionManager) {
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/storebasics_callback/channels_ec_basic_change_status.html">小店状态变更回调事件</a>（channels_ec_change_status）.
   *
   * @param message        小店状态变更消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void storeStatusChange(StoreStatusChangeMessage message, final String content, final String appId,
                                 final Map<String, Object> context, final WxSessionManager sessionManager) {
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/storebasics_callback/set_headimg.html">小店修改头像事件</a>（set_shop_headimg）.
   *
   * @param message        修改头像消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void updateHeadImg(HeadImgUpdateMessage message, final String content, final String appId,
                             final Map<String, Object> context, final WxSessionManager sessionManager) {
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/product_callback/Product_TimingOnSale_Event_Notification.html">商品定时开售</a>（product_spu_timing_onsale）.
   *
   * @param message        商品定时开售消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void spuTimingOnSale(SpuTimingOnSaleMessage message, final String content, final String appId,
                               final Map<String, Object> context, final WxSessionManager sessionManager) {
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/aftersale_callback/channels_ec_guarantee_update.html">保障单更新通知</a>（channels_ec_guarantee_update）.
   *
   * @param message        保障单更新消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void guaranteeUpdate(GuaranteeMessage message, final String content, final String appId,
                               final Map<String, Object> context, final WxSessionManager sessionManager) {
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/merchant_callback/ewaybill_push_path.html">物流轨迹推送通知</a>（ewaybill_push_path）.
   *
   * @param message        物流轨迹推送消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void ewaybillPushPath(EwaybillPushPathMessage message, final String content, final String appId,
                                final Map<String, Object> context, final WxSessionManager sessionManager) {
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_vip_user_info_get.html">静默关联时获取小程序会员信息</a>（channels_ec_vip_user_info_get）.
   * <p>默认安全返回 {@code is_vip=false}，业务方需覆写并返回实时会员身份信息。</p>
   *
   * @param message        获取小程序会员信息回调消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   * @return 同步响应对象（JSON/XML 格式取决于服务配置）
   */
  default VipUserInfoGetReply vipUserInfoGet(VipUserInfoGetMessage message, final String content, final String appId,
                                             final Map<String, Object> context, final WxSessionManager sessionManager) {
    VipUserInfoGetReply reply = new VipUserInfoGetReply();
    reply.setErrcode(0);
    reply.setErrmsg("ok");
    VipUserInfoGetReply.ReplyInfo info = new VipUserInfoGetReply.ReplyInfo();
    info.setIsVip(false);
    reply.setInfo(info);
    return reply;
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_vip_user_auto_add.html">用户静默关联小店会员通知</a>（channels_ec_vip_user_auto_add）.
   *
   * @param message        静默关联小店会员消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void vipUserAutoAdd(VipUserAutoAddMessage message, final String content, final String appId,
                              final Map<String, Object> context, final WxSessionManager sessionManager) {
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_gen_order_info_init.html">用户进入下单页获取初始会员权益</a>（channels_ec_gen_order_info_init）.
   * <p>默认返回 0 优惠，业务方需覆写并计算实际会员优惠金额。</p>
   *
   * @param message        下单页获取初始会员权益消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   * @return 同步响应对象
   */
  default VipGenOrderInfoInitReply genOrderInfoInit(VipGenOrderInfoInitMessage message, final String content,
                                                    final String appId, final Map<String, Object> context,
                                                    final WxSessionManager sessionManager) {
    VipGenOrderInfoInitReply reply = new VipGenOrderInfoInitReply();
    reply.setErrcode(0);
    reply.setErrmsg("ok");
    VipGenOrderInfoInitReply.ReplyInfo info = new VipGenOrderInfoInitReply.ReplyInfo();
    info.setVipDiscountedPrice(0L);
    info.setProductInfos(Collections.emptyList());
    info.setUnuseShopDiscount(0);
    reply.setInfo(info);
    return reply;
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_order_use_vip_discount.html">用户下单使用会员权益</a>（channels_ec_order_use_vip_discount）.
   * <p>重要提醒：业务方必须在提交订单时对券可用性及会员优惠金额做二次核验后才能返回 {@code result=1}；默认返回 {@code result=2}（不允许下单）以防止未校验放行。</p>
   *
   * @param message        下单使用会员权益消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   * @return 同步响应对象
   */
  default VipOrderUseDiscountReply orderUseVipDiscount(VipOrderUseDiscountMessage message, final String content,
                                                       final String appId, final Map<String, Object> context,
                                                       final WxSessionManager sessionManager) {
    VipOrderUseDiscountReply reply = new VipOrderUseDiscountReply();
    reply.setErrcode(0);
    reply.setErrmsg("ok");
    reply.setResult(2);
    return reply;
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_order_unuse_vip_discount.html">用户取消使用会员权益</a>（channels_ec_order_unuse_vip_discount）.
   *
   * @param message        取消使用会员权益消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void orderUnuseVipDiscount(VipOrderUnuseDiscountMessage message, final String content, final String appId,
                                     final Map<String, Object> context, final WxSessionManager sessionManager) {
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/platformkf/ec_platform_kf_create_mch_ticket.html">工单创建通知</a>（ec_platform_kf_create_mch_ticket）.
   *
   * @param message        工单创建通知消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void platformKfCreateMchTicket(PlatformKfTicketMessage message, final String content, final String appId,
                                         final Map<String, Object> context, final WxSessionManager sessionManager) {
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/platformkf/ec_platform_kf_ticket_timeout.html">工单超时通知</a>（ec_platform_kf_ticket_timeout）.
   *
   * @param message        工单超时通知消息
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void platformKfTicketTimeout(PlatformKfTicketMessage message, final String content, final String appId,
                                       final Map<String, Object> context, final WxSessionManager sessionManager) {
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/notify/kf_callback/kf_msg_event.html">客服消息事件</a>（commkf_send_msg_to_kf）.
   *
   * @param message        客服消息事件
   * @param content        消息原始内容
   * @param appId          appId
   * @param context        上下文
   * @param sessionManager session管理器
   */
  default void commKfSendMsgToKf(CommKfMsgEventMessage message, final String content, final String appId,
                                 final Map<String, Object> context, final WxSessionManager sessionManager) {
  }
}
