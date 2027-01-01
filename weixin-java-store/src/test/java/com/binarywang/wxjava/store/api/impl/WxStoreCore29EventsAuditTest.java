package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.message.after.AfterSaleMessage;
import com.binarywang.wxjava.store.bean.message.after.ComplaintMessage;
import com.binarywang.wxjava.store.bean.message.coupon.CouponActionMessage;
import com.binarywang.wxjava.store.bean.message.coupon.CouponReceiveMessage;
import com.binarywang.wxjava.store.bean.message.coupon.UserCouponExpireMessage;
import com.binarywang.wxjava.store.bean.message.fund.AccountNotifyMessage;
import com.binarywang.wxjava.store.bean.message.fund.QrNotifyMessage;
import com.binarywang.wxjava.store.bean.message.fund.WithdrawNotifyMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderCancelMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderConfirmMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderDeliveryMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderExtMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderIdMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderPayMessage;
import com.binarywang.wxjava.store.bean.message.order.OrderSettleMessage;
import com.binarywang.wxjava.store.bean.message.product.BrandMessage;
import com.binarywang.wxjava.store.bean.message.product.CategoryAuditMessage;
import com.binarywang.wxjava.store.bean.message.product.SpuAuditMessage;
import com.binarywang.wxjava.store.bean.message.store.CloseStoreMessage;
import com.binarywang.wxjava.store.bean.message.store.NicknameUpdateMessage;
import com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl;
import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.binarywang.wxjava.store.message.WxStoreMessageRouter;
import com.binarywang.wxjava.store.util.JsonUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import me.chanjar.weixin.common.session.WxSessionManager;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * 微信小店 29 项核心回调事件解析、路由与 PII 脱敏单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreCore29EventsAuditTest {

  private WxStoreServiceImpl offlineStoreService() {
    WxStoreDefaultConfigImpl config = new WxStoreDefaultConfigImpl();
    config.setMsgDataFormat("JSON");
    WxStoreServiceImpl storeService = new WxStoreServiceImpl();
    storeService.setConfig(config);
    return storeService;
  }

  private void routeJson(WxStoreMessageRouter router, WxStoreServiceImpl service, String json) {
    router.route(JsonUtils.decode(json, WxStoreMessage.class), json, "app_store", service);
  }

  @Test
  public void testStoreBasicsBrandProductAndOrderEvents() throws Exception {
    WxStoreServiceImpl storeService = offlineStoreService();
    WxStoreMessageRouter router = new WxStoreMessageRouter();
    CountDownLatch latch = new CountDownLatch(15);

    AtomicReference<CloseStoreMessage> closeRef = new AtomicReference<>();
    AtomicReference<NicknameUpdateMessage> nickRef = new AtomicReference<>();
    AtomicReference<BrandMessage> brandRef = new AtomicReference<>();
    List<SpuAuditMessage> spuEvents = new ArrayList<>();
    AtomicReference<CategoryAuditMessage> catRef = new AtomicReference<>();
    List<OrderIdMessage> orderIdEvents = new ArrayList<>();
    AtomicReference<OrderCancelMessage> cancelRef = new AtomicReference<>();
    AtomicReference<OrderPayMessage> payRef = new AtomicReference<>();
    AtomicReference<OrderDeliveryMessage> deliverRef = new AtomicReference<>();
    AtomicReference<OrderConfirmMessage> confirmRef = new AtomicReference<>();
    AtomicReference<OrderSettleMessage> settleRef = new AtomicReference<>();
    AtomicReference<OrderExtMessage> extRef = new AtomicReference<>();

    BaseWxStoreMessageServiceImpl msgSvc = new BaseWxStoreMessageServiceImpl(router) {
      @Override
      public void closeStore(CloseStoreMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        closeRef.set(msg);
        latch.countDown();
      }

      @Override
      public void updateNickname(NicknameUpdateMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        nickRef.set(msg);
        latch.countDown();
      }

      @Override
      public void brandUpdate(BrandMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        brandRef.set(msg);
        latch.countDown();
      }

      @Override
      public void spuAudit(SpuAuditMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (spuEvents) {
          spuEvents.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void spuStatusUpdate(SpuAuditMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (spuEvents) {
          spuEvents.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void spuUpdate(SpuAuditMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (spuEvents) {
          spuEvents.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void categoryAudit(CategoryAuditMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        catRef.set(msg);
        latch.countDown();
      }

      @Override
      public void orderNew(OrderIdMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (orderIdEvents) {
          orderIdEvents.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void orderWaitShipping(OrderIdMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (orderIdEvents) {
          orderIdEvents.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void orderCancel(OrderCancelMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        cancelRef.set(msg);
        latch.countDown();
      }

      @Override
      public void orderPay(OrderPayMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        payRef.set(msg);
        latch.countDown();
      }

      @Override
      public void orderDelivery(OrderDeliveryMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        deliverRef.set(msg);
        latch.countDown();
      }

      @Override
      public void orderConfirm(OrderConfirmMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        confirmRef.set(msg);
        latch.countDown();
      }

      @Override
      public void orderSettle(OrderSettleMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        settleRef.set(msg);
        latch.countDown();
      }

      @Override
      public void orderExtInfoUpdate(OrderExtMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        extRef.set(msg);
        latch.countDown();
      }
    };
    assertNotNull(msgSvc);

    try {
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_close_store\","
        + "\"appid\":\"SEC_APP_1\",\"close_timestamp\":1700000001}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"set_shop_nickname\","
        + "\"appid\":\"SEC_APP_1\",\"old_nickname\":\"旧店铺名\",\"new_nickname\":\"新店铺名\"}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_brand\","
        + "\"BrandEvent\":{\"brand_id\":\"SEC_BR_1\",\"audit_id\":\"SEC_AU_1\",\"status\":4,\"reason\":\"ok\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"product_spu_audit\","
        + "\"ProductSpuAudit\":{\"product_id\":\"SEC_SPU_1\",\"status\":3}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"product_spu_listing\","
        + "\"ProductSpuListing\":{\"product_id\":\"SEC_SPU_2\",\"status\":5}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"product_spu_update\","
        + "\"ProductSpuUpdate\":{\"product_id\":\"SEC_SPU_3\",\"status\":3}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"product_category_audit\","
        + "\"ProductCategoryAudit\":{\"audit_id\":\"SEC_CAT_AU\",\"status\":3}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_order_new\","
        + "\"order_info\":{\"order_id\":\"SEC_ORD_NEW\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_order_wait_shipping\","
        + "\"order_info\":{\"order_id\":\"SEC_ORD_WAIT\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_order_cancel\","
        + "\"order_info\":{\"order_id\":\"SEC_ORD_CANCEL\",\"cancel_type\":1}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_order_pay\","
        + "\"order_info\":{\"order_id\":\"SEC_ORD_PAY\",\"pay_time\":1700000100}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_order_deliver\","
        + "\"order_info\":{\"order_id\":\"SEC_ORD_DELIV\",\"finish_delivery\":1}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_order_confirm\","
        + "\"order_info\":{\"order_id\":\"SEC_ORD_CONF\",\"confirm_type\":1}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_order_settle\","
        + "\"order_info\":{\"order_id\":\"SEC_ORD_SETTLE\",\"settle_time\":1700000200}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_order_ext_info_update\","
        + "\"order_info\":{\"order_id\":\"SEC_ORD_EXT\",\"type\":1}}");

      assertTrue(latch.await(10, TimeUnit.SECONDS));
      assertEquals(closeRef.get().getAppid(), "SEC_APP_1");
      assertFalse(closeRef.get().toString().contains("SEC_APP_1"));
      assertEquals(nickRef.get().getNewNickname(), "新店铺名");
      assertFalse(nickRef.get().toString().contains("新店铺名"));
      assertEquals(brandRef.get().getBrandId(), "SEC_BR_1");
      assertFalse(brandRef.get().toString().contains("SEC_BR_1"));
      assertEquals(spuEvents.size(), 3);
      assertFalse(spuEvents.get(0).toString().contains("SEC_SPU_"));
      assertEquals(catRef.get().getAuditId(), "SEC_CAT_AU");
      assertFalse(catRef.get().toString().contains("SEC_CAT_AU"));

      assertEquals(orderIdEvents.size(), 2);
      assertFalse(orderIdEvents.get(0).toString().contains("SEC_ORD_"));
      assertEquals(cancelRef.get().getOrderInfo().getCancelType(), Integer.valueOf(1));
      assertFalse(cancelRef.get().toString().contains("SEC_ORD_CANCEL"));
      assertFalse(cancelRef.get().getOrderInfo().toString().contains("SEC_ORD_CANCEL"));
      assertEquals(payRef.get().getOrderInfo().getPayTime(), Long.valueOf(1700000100L));
      assertFalse(payRef.get().toString().contains("SEC_ORD_PAY"));
      assertEquals(deliverRef.get().getOrderInfo().getFinishDelivery(), Integer.valueOf(1));
      assertFalse(deliverRef.get().toString().contains("SEC_ORD_DELIV"));
      assertEquals(confirmRef.get().getOrderInfo().getConfirmType(), Integer.valueOf(1));
      assertFalse(confirmRef.get().toString().contains("SEC_ORD_CONF"));
      assertEquals(settleRef.get().getOrderInfo().getSettleTime(), Long.valueOf(1700000200L));
      assertFalse(settleRef.get().toString().contains("SEC_ORD_SETTLE"));
      assertEquals(extRef.get().getOrderInfo().getType(), Integer.valueOf(1));
      assertFalse(extRef.get().toString().contains("SEC_ORD_EXT"));
    } finally {
      router.shutDownExecutorService();
    }
  }

  @Test
  public void testFundCouponAfterSaleAndComplaintEvents() throws Exception {
    WxStoreServiceImpl storeService = offlineStoreService();
    WxStoreMessageRouter router = new WxStoreMessageRouter();
    CountDownLatch latch = new CountDownLatch(14);

    AtomicReference<AccountNotifyMessage> acctRef = new AtomicReference<>();
    AtomicReference<WithdrawNotifyMessage> withdrawRef = new AtomicReference<>();
    AtomicReference<QrNotifyMessage> qrRef = new AtomicReference<>();
    AtomicReference<CouponReceiveMessage> receiveRef = new AtomicReference<>();
    List<CouponActionMessage> couponActions = new ArrayList<>();
    List<UserCouponExpireMessage> userCoupons = new ArrayList<>();
    AtomicReference<AfterSaleMessage> afterSaleRef = new AtomicReference<>();
    AtomicReference<ComplaintMessage> complaintRef = new AtomicReference<>();

    BaseWxStoreMessageServiceImpl msgSvc = new BaseWxStoreMessageServiceImpl(router) {
      @Override
      public void accountNotify(AccountNotifyMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        acctRef.set(msg);
        latch.countDown();
      }

      @Override
      public void withdrawNotify(WithdrawNotifyMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        withdrawRef.set(msg);
        latch.countDown();
      }

      @Override
      public void qrNotify(QrNotifyMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        qrRef.set(msg);
        latch.countDown();
      }

      @Override
      public void couponReceive(CouponReceiveMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        receiveRef.set(msg);
        latch.countDown();
      }

      @Override
      public void couponCreate(CouponActionMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (couponActions) {
          couponActions.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void couponDelete(CouponActionMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (couponActions) {
          couponActions.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void couponExpire(CouponActionMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (couponActions) {
          couponActions.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void couponUpdate(CouponActionMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (couponActions) {
          couponActions.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void couponInvalid(CouponActionMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (couponActions) {
          couponActions.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void userCouponExpire(UserCouponExpireMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (userCoupons) {
          userCoupons.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void userCouponUnuse(UserCouponExpireMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (userCoupons) {
          userCoupons.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void userCouponUse(UserCouponExpireMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        synchronized (userCoupons) {
          userCoupons.add(msg);
        }
        latch.countDown();
      }

      @Override
      public void afterSaleStatusUpdate(AfterSaleMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        afterSaleRef.set(msg);
        latch.countDown();
      }

      @Override
      public void complaintNotify(ComplaintMessage msg, String content, String appId,
        Map<String, Object> ctx, WxSessionManager sm) {
        complaintRef.set(msg);
        latch.countDown();
      }
    };
    assertNotNull(msgSvc);

    try {
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_acct_notify\","
        + "\"account_info\":{\"event\":1}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_withdraw_notify\","
        + "\"withdraw_info\":{\"event\":3,\"withdraw_id\":\"SEC_WD_01\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"qrcode_status\","
        + "\"qrcode_info\":{\"ticket\":\"SEC_QR_TICKET\",\"status\":1,\"scan_user_type\":1}}");

      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_coupon_receive\","
        + "\"receive_info\":{\"coupon_id\":\"SEC_CP_1\",\"user_coupon_id\":\"SEC_UCP_1\",\"receive_time\":\"1700000300\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_coupon_create\","
        + "\"coupon_info\":{\"coupon_id\":\"SEC_CP_2\",\"create_time\":\"1700000301\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_coupon_delete\","
        + "\"coupon_info\":{\"coupon_id\":\"SEC_CP_2\",\"delete_time\":\"1700000302\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_coupon_expire\","
        + "\"coupon_info\":{\"coupon_id\":\"SEC_CP_2\",\"expire_time\":\"1700000303\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_coupon_info_change\","
        + "\"coupon_info\":{\"coupon_id\":\"SEC_CP_2\",\"change_time\":\"1700000304\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_coupon_invalid\","
        + "\"coupon_info\":{\"coupon_id\":\"SEC_CP_2\",\"invalid_time\":\"1700000305\"}}");

      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_user_coupon_expire\","
        + "\"user_coupon_info\":{\"coupon_id\":\"SEC_CP_3\",\"user_coupon_id\":\"SEC_UCP_3\",\"expire_time\":\"1700000306\"}}");
      // 兼容 use_info / unuse_info 与 order_id
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_user_coupon_unuse\","
        + "\"unuse_info\":{\"coupon_id\":\"SEC_CP_4\",\"user_coupon_id\":\"SEC_UCP_4\",\"unuse_time\":\"1700000307\",\"order_id\":\"SEC_CP_ORD_1\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_user_coupon_use\","
        + "\"use_info\":{\"coupon_id\":\"SEC_CP_5\",\"user_coupon_id\":\"SEC_UCP_5\",\"use_time\":\"1700000308\",\"order_id\":\"SEC_CP_ORD_2\"}}");

      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_aftersale_update\","
        + "\"finder_shop_aftersale_status_update\":{\"after_sale_order_id\":\"SEC_AS_1\",\"status\":\"USER_WAIT_RETURN\",\"order_id\":\"SEC_ORD_AS\"}}");
      routeJson(router, storeService, "{\"MsgType\":\"event\",\"Event\":\"channels_ec_complaint_update\","
        + "\"finder_shop_complaint\":{\"complaint_id\":\"SEC_CMP_1\",\"after_sale_order_id\":\"SEC_AS_1\",\"status\":1}}");

      assertTrue(latch.await(10, TimeUnit.SECONDS));
      assertEquals(acctRef.get().getAccountInfo().getEvent(), Integer.valueOf(1));
      assertEquals(withdrawRef.get().getWithdrawInfo().getWithdrawId(), "SEC_WD_01");
      assertFalse(withdrawRef.get().toString().contains("SEC_WD_01"));
      assertFalse(withdrawRef.get().getWithdrawInfo().toString().contains("SEC_WD_01"));
      assertEquals(qrRef.get().getQrcodeInfo().getTicket(), "SEC_QR_TICKET");
      assertFalse(qrRef.get().toString().contains("SEC_QR_TICKET"));
      assertFalse(qrRef.get().getQrcodeInfo().toString().contains("SEC_QR_TICKET"));

      assertEquals(receiveRef.get().getUserCouponId(), "SEC_UCP_1");
      assertFalse(receiveRef.get().toString().contains("SEC_CP_1"));
      assertFalse(receiveRef.get().toString().contains("SEC_UCP_1"));
      assertEquals(couponActions.size(), 5);
      assertFalse(couponActions.get(0).toString().contains("SEC_CP_2"));
      assertFalse(couponActions.get(0).getCouponInfo().toString().contains("SEC_CP_2"));

      assertEquals(userCoupons.size(), 3);
      boolean foundUseWithOrderId = false;
      for (UserCouponExpireMessage ucm : userCoupons) {
        assertNotNull(ucm.getUserCouponInfo());
        assertFalse(ucm.toString().contains("SEC_CP_"));
        assertFalse(ucm.toString().contains("SEC_UCP_"));
        assertFalse(ucm.toString().contains("SEC_CP_ORD_"));
        assertFalse(ucm.getUserCouponInfo().toString().contains("SEC_CP_ORD_"));
        if ("SEC_CP_ORD_2".equals(ucm.getUserCouponInfo().getOrderId())) {
          foundUseWithOrderId = true;
        }
      }
      assertTrue(foundUseWithOrderId);

      assertEquals(afterSaleRef.get().getInfo().getAfterSaleOrderId(), "SEC_AS_1");
      assertFalse(afterSaleRef.get().toString().contains("SEC_AS_1"));
      assertFalse(afterSaleRef.get().getInfo().toString().contains("SEC_AS_1"));
      assertFalse(afterSaleRef.get().getInfo().toString().contains("SEC_ORD_AS"));

      assertEquals(complaintRef.get().getInfo().getComplaintId(), "SEC_CMP_1");
      assertFalse(complaintRef.get().toString().contains("SEC_CMP_1"));
      assertFalse(complaintRef.get().getInfo().toString().contains("SEC_CMP_1"));
    } finally {
      router.shutDownExecutorService();
    }
  }
}
