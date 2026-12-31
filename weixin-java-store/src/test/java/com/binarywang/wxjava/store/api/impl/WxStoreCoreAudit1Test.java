package com.binarywang.wxjava.store.api.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import com.binarywang.wxjava.store.api.WxStoreCouponService;
import com.binarywang.wxjava.store.api.WxStoreFundService;
import com.binarywang.wxjava.store.api.WxStoreOrderService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.coupon.UserCoupon;
import com.binarywang.wxjava.store.bean.coupon.UserCouponIdParam;
import com.binarywang.wxjava.store.bean.coupon.UserCouponListParam;
import com.binarywang.wxjava.store.bean.coupon.UserCouponListResponse;
import com.binarywang.wxjava.store.bean.coupon.UserCouponResponse;
import com.binarywang.wxjava.store.bean.delivery.FreightProductInfo;
import com.binarywang.wxjava.store.bean.fund.AccountInfo;
import com.binarywang.wxjava.store.bean.fund.AccountInfoResponse;
import com.binarywang.wxjava.store.bean.fund.BalanceInfoResponse;
import com.binarywang.wxjava.store.bean.fund.FlowRelatedInfo;
import com.binarywang.wxjava.store.bean.fund.FundsFlow;
import com.binarywang.wxjava.store.bean.fund.FundsFlowResponse;
import com.binarywang.wxjava.store.bean.fund.WithdrawDetailResponse;
import com.binarywang.wxjava.store.bean.fund.WithdrawSubmitParam;
import com.binarywang.wxjava.store.bean.fund.WithdrawSubmitResponse;
import com.binarywang.wxjava.store.bean.fund.qrcode.QrCodeResponse;
import com.binarywang.wxjava.store.bean.order.DecodeSensitiveInfoResponse;
import com.binarywang.wxjava.store.bean.order.DeliveryUpdateParam;
import com.binarywang.wxjava.store.bean.order.OrderGreetingCardInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import com.binarywang.wxjava.store.bean.order.OrderListParam;
import com.binarywang.wxjava.store.bean.order.OrderSearchCondition;
import com.binarywang.wxjava.store.bean.order.PreShipmentChangeSkuResponse;
import com.binarywang.wxjava.store.bean.order.PresentSubOrderResponse;
import com.binarywang.wxjava.store.bean.order.PrivateNumberAddPhoneParam;
import com.binarywang.wxjava.store.bean.order.PrivateNumberAddPhoneResponse;
import com.binarywang.wxjava.store.bean.order.PrivateNumberGetPhoneResponse;
import com.binarywang.wxjava.store.bean.order.PrivateNumberSendVerifyCodeParam;
import com.binarywang.wxjava.store.bean.order.RealNumberApplyParam;
import com.binarywang.wxjava.store.bean.order.RealNumberViewAuditResponse;
import com.binarywang.wxjava.store.bean.order.RechargeInfo;
import com.binarywang.wxjava.store.bean.order.TelNumberExtInfo;
import com.binarywang.wxjava.store.bean.order.VirtualNumberApplyAgainResponse;
import com.binarywang.wxjava.store.bean.order.VirtualNumberDelayParam;
import com.binarywang.wxjava.store.bean.order.VirtualNumberDelayResponse;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants;
import com.binarywang.wxjava.store.enums.FundsType;
import com.binarywang.wxjava.store.enums.PackageAuditItemType;
import com.binarywang.wxjava.store.enums.PromoteType;
import com.binarywang.wxjava.store.util.JsonUtils;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import org.testng.annotations.Test;

/**
 * 微信小店 45 项核心接口深度审计离线单元测试.
 */
public class WxStoreCoreAudit1Test extends WxStoreJsonRequestTestSupport {

  @Test
  public void testOrderDetailExtendedFieldsAndRedaction() throws Exception {
    this.response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"order\":{"
      + "  \"order_id\":\"3700000000000000001\","
      + "  \"status\":20,"
      + "  \"openid\":\"buyer_openid_secret\","
      + "  \"unionid\":\"buyer_unionid_secret\","
      + "  \"present_send_type\":1,"
      + "  \"is_flash_sale_order\":true,"
      + "  \"voucher_order_status\":2,"
      + "  \"is_mind_product_order\":true,"
      + "  \"order_present_info\":{\"present_note\":\"secret_note\",\"present_giver_openid\":\"giver_open\","
      + "    \"present_order_id_str\":\"998877\",\"present_send_type\":2,\"is_b2c_free_present\":true,\"extra_freight\":600},"
      + "  \"intra_city_order_info\":{\"shop_id\":\"shop_01\",\"predict_arrive_start_time\":1710000100,"
      + "    \"predict_arrive_end_time\":1710003600,\"predict_arrive_time_type\":1},"
      + "  \"user_info\":{\"head_img_url\":\"https://img.example.com/a.jpg\",\"nickname\":\"SecretNick\"},"
      + "  \"risk_info\":{\"risk_items\":[{\"risk_type\":1,\"risk_status\":0,\"risk_desc\":\"normal\"}]},"
      + "  \"order_detail\":{"
      + "    \"pay_info\":{\"payment_method\":5,\"transaction_id\":\"wx_tx_secret\","
      + "      \"installment_pay_info\":{\"selected_periods\":3,\"fee_rate\":100,\"subsidy_fee\":120,\"funder_type\":0}},"
      + "    \"price_info\":{\"product_price\":10000,\"order_price\":8500,\"platform_activity_merchant_discounted_price\":200,"
      + "      \"limited_discount_discounted_price\":300,\"normal_friends_like_discounted_price\":100,\"point_discounted_price\":50},"
      + "    \"ext_info\":{\"customer_notes\":\"secret_cust\",\"merchant_notes\":\"secret_merch\",\"vip_order_session_id\":\"vip_sess_1\","
      + "      \"commission_handling_progress\":1,\"merchant_notes_tag_color\":2},"
      + "    \"delivery_info\":{\"dropship_flag\":1,\"predict_delivery_time\":1710009999,\"delivery_time_type\":4,"
      + "      \"intracity_delivery_flag\":1,\"express_type\":1,\"sn_code_flag\":1,\"sn_info\":{\"sn_code\":\"SN_SECRET_888\"},"
      + "      \"address_info\":{\"user_name\":\"张三敏感\",\"tel_number\":\"13812345678\",\"detail_info\":\"私密街道88号\"}},"
      + "    \"guide_info\":{\"wecom_guide_infos\":[{\"agency_id\":\"ag_1\",\"original_id\":\"orig_1\",\"staff_id\":\"st_1\",\"share_time\":1710000000}]}"
      + "  }"
      + "}}";

    WxStoreOrderService orderService = this.service.getOrderService();
    OrderInfoResponse resp = orderService.getOrder("3700000000000000001");
    OrderInfo order = resp.getOrder();
    assertNotNull(order);
    assertEquals(order.getPresentSendType(), Integer.valueOf(1));
    assertEquals(order.getFlashSaleOrder(), Boolean.TRUE);
    assertEquals(order.getVoucherOrderStatus(), Integer.valueOf(2));
    assertEquals(order.getMindProductOrder(), Boolean.TRUE);
    assertEquals(order.getOrderPresentInfo().getExtraFreight(), Integer.valueOf(600));
    assertEquals(order.getIntraCityOrderInfo().getShopId(), "shop_01");
    assertEquals(order.getUserInfo().getNickname(), "SecretNick");
    assertEquals(order.getRiskInfo().getRiskItems().get(0).getRiskDesc(), "normal");
    assertEquals(order.getOrderDetail().getPayInfo().getInstallmentPayInfo().getSelectedPeriods(), Integer.valueOf(3));
    assertEquals(order.getOrderDetail().getPriceInfo().getPointDiscountedPrice(), Integer.valueOf(50));
    assertEquals(order.getOrderDetail().getExtInfo().getMerchantNotesTagColor(), Integer.valueOf(2));
    assertEquals(order.getOrderDetail().getDeliveryInfo().getSnInfo().getSnCode(), "SN_SECRET_888");
    assertEquals(order.getOrderDetail().getGuideInfo().getWecomGuideInfos().get(0).getStaffId(), "st_1");

    String orderStr = order.toString();
    assertFalse(orderStr.contains("buyer_openid_secret"));
    assertFalse(orderStr.contains("buyer_unionid_secret"));
    assertFalse(orderStr.contains("SecretNick"));
    assertFalse(order.getOrderPresentInfo().toString().contains("secret_note"));
    assertFalse(order.getOrderDetail().getPayInfo().toString().contains("wx_tx_secret"));
    assertFalse(order.getOrderDetail().getExtInfo().toString().contains("secret_merch"));
    assertFalse(order.getOrderDetail().getDeliveryInfo().toString().contains("SN_SECRET_888"));
    assertFalse(order.getOrderDetail().getDeliveryInfo().getAddressInfo().toString().contains("13812345678"));
  }

  @Test
  public void testOrderContractFixesAndEnums() throws Exception {
    WxStoreOrderService orderService = this.service.getOrderService();

    // #41 修改订单备注颜色
    WxStoreBaseResponse remarkResp = orderService.updateRemark("ord_1", "优先发货", 2);
    assertTrue(remarkResp.isSuccess());
    verifyPost("/channels/ec/order/merchantnotes/update",
      "{\"order_id\":\"ord_1\",\"merchant_notes\":\"优先发货\",\"merchant_notes_tag_color\":2}");

    // #43 修改物流信息拆单 change_infos 与脱敏
    DeliveryUpdateParam deliveryUpdate = new DeliveryUpdateParam();
    deliveryUpdate.setOrderId("ord_2");
    DeliveryUpdateParam.ChangeInfo changeInfo = new DeliveryUpdateParam.ChangeInfo();
    DeliveryUpdateParam.PackageDeliveryInfo oldPkg = new DeliveryUpdateParam.PackageDeliveryInfo();
    oldPkg.setDeliveryId("SF");
    oldPkg.setWaybillId("SF_OLD_SECRET");
    oldPkg.setProductInfos(Collections.singletonList(new FreightProductInfo()));
    DeliveryUpdateParam.PackageDeliveryInfo newPkg = new DeliveryUpdateParam.PackageDeliveryInfo();
    newPkg.setDeliveryId("JD");
    newPkg.setWaybillId("JD_NEW_SECRET");
    changeInfo.setOldInfo(oldPkg);
    changeInfo.setNewInfo(newPkg);
    deliveryUpdate.setChangeInfos(Collections.singletonList(changeInfo));
    assertTrue(orderService.updateDelivery(deliveryUpdate).isSuccess());
    assertFalse(deliveryUpdate.toString().contains("JD_NEW_SECRET"));
    assertFalse(oldPkg.toString().contains("SF_OLD_SECRET"));

    // #46 生鲜质检新增枚举
    assertEquals(PackageAuditItemType.BOX_PANORAMIC_VIDEO.getKey(), "product_packaging_box_panoramic_video_url");
    assertEquals(PackageAuditItemType.UNBOXING_PANORAMIC_VIDEO.getKey(), "product_unboxing_panoramic_video_url");
    assertEquals(PackageAuditItemType.DETAIL_PANORAMIC_VIDEO.getKey(), "single_product_detail_panoramic_video_url");

    // #48 礼物单子单列表 order_ids
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"order_ids\":[\"sub_1\",\"sub_2\"]}";
    PresentSubOrderResponse presentSub = orderService.getPresentSubOrders("present_1");
    assertEquals(presentSub.getOrderIds().size(), 2);
    assertEquals(presentSub.getSubOrderIds().get(0), "sub_1");

    // #49 待发货前更换SKU待处理请求分页参数与 order_ids
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"order_ids\":[\"sku_ord_1\"]}";
    PreShipmentChangeSkuResponse skuResp = orderService.getPreShipmentChangeSku(1, 100);
    assertEquals(skuResp.getOrderIds(), Collections.singletonList("sku_ord_1"));
    verifyPost("/channels/ec/order/preshipmentchangesku/get", "{\"page\":1,\"page_size\":100}");
  }

  @Test
  public void testOrderSensitiveNumberApisAndCompat() throws Exception {
    WxStoreOrderService orderService = this.service.getOrderService();

    // #52 解码敏感信息 + 脱敏
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\","
      + "\"address_info\":{\"user_name\":\"李四明文\",\"tel_number\":\"13900001111\",\"detail_info\":\"保密路1号\",\"virtual_order_tel_number\":\"17011112222\"},"
      + "\"virtual_number_info\":{\"virtual_number\":\"17088889999\",\"extension\":\"5123\",\"expiration\":1750000000}}";
    DecodeSensitiveInfoResponse decoded = orderService.decodeSensitiveInfo("ord_52");
    assertEquals(decoded.getAddressInfo().getTelNumber(), "13900001111");
    assertFalse(decoded.toString().contains("13900001111"));
    assertFalse(decoded.toString().contains("17088889999"));
    assertFalse(decoded.getAddressInfo().toString().contains("李四明文"));

    // #53 申请真实号
    this.response = SUCCESS;
    RealNumberApplyParam applyParam = new RealNumberApplyParam("ord_53", 1, "虚拟号无法接通",
      Collections.singletonList("media_001"));
    assertTrue(orderService.applyRealNumber(applyParam).isSuccess());
    verifyPost("/channels/ec/order/realnumber/apply",
      "{\"order_id\":\"ord_53\",\"apply_type\":1,\"apply_reason\":\"虚拟号无法接通\",\"pic_media_ids\":[\"media_001\"]}");
    assertFalse(applyParam.toString().contains("虚拟号无法接通"));

    // #54 查看真实号审核状态
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"apply_time\":1760359848697,\"audit_state\":3,\"apply_reason\":\"打不通\",\"task_id\":7678483884}";
    RealNumberViewAuditResponse auditResp = orderService.getRealNumberViewAudit("ord_54");
    assertEquals(auditResp.getAuditState(), Integer.valueOf(3));
    assertEquals(auditResp.getAuditStatus(), Integer.valueOf(3));
    assertEquals(auditResp.getTaskId(), Long.valueOf(7678483884L));
    assertFalse(auditResp.toString().contains("打不通"));

    // #55 再次申请虚拟号详情
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"virtual_number\":\"13040205676\",\"extension\":\"5123\",\"apply_quota\":0}";
    VirtualNumberApplyAgainResponse againResp = orderService.applyVirtualNumberAgainDetail("ord_55");
    assertEquals(againResp.getVirtualNumber(), "13040205676");
    assertEquals(againResp.getApplyQuota(), Integer.valueOf(0));
    assertFalse(againResp.toString().contains("13040205676"));

    // #56 虚拟号延期
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"expiration\":1755518097,\"available_extend_num\":3}";
    VirtualNumberDelayResponse delayResp = orderService.delayVirtualNumber(new VirtualNumberDelayParam("ord_56", 0));
    assertEquals(delayResp.getExpiration(), Long.valueOf(1755518097L));
    assertEquals(delayResp.getAvailableExtendNum(), Integer.valueOf(3));
    verifyPost("/channels/ec/order/virtualnumber/delay", "{\"order_id\":\"ord_56\",\"has_delay_times\":0}");

    // #57 添加待认证手机号（含新参数和兼容单参构造器）
    PrivateNumberAddPhoneParam compatAdd = new PrivateNumberAddPhoneParam("13800001111");
    assertTrue(JsonUtils.encode(compatAdd).contains("\"mobile\":\"13800001111\""));
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"qrcode_url\":\"https://auth.example.com/secret\",\"status\":3}";
    PrivateNumberAddPhoneParam addParam = new PrivateNumberAddPhoneParam("13012345678", "CODE001", "wx_member_1");
    PrivateNumberAddPhoneResponse addResp = orderService.addPrivatePhone(addParam);
    assertEquals(addResp.getStatus(), Integer.valueOf(3));
    assertEquals(addResp.getQrcodeUrl(), "https://auth.example.com/secret");
    verifyPost("/channels/ec/merchant/privatenumber/addphone",
      "{\"mobile\":\"13012345678\",\"verify_code\":\"CODE001\",\"wxusername\":\"wx_member_1\"}");
    assertFalse(addParam.toString().contains("13012345678"));
    assertFalse(addParam.toString().contains("CODE001"));
    assertFalse(addResp.toString().contains("auth.example.com"));

    // #58 发送验证码使用 mobile
    PrivateNumberSendVerifyCodeParam sendParam = new PrivateNumberSendVerifyCodeParam("135800000111");
    assertTrue(JsonUtils.encode(sendParam).contains("\"mobile\":\"135800000111\""));
    this.response = SUCCESS;
    assertTrue(orderService.sendPrivatePhoneVerifyCode("135800000111").isSuccess());
    verifyPost("/channels/ec/merchant/privatenumber/sendverifycode", "{\"mobile\":\"135800000111\"}");

    // #59 查询认证状态传 mobile 与解析 status/fail_reason
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"status\":2,\"fail_reason\":\"实名不一致敏感原因\"}";
    PrivateNumberGetPhoneResponse phoneResp = orderService.getPrivatePhone("133423124351");
    assertEquals(phoneResp.getStatus(), Integer.valueOf(2));
    assertEquals(phoneResp.getFailReason(), "实名不一致敏感原因");
    verifyPost("/channels/ec/merchant/privatenumber/getphone", "{\"mobile\":\"133423124351\"}");
    assertFalse(phoneResp.toString().contains("实名不一致敏感原因"));
  }

  @Test
  public void testSensitiveExceptionSanitizationAcrossServices() throws Exception {
    BaseWxStoreServiceImpl<?, ?> realBase = new WxStoreServiceHttpClientImpl() {
      @Override
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) throws WxErrorException {
        throw new WxErrorException(WxError.builder()
          .errorCode(40097)
          .errorMsg("fail access_token=tok_secret&mobile=13800138000&account_number=6222021234")
          .build());
      }
    };

    WxStoreOrderServiceImpl orderImpl = new WxStoreOrderServiceImpl(realBase);
    WxErrorException orderErr = expectThrows(WxErrorException.class,
      () -> orderImpl.decodeSensitiveInfo("ord_err"));
    assertFalse(orderErr.getMessage().contains("tok_secret"));
    assertFalse(orderErr.getMessage().contains("13800138000"));

    WxStoreFundServiceImpl fundImpl = new WxStoreFundServiceImpl(realBase);
    WxErrorException fundErr = expectThrows(WxErrorException.class,
      () -> fundImpl.getBankInfoByCardNo("6222021234567890"));
    assertFalse(fundErr.getMessage().contains("tok_secret"));
    assertFalse(fundErr.getMessage().contains("6222021234"));

    WxStoreCouponServiceImpl couponImpl = new WxStoreCouponServiceImpl(realBase);
    WxErrorException couponErr = expectThrows(WxErrorException.class,
      () -> couponImpl.getUserCoupon("open_secret", "uc_1"));
    assertFalse(couponErr.getMessage().contains("tok_secret"));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    WxStoreOrderServiceImpl mockOrderImpl = new WxStoreOrderServiceImpl(mockService);
    mockOrderImpl.getPrivatePhone("13800138000");
    verify(mockService).postSensitive(
      eq(WxStoreApiUrlConstants.PrivateNumber.GET_PHONE_URL),
      eq("{\"mobile\":\"13800138000\"}"),
      eq(PrivateNumberGetPhoneResponse.class));
  }

  @Test
  public void testFundAuditFieldsAndRedaction() throws Exception {
    WxStoreFundService fundService = this.service.getFundService();

    // #62 流水详情新增字段与枚举
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"funds_flow\":{\"flow_id\":\"flow_1\",\"funds_type\":25,"
      + "\"funds_type_desc\":\"平台赔付\",\"flow_type\":1,\"amount\":99900,\"balance\":888800,\"remark\":\"secret_rem\","
      + "\"related_info_list\":[{\"related_type\":7,\"order_id\":\"ord_r1\",\"guarantee_id\":1001,\"present_id\":2002,"
      + "\"group_present_sub_order_id_list\":\"ord_a,ord_b\",\"intra_city_shop_id\":3003}]}}";
    FundsFlowResponse flowResp = fundService.getFundsFlowDetail("flow_1");
    FundsFlow flow = flowResp.getFundsFlow();
    assertEquals(flow.getFundsTypeDesc(), "平台赔付");
    FlowRelatedInfo rel = flow.getRelatedInfos().get(0);
    assertEquals(rel.getGuaranteeId(), Long.valueOf(1001L));
    assertEquals(rel.getPresentId(), Long.valueOf(2002L));
    assertEquals(rel.getGroupPresentSubOrderIdList(), "ord_a,ord_b");
    assertEquals(rel.getIntraCityShopId(), Long.valueOf(3003L));
    assertEquals(FundsType.PLATFORM_COMPENSATION.getKey(), 25);
    assertEquals(FundsType.DEPOSIT_ACCOUNT_RECHARGE.getKey(), 29);
    assertFalse(flow.toString().contains("99900"));
    assertFalse(flow.toString().contains("secret_rem"));
    assertFalse(rel.toString().contains("ord_a,ord_b"));

    // #67 提现返回 withdraw_id 与脱敏
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"withdraw_id\":\"wd16240447585462408433\",\"qrcode_ticket\":\"qr_secret_1\"}";
    WithdrawSubmitResponse submitResp = fundService.submitWithdraw(100, "工资打款", "备注敏感");
    assertEquals(submitResp.getWithdrawId(), "wd16240447585462408433");
    assertEquals(submitResp.getQrcodeTicket(), "qr_secret_1");
    assertFalse(submitResp.toString().contains("wd16240447585462408433"));
    assertFalse(submitResp.toString().contains("qr_secret_1"));

    WithdrawSubmitParam submitParam = new WithdrawSubmitParam(50000, "rem_secret", "memo_secret");
    assertFalse(submitParam.toString().contains("memo_secret"));

    // #60 #61 #64 #73 Bean 脱敏与参数校验
    AccountInfo acct = new AccountInfo();
    acct.setAccountNumber("6222021001001001");
    acct.setAccountName("张三账户名");
    acct.setBankBranchId("102100099996");
    AccountInfoResponse acctResp = new AccountInfoResponse();
    acctResp.setAccountInfo(acct);
    assertFalse(acct.toString().contains("6222021001001001"));
    assertFalse(acct.toString().contains("张三账户名"));
    assertFalse(acctResp.toString().contains("6222021001001001"));

    BalanceInfoResponse balResp = new BalanceInfoResponse();
    balResp.setAvailableAmount(123456);
    balResp.setSubMchid("1588759201");
    assertFalse(balResp.toString().contains("1588759201"));

    WithdrawDetailResponse wdResp = new WithdrawDetailResponse();
    wdResp.setBankNum("622288889999");
    wdResp.setBankMemo("priv_memo");
    assertFalse(wdResp.toString().contains("622288889999"));

    QrCodeResponse qrResp = new QrCodeResponse();
    qrResp.setQrcodeBuf("BASE64_QR_SECRET");
    assertFalse(qrResp.toString().contains("BASE64_QR_SECRET"));

    expectThrows(IllegalArgumentException.class, () -> fundService.getBankInfoByCardNo(" "));
    expectThrows(IllegalArgumentException.class, () -> fundService.submitWithdraw(0, null, null));
  }

  @Test
  public void testCouponPromoteTypeAndRedaction() throws Exception {
    assertEquals(PromoteType.MINI_PROGRAM_MEMBER.getKey(), 50);
    assertEquals(PromoteType.MINI_PROGRAM_MEMBER_CARD.getKey(), 51);

    WxStoreCouponService couponService = this.service.getCouponService();
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"openid\":\"open_coupon_secret\",\"unionid\":\"union_coupon_secret\","
      + "\"user_coupon\":{\"user_coupon_id\":\"uc_1\",\"status\":100,\"order_id\":\"ord_c_secret\"}}";
    UserCouponResponse ucResp = couponService.getUserCoupon("open_coupon_secret", "uc_1");
    assertEquals(ucResp.getOpenid(), "open_coupon_secret");
    assertEquals(ucResp.getCoupon().getOrderId(), "ord_c_secret");
    assertFalse(ucResp.toString().contains("open_coupon_secret"));
    assertFalse(ucResp.toString().contains("union_coupon_secret"));
    assertFalse(ucResp.getCoupon().toString().contains("ord_c_secret"));

    UserCouponIdParam idParam = new UserCouponIdParam("open_coupon_secret", "uc_1");
    assertFalse(idParam.toString().contains("open_coupon_secret"));

    UserCouponListParam listParam = new UserCouponListParam();
    listParam.setOpenId("open_list_secret");
    assertFalse(listParam.toString().contains("open_list_secret"));
    this.response = "{\"errcode\":0,\"errmsg\":\"ok\",\"total_num\":0}";
    UserCouponListResponse listResp = couponService.getUserCouponList(listParam);
    assertEquals(listResp.getTotalNum(), Integer.valueOf(0));

    expectThrows(IllegalArgumentException.class, () -> couponService.getUserCoupon("", "uc_1"));
    expectThrows(IllegalArgumentException.class, () -> couponService.getUserCouponList(null));
  }

  @Test
  public void testNestedRedactionAndParamEqualsConsistency() {
    TelNumberExtInfo telExt = new TelNumberExtInfo();
    telExt.setRealTelNumber("13811112222");
    telExt.setVirtualTelNumber("17033334444");
    assertFalse(telExt.toString().contains("13811112222"));
    assertFalse(telExt.toString().contains("17033334444"));

    RechargeInfo recharge = new RechargeInfo();
    recharge.setAccountNo("acct_secret_99");
    recharge.setWxOpenId("wx_open_secret_99");
    assertFalse(recharge.toString().contains("acct_secret_99"));
    assertFalse(recharge.toString().contains("wx_open_secret_99"));

    OrderGreetingCardInfo card = new OrderGreetingCardInfo();
    card.setGiverName("送礼人张三");
    card.setReceiverName("收礼人李四");
    card.setGreetingMessage("私密祝福语");
    assertFalse(card.toString().contains("送礼人张三"));
    assertFalse(card.toString().contains("收礼人李四"));
    assertFalse(card.toString().contains("私密祝福语"));

    OrderSearchCondition cond = new OrderSearchCondition();
    cond.setUserName("敏感收件人");
    cond.setTelNumberLast4("5678");
    cond.setOrderId("ord_search_secret");
    cond.setCustomerNotes("买家敏感备注");
    cond.setMerchantNotes("商家敏感备注");
    String condStr = cond.toString();
    assertFalse(condStr.contains("敏感收件人"));
    assertFalse(condStr.contains("5678"));
    assertFalse(condStr.contains("ord_search_secret"));
    assertFalse(condStr.contains("买家敏感备注"));
    assertFalse(condStr.contains("商家敏感备注"));

    OrderListParam orderListParam = new OrderListParam();
    orderListParam.setOpenid(987654321);
    assertFalse(orderListParam.toString().contains("987654321"));

    // PrivateNumberAddPhoneParam / PrivateNumberSendVerifyCodeParam 新旧构造器 equals/hashCode 一致
    PrivateNumberAddPhoneParam addByLegacy = new PrivateNumberAddPhoneParam("13800001111");
    PrivateNumberAddPhoneParam addByMobile = new PrivateNumberAddPhoneParam("13800001111", null, null);
    assertEquals(addByLegacy, addByMobile);
    assertEquals(addByLegacy.hashCode(), addByMobile.hashCode());

    PrivateNumberSendVerifyCodeParam sendBySetter = new PrivateNumberSendVerifyCodeParam();
    sendBySetter.setPhone("13900002222");
    PrivateNumberSendVerifyCodeParam sendByCtor = new PrivateNumberSendVerifyCodeParam("13900002222");
    assertEquals(sendBySetter, sendByCtor);
    assertEquals(sendBySetter.hashCode(), sendByCtor.hashCode());

    // RealNumberViewAuditResponse 双向对称回退
    RealNumberViewAuditResponse onlyStatus = new RealNumberViewAuditResponse();
    onlyStatus.setAuditStatus(2);
    assertEquals(onlyStatus.getAuditState(), Integer.valueOf(2));
    RealNumberViewAuditResponse onlyState = new RealNumberViewAuditResponse();
    onlyState.setAuditState(3);
    assertEquals(onlyState.getAuditStatus(), Integer.valueOf(3));
  }
}
