package com.binarywang.wxjava.store.api.impl;

import java.util.Collections;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.BaseWxStoreMessageService;
import com.binarywang.wxjava.store.api.WxStoreService;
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
import com.binarywang.wxjava.store.bean.message.sharer.SharerChangeMessage;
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
import com.binarywang.wxjava.store.message.WxStoreMessageRouter;
import com.binarywang.wxjava.store.message.WxStoreMessageRouterRule;
import com.binarywang.wxjava.store.message.rule.HandlerConsumer;
import com.binarywang.wxjava.store.message.rule.WxStoreMessageHandler;
import me.chanjar.weixin.common.session.WxSessionManager;

import static com.binarywang.wxjava.store.constant.MessageEventConstants.*;

/**
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public abstract class BaseWxStoreMessageServiceImpl implements BaseWxStoreMessageService {

  /** 消息路由器 */
  protected WxStoreMessageRouter router;

  public BaseWxStoreMessageServiceImpl(WxStoreMessageRouter router) {
    this.router = router;
    this.addDefaultRule();
  }

  /**
   * 添加默认的回调规则
   */
  protected void addDefaultRule() {
    /* 品牌资质事件回调 */
    this.addRule(BrandMessage.class, BRAND, this::brandUpdate);
    /* 商品审核结果 */
    this.addRule(SpuAuditMessage.class, PRODUCT_SPU_AUDIT, this::spuAudit);
    /* 商品上下架 */
    this.addRule(SpuAuditMessage.class, PRODUCT_SPU_STATUS_UPDATE, this::spuStatusUpdate);
    /* 商品更新 */
    this.addRule(SpuAuditMessage.class, PRODUCT_SPU_UPDATE, this::spuUpdate);
    /* 商品库存不足 */
    this.addRule(SpuStockMessage.class, PRODUCT_STOCK_NO_ENOUGH, this::stockNoEnough);
    /* 类目审核结果 */
    this.addRule(CategoryAuditMessage.class, PRODUCT_CATEGORY_AUDIT, this::categoryAudit);
    /* 订单下单 */
    this.addRule(OrderIdMessage.class, ORDER_NEW, this::orderNew);
    /* 订单取消 */
    this.addRule(OrderCancelMessage.class, ORDER_CANCEL, this::orderCancel);
    /* 订单支付成功 */
    this.addRule(OrderPayMessage.class, ORDER_PAY, this::orderPay);
    /* 订单待发货 */
    this.addRule(OrderIdMessage.class, ORDER_WAIT_SHIPPING, this::orderWaitShipping);
    /* 订单发货 */
    this.addRule(OrderDeliveryMessage.class, ORDER_DELIVER, this::orderDelivery);
    /* 订单确认收货 */
    this.addRule(OrderConfirmMessage.class, ORDER_CONFIRM, this::orderConfirm);
    /* 订单结算成功 */
    this.addRule(OrderSettleMessage.class, ORDER_SETTLE, this::orderSettle);
    /* 订单其他信息更新 */
    this.addRule(OrderExtMessage.class, ORDER_EXT_INFO_UPDATE, this::orderExtInfoUpdate);
    /* 订单状态更新 */
    this.addRule(OrderStatusMessage.class, ORDER_STATUS_UPDATE, this::orderStatusUpdate);
    /* 售后单更新通知 */
    this.addRule(AfterSaleMessage.class, AFTER_SALE_UPDATE, this::afterSaleStatusUpdate);
    /* 纠纷更新通知 */
    this.addRule(ComplaintMessage.class, COMPLAINT_NOTIFY, this::complaintNotify);
    /* 优惠券领取通知 */
    this.addRule(CouponReceiveMessage.class, RECEIVE_COUPON, this::couponReceive);
    /* 优惠券使用通知 */
    this.addRule(CouponActionMessage.class, CREATE_COUPON, this::couponCreate);
    /* 优惠券删除通知 */
    this.addRule(CouponActionMessage.class, DELETE_COUPON, this::couponDelete);
    /* 优惠券过期通知 */
    this.addRule(CouponActionMessage.class, EXPIRE_COUPON, this::couponExpire);
    /* 更新优惠券信息通知 */
    this.addRule(CouponActionMessage.class, UPDATE_COUPON_INFO, this::couponUpdate);
    /* 更新优惠券信息通知 */
    this.addRule(CouponActionMessage.class, INVALID_COUPON, this::couponInvalid);
    /* 用户优惠券过期通知 */
    this.addRule(UserCouponExpireMessage.class, USER_COUPON_EXPIRE, this::userCouponExpire);
    /* 用户优惠券过期通知 */
    this.addRule(UserCouponExpireMessage.class, USER_COUPON_UNUSE, this::userCouponUnuse);
    /* 优惠券返还通知 */
    this.addRule(UserCouponExpireMessage.class, USER_COUPON_USE, this::userCouponUse);
    /* 发放团购优惠成功通知 */
    this.addRule(VoucherMessage.class, VOUCHER_SEND_SUCC, this::voucherSendSucc);
    /* 结算账户变更回调 */
    this.addRule(AccountNotifyMessage.class, ACCOUNT_NOTIFY, this::accountNotify);
    /* 提现回调 */
    this.addRule(WithdrawNotifyMessage.class, WITHDRAW_NOTIFY, this::withdrawNotify);
    /* 提现二维码回调 */
    this.addRule(QrNotifyMessage.class, QRCODE_STATUS, this::qrNotify);
    /* 团长 */
    this.addRule(SupplierItemMessage.class, SUPPLIER_ITEM_UPDATE, this::supplierItemUpdate);

    /* 用户加入会员 */
    this.addRule(UserInfoMessage.class, USER_VIP_JOIN, false, this::vipJoin);
    /* 用户注销会员 */
    this.addRule(UserInfoMessage.class, USER_VIP_CLOSE,false, this::vipClose);
    /* 用户等级信息更新 */
    this.addRule(UserInfoMessage.class, USER_VIP_GRADE_INFO_UPDATE, false, this::vipGradeUpdate);
    /* 用户积分更新 */
    this.addRule(UserInfoMessage.class, USER_VIP_SCORE_UPDATE, false, this::vipScoreUpdate);
    /* 用户积分兑换 */
    this.addRule(ExchangeInfoMessage.class, USER_VIP_SCORE_EXCHANGE, false, this::vipScoreExchange);

    /* 分享员变更 */
    this.addRule(SharerChangeMessage.class,SHARER_CHANGE,false,this::sharerChange);

    /* 小店注销 */
    this.addRule(CloseStoreMessage.class, CLOSE_STORE, this::closeStore);
    /* 小店修改名称 */
    this.addRule(NicknameUpdateMessage.class, SET_SHOP_NICKNAME, this::updateNickname);
    /* 小店状态变更 */
    this.addRule(StoreStatusChangeMessage.class, CHANGE_STATUS, this::storeStatusChange);
    /* 小店修改头像 */
    this.addRule(HeadImgUpdateMessage.class, SET_SHOP_HEADIMG, this::updateHeadImg);
    /* API 变更日志回调 */
    this.addRule(ApiDiffMessage.class, API_DIFF, this::apiDiff);
    /* 商品定时开售 */
    this.addRule(SpuTimingOnSaleMessage.class, PRODUCT_SPU_TIMING_ONSALE, this::spuTimingOnSale);
    /* 保障单更新通知 */
    this.addRule(GuaranteeMessage.class, GUARANTEE_UPDATE, this::guaranteeUpdate);
    /* 电子面单物流轨迹推送通知 */
    this.addRule(EwaybillPushPathMessage.class, EWAYBILL_PUSH_PATH, this::ewaybillPushPath);
    /* 小程序会员静默关联与下单权益回调 */
    this.addSyncReplyRule(VipUserInfoGetMessage.class, VIP_USER_INFO_GET, this::vipUserInfoGet);
    this.addRule(VipUserAutoAddMessage.class, VIP_USER_AUTO_ADD, this::vipUserAutoAdd);
    this.addSyncReplyRule(VipGenOrderInfoInitMessage.class, GEN_ORDER_INFO_INIT, this::genOrderInfoInit);
    this.addSyncReplyRule(VipOrderUseDiscountMessage.class, ORDER_USE_VIP_DISCOUNT, this::orderUseVipDiscount);
    this.addRule(VipOrderUnuseDiscountMessage.class, ORDER_UNUSE_VIP_DISCOUNT, this::orderUnuseVipDiscount);
    /* 客诉工单与商家客服消息 */
    this.addRule(PlatformKfTicketMessage.class, PLATFORM_KF_CREATE_MCH_TICKET, this::platformKfCreateMchTicket);
    this.addRule(PlatformKfTicketMessage.class, PLATFORM_KF_TICKET_TIMEOUT, this::platformKfTicketTimeout);
    this.addRule(CommKfMsgEventMessage.class, COMMKF_SEND_MSG_TO_KF, this::commKfSendMsgToKf);
  }

  /**
   * 添加一条规则进入路由器
   *
   * @param clazz 消息类型
   * @param event 事件类型
   * @param consumer 处理器
   * @param <T> 消息类型
   */
  protected <T extends WxStoreMessage> void addRule(Class<T> clazz, String event, Boolean async,
                                                      HandlerConsumer<T, String, String, Map<String, Object>, WxSessionManager> consumer) {
    WxStoreMessageRouterRule<T> rule = new WxStoreMessageRouterRule<>();
    rule.setMessageClass(clazz).setEvent(event).setAsync(async);
    rule.getHandlers().add((message, content, appId, context, sessionManager) -> {
      consumer.accept(message, content, appId, context, sessionManager);
      return "success";
    });
    rule.setNext(true);
    this.addRule(rule);
  }

  protected <T extends WxStoreMessage> void addRule(Class<T> clazz, String event,
    HandlerConsumer<T, String, String, Map<String, Object>, WxSessionManager> consumer) {
    this.addRule(clazz, event, true, consumer);
  }

  /**
   * 添加同步返回结果的消息回调规则.
   *
   * @param clazz   消息类型
   * @param event   事件类型
   * @param handler 同步处理器
   * @param <T>     消息类型
   */
  protected <T extends WxStoreMessage> void addSyncReplyRule(Class<T> clazz, String event,
                                                             WxStoreMessageHandler<T> handler) {
    WxStoreMessageRouterRule<T> rule = new WxStoreMessageRouterRule<>();
    rule.setMessageClass(clazz).setEvent(event).setAsync(false);
    rule.getHandlers().add(handler);
    rule.setNext(false);
    this.addRule(rule);
  }

  @Override
  public void addRule(WxStoreMessageRouterRule<? extends WxStoreMessage> rule) {
    router.getRules().add(rule);
  }

  @Override
  public Object route(WxStoreMessage message, String content, String appId, final WxStoreService service) {
    return router.route(message, content, appId, service);
  }


  @Override
  public void orderNew(OrderIdMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("订单下单, event={}", message.getEvent());
  }

  @Override
  public void orderCancel(OrderCancelMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("订单取消, event={}", message.getEvent());
  }

  @Override
  public void orderPay(OrderPayMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("订单支付成功, event={}", message.getEvent());
  }

  @Override
  public void orderWaitShipping(OrderIdMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("订单待发货, event={}", message.getEvent());
  }

  @Override
  public void orderDelivery(OrderDeliveryMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("订单发货, event={}", message.getEvent());
  }

  @Override
  public void orderConfirm(OrderConfirmMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("订单确认收货, event={}", message.getEvent());
  }

  @Override
  public void orderSettle(OrderSettleMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("订单结算, event={}", message.getEvent());
  }

  @Override
  public void orderExtInfoUpdate(OrderExtMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("订单其他信息更新, event={}", message.getEvent());
  }

  @Override
  public void orderStatusUpdate(OrderStatusMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("订单状态更新, event={}", message.getEvent());
  }

  @Override
  public void spuAudit(SpuAuditMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("商品审核, event={}", message.getEvent());
  }

  @Override
  public void spuStatusUpdate(SpuAuditMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("商品状态更新, event={}", message.getEvent());
  }

  @Override
  public void spuUpdate(SpuAuditMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("商品更新, event={}", message.getEvent());
  }

  @Override
  public void stockNoEnough(SpuStockMessage message, String content, String appId,
          Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("商品库存不足, event={}", message.getEvent());
  }

  @Override
  public void categoryAudit(CategoryAuditMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("分类审核, event={}", message.getEvent());
  }

  @Override
  public void brandUpdate(BrandMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("品牌更新, event={}", message.getEvent());
  }

  @Override
  public void afterSaleStatusUpdate(AfterSaleMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("售后状态更新, event={}", message.getEvent());
  }

  @Override
  public void complaintNotify(ComplaintMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("投诉通知, event={}", message.getEvent());
  }

  @Override
  public void couponReceive(CouponReceiveMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("优惠券领取, event={}", message.getEvent());
  }

  @Override
  public void couponCreate(CouponActionMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("优惠券创建, event={}", message.getEvent());
  }

  @Override
  public void couponDelete(CouponActionMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("优惠券删除, event={}", message.getEvent());
  }

  @Override
  public void couponExpire(CouponActionMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("优惠券过期, event={}", message.getEvent());
  }

  @Override
  public void couponUpdate(CouponActionMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("优惠券更新, event={}", message.getEvent());
  }

  @Override
  public void couponInvalid(CouponActionMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("优惠券失效, event={}", message.getEvent());
  }

  @Override
  public void userCouponExpire(UserCouponExpireMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户优惠券过期, event={}", message.getEvent());
  }

  @Override
  public void userCouponUse(UserCouponExpireMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户优惠券使用, event={}", message.getEvent());
  }

  @Override
  public void userCouponUnuse(UserCouponExpireMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户优惠券取消使用, event={}", message.getEvent());
  }

  @Override
  public void voucherSendSucc(VoucherMessage message, String content, String appId,
          Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("发放团购优惠成功, event={}", message.getEvent());
  }

  @Override
  public void accountNotify(AccountNotifyMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("账户通知, event={}", message.getEvent());
  }

  @Override
  public void withdrawNotify(WithdrawNotifyMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("提现通知, event={}", message.getEvent());
  }

  @Override
  public void qrNotify(QrNotifyMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("二维码通知, event={}", message.getEvent());
  }

  @Override
  public void supplierItemUpdate(SupplierItemMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("供应商商品更新, event={}", message.getEvent());
  }

  @Override
  public Object defaultMessageHandler(WxStoreMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("默认消息处理, event={}", message.getEvent());
    return null;
  }

  @Override
  public void sharerChange(WxStoreMessage message, String content, String appId, Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("分享员变更, event={}", message.getEvent());
  }

  @Override
  public void vipJoin(UserInfoMessage message, String content, String appId,
                               Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户加入会员, event={}", message.getEvent());
  }

  @Override
  public void vipClose(UserInfoMessage message, String content, String appId,
                                      Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户注销会员, event={}", message.getEvent());
  }

  @Override
  public void vipGradeUpdate(UserInfoMessage message, String content, String appId,
                                            Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户等级信息更新, event={}", message.getEvent());
  }

  @Override
  public void vipScoreUpdate(UserInfoMessage message, String content, String appId,
                                            Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户积分更新, event={}", message.getEvent());
  }

  @Override
  public void vipScoreExchange(ExchangeInfoMessage message, String content, String appId,
                                              Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户积分兑换, event={}", message.getEvent());
  }

  @Override
  public void closeStore(CloseStoreMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("小店注销, event={}", message.getEvent());
  }

  @Override
  public void updateNickname(NicknameUpdateMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("小店修改名称, event={}", message.getEvent());
  }

  @Override
  public void apiDiff(ApiDiffMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("API变更日志回调, event={}", message.getEvent());
  }

  @Override
  public void storeStatusChange(StoreStatusChangeMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("小店状态变更, event={}", message.getEvent());
  }

  @Override
  public void updateHeadImg(HeadImgUpdateMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("小店修改头像, event={}", message.getEvent());
  }

  @Override
  public void spuTimingOnSale(SpuTimingOnSaleMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("商品定时开售, event={}", message.getEvent());
  }

  @Override
  public void guaranteeUpdate(GuaranteeMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("保障单更新通知, event={}", message.getEvent());
  }

  @Override
  public void ewaybillPushPath(EwaybillPushPathMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("电子面单物流轨迹推送, event={}", message.getEvent());
  }

  @Override
  public VipUserInfoGetReply vipUserInfoGet(VipUserInfoGetMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("静默关联时获取小程序会员信息, event={}", message.getEvent());
    VipUserInfoGetReply reply = new VipUserInfoGetReply();
    reply.setErrcode(0);
    reply.setErrmsg("ok");
    VipUserInfoGetReply.ReplyInfo info = new VipUserInfoGetReply.ReplyInfo();
    info.setIsVip(false);
    reply.setInfo(info);
    return reply;
  }

  @Override
  public void vipUserAutoAdd(VipUserAutoAddMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户静默关联小店会员通知, event={}", message.getEvent());
  }

  @Override
  public VipGenOrderInfoInitReply genOrderInfoInit(VipGenOrderInfoInitMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户进入下单页获取初始会员权益, event={}", message.getEvent());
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

  @Override
  public VipOrderUseDiscountReply orderUseVipDiscount(VipOrderUseDiscountMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户下单使用会员权益确认, event={}", message.getEvent());
    VipOrderUseDiscountReply reply = new VipOrderUseDiscountReply();
    reply.setErrcode(0);
    reply.setErrmsg("ok");
    reply.setResult(2);
    return reply;
  }

  @Override
  public void orderUnuseVipDiscount(VipOrderUnuseDiscountMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("用户取消使用会员权益, event={}", message.getEvent());
  }

  @Override
  public void platformKfCreateMchTicket(PlatformKfTicketMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("客诉工单创建通知, event={}", message.getEvent());
  }

  @Override
  public void platformKfTicketTimeout(PlatformKfTicketMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("客诉工单超时通知, event={}", message.getEvent());
  }

  @Override
  public void commKfSendMsgToKf(CommKfMsgEventMessage message, String content, String appId,
    Map<String, Object> context, WxSessionManager sessionManager) {
    log.info("商家客服消息事件, event={}", message.getEvent());
  }
}
