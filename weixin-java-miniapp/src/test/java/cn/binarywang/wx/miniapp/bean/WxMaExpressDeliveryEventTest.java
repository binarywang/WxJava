package cn.binarywang.wx.miniapp.bean;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

import cn.binarywang.wx.miniapp.bean.delivery.WxMaDeliveryProviderEventResponse;
import cn.binarywang.wx.miniapp.bean.delivery.WxMaDeliveryWaybillStatusResponse;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressEventContact;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressEventGoodDetail;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressEventInsured;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressProviderEventResponse;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import cn.binarywang.wx.miniapp.message.WxMaMessageRouter;
import cn.binarywang.wx.miniapp.util.crypt.WxMaCryptUtils;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;
import me.chanjar.weixin.common.util.crypto.SHA1;
import org.testng.annotations.Test;

/** 物流助手与即时配送推送事件单元测试. */
public class WxMaExpressDeliveryEventTest {

  @Test
  public void testCancelWaybillAndResponse() {
    String xml = "<xml>\n"
        + "  <ToUserName><![CDATA[gh_abcdefg]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[oABCD]]></FromUserName>\n"
        + "  <CreateTime>1533042556</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[cancel_waybill]]></Event>\n"
        + "  <BizID><![CDATA[xyz]]></BizID>\n"
        + "  <BizPwd><![CDATA[pwd-secret]]></BizPwd>\n"
        + "  <ShopAppID><![CDATA[wxABCD]]></ShopAppID>\n"
        + "  <OrderID><![CDATA[ord-001]]></OrderID>\n"
        + "  <WayBillID><![CDATA[wb-001]]></WayBillID>\n"
        + "</xml>";
    WxMaMessage msg = WxMaMessage.fromXml(xml);
    assertEquals(msg.getEvent(), WxMaConstants.EventType.CANCEL_WAYBILL);
    assertEquals(msg.getBizId(), "xyz");
    assertEquals(msg.getBizPwd(), "pwd-secret");
    assertEquals(msg.getShopAppId(), "wxABCD");
    assertEquals(msg.getOrderId(), "ord-001");
    assertEquals(msg.getWayBillId(), "wb-001");

    WxMaExpressProviderEventResponse resp = new WxMaExpressProviderEventResponse()
        .setToUserName(msg.getFromUser())
        .setFromUserName(msg.getToUser())
        .setCreateTime(1533042556L)
        .setEvent(WxMaConstants.EventType.CANCEL_WAYBILL)
        .setBizId("xyz")
        .setOrderId("ord-001")
        .setWayBillId("wb-001")
        .setResultCode(0)
        .setResultMsg("success");
    assertTrue(resp.toXml().contains("<ResultCode>0</ResultCode>"));
    assertTrue(resp.toJson().contains("\"ResultCode\":0"));
    assertFalse(resp.toString().contains("ord-001"));
  }

  @Test
  public void testCheckBizAndGetQuota() {
    String checkBizJson = "{\"ToUserName\":\"gh_abcdefg\",\"FromUserName\":\"oABCD\","
        + "\"CreateTime\":1533042556,\"MsgType\":\"event\",\"Event\":\"check_biz\","
        + "\"BizID\":\"xyz\",\"BizPwd\":\"pwd-123\",\"ShopAppID\":\"wxABCD\","
        + "\"ShopName\":\"测试商户\",\"ShopTelphone\":\"13800000000\",\"ShopContact\":\"张三\","
        + "\"ServiceName\":\"标准快递\",\"SenderProvince\":\"广东省\",\"SenderCity\":\"广州市\","
        + "\"SenderArea\":\"海珠区\",\"SenderAddress\":\"新港中路397号\"}";
    WxMaMessage checkMsg = WxMaMessage.fromJson(checkBizJson);
    assertEquals(checkMsg.getEvent(), WxMaConstants.EventType.CHECK_BIZ);
    assertEquals(checkMsg.getShopName(), "测试商户");
    assertEquals(checkMsg.getShopTelphone(), "13800000000");
    assertEquals(checkMsg.getShopContact(), "张三");
    assertEquals(checkMsg.getExpressServiceName(), "标准快递");
    assertEquals(checkMsg.getSenderProvince(), "广东省");
    assertEquals(checkMsg.getSenderCity(), "广州市");
    assertEquals(checkMsg.getSenderArea(), "海珠区");
    assertEquals(checkMsg.getSenderAddress(), "新港中路397号");

    String quotaXml = "<xml><ToUserName><![CDATA[gh_abcdefg]]></ToUserName>"
        + "<FromUserName><![CDATA[oABCD]]></FromUserName><CreateTime>1533042556</CreateTime>"
        + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[get_quota]]></Event>"
        + "<BizID><![CDATA[xyz]]></BizID><BizPwd><![CDATA[pwd-123]]></BizPwd>"
        + "<ShopAppID><![CDATA[wxABCD]]></ShopAppID></xml>";
    WxMaMessage quotaMsg = WxMaMessage.fromXml(quotaXml);
    assertEquals(quotaMsg.getEvent(), WxMaConstants.EventType.GET_QUOTA);
    assertEquals(quotaMsg.getBizId(), "xyz");
    WxMaExpressProviderEventResponse quotaResp = new WxMaExpressProviderEventResponse()
        .setEvent(WxMaConstants.EventType.GET_QUOTA)
        .setBizId("xyz")
        .setResultCode(0)
        .setResultMsg("success")
        .setQuota(500L);
    assertTrue(quotaResp.toXml().contains("<Quota>500</Quota>"));
  }

  @Test
  public void testAddWaybillXml() {
    String xml = "<xml>\n"
        + "  <ToUserName><![CDATA[gh_abcdefg]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[oABCD]]></FromUserName>\n"
        + "  <CreateTime>1533042556</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[add_waybill]]></Event>\n"
        + "  <Token>tok-1</Token>\n"
        + "  <OrderID><![CDATA[ord-add-1]]></OrderID>\n"
        + "  <BizID><![CDATA[xyz]]></BizID>\n"
        + "  <BizPwd><![CDATA[pwd-1]]></BizPwd>\n"
        + "  <ShopAppID><![CDATA[wxABCD]]></ShopAppID>\n"
        + "  <WayBillID><![CDATA[123456789]]></WayBillID>\n"
        + "  <Remark><![CDATA[易碎物品]]></Remark>\n"
        + "  <Sender><Name><![CDATA[发件人甲]]></Name><Mobile><![CDATA[13811112222]]></Mobile></Sender>\n"
        + "  <Receiver><Name><![CDATA[收件人乙]]></Name><Mobile><![CDATA[13933334444]]></Mobile></Receiver>\n"
        + "  <Cargo><Weight>1.2</Weight><Count>1</Count>"
        + "<DetailList><Name><![CDATA[测试商品]]></Name><Count>1</Count></DetailList></Cargo>\n"
        + "  <Insured><UseInsured>1</UseInsured><InsuredValue>10000</InsuredValue></Insured>\n"
        + "  <Service><ServiceType>0</ServiceType><ServiceName><![CDATA[标准快递]]></ServiceName></Service>\n"
        + "</xml>";
    WxMaMessage msg = WxMaMessage.fromXml(xml);
    assertEquals(msg.getEvent(), WxMaConstants.EventType.ADD_WAYBILL);
    assertEquals(msg.getExpressToken(), "tok-1");
    assertEquals(msg.getRemark(), "易碎物品");
    assertEquals(msg.getSender().getName(), "发件人甲");
    assertEquals(msg.getSender().getMobile(), "13811112222");
    assertEquals(msg.getReceiver().getName(), "收件人乙");
    assertEquals(msg.getCargo().getWeight(), Double.valueOf(1.2));
    assertEquals(msg.getCargo().getDetailList().get(0).getName(), "测试商品");
    assertEquals(msg.getInsured().getUseInsured(), Integer.valueOf(1));
    assertEquals(msg.getInsured().getInsuredValue(), Long.valueOf(10000L));
    assertEquals(msg.getExpressService().getServiceName(), "标准快递");
    assertFalse(msg.getSender().toString().contains("13811112222"));
    assertFalse(msg.getReceiver().toString().contains("13933334444"));
  }

  @Test
  public void testWaybillNotifyQueryAndAddExpressPath() {
    String queryXml = "<xml><ToUserName>gh_1</ToUserName><FromUserName>o_1</FromUserName>"
        + "<MsgType>event</MsgType><Event>waybill_notify_query</Event>"
        + "<CreateTime>1600152165</CreateTime><WaybillId>557007127498128</WaybillId>"
        + "<SenderPhone>13763357711</SenderPhone><ReceiverPhone>13763357722</ReceiverPhone></xml>";
    WxMaMessage queryMsg = WxMaMessage.fromXml(queryXml);
    assertEquals(queryMsg.getEvent(), WxMaConstants.EventType.WAYBILL_NOTIFY_QUERY);
    assertEquals(queryMsg.getWayBillId(), "557007127498128");
    assertEquals(queryMsg.getSenderPhone(), "13763357711");
    assertEquals(queryMsg.getReceiverPhone(), "13763357722");

    WxMaExpressProviderEventResponse queryResp = new WxMaExpressProviderEventResponse()
        .setEvent(WxMaConstants.EventType.WAYBILL_NOTIFY_QUERY)
        .setResultCode(0)
        .setResultMsg("OK")
        .setWaybillCreateTime(1600000000L)
        .setPath(Collections.singletonList(
            new WxMaExpressProviderEventResponse.WaybillPathItem()
                .setActionType(300001)
                .setActionTime(1600000000L)
                .setActionMsg("派送中")
                .setDeliveryCourierName("张三")
                .setDeliveryCourierPhone("13900001111")));
    String respXml = queryResp.toXml();
    assertTrue(respXml.contains("<WaybillCreateTime>1600000000</WaybillCreateTime>"));
    assertTrue(respXml.contains("<ActionType>300001</ActionType>"));
    assertFalse(queryResp.getPath().get(0).toString().contains("13900001111"));

    String pathJson = "{\"ToUserName\":\"toUser\",\"FromUserName\":\"fromUser\","
        + "\"CreateTime\":1546924844,\"MsgType\":\"event\",\"Event\":\"add_express_path\","
        + "\"DeliveryID\":\"SF\",\"WayBillId\":\"wb-path-1\",\"OrderId\":\"ord-path-1\","
        + "\"Version\":2,\"Count\":1,\"Actions\":[{\"ActionTime\":1546924840,"
        + "\"ActionType\":100001,\"ActionMsg\":\"已揽件\"}]}";
    WxMaMessage pathMsg = WxMaMessage.fromJson(pathJson);
    assertEquals(pathMsg.getEvent(), WxMaConstants.EventType.ADD_EXPRESS_PATH);
    assertEquals(pathMsg.getDeliveryIdUpper(), "SF");
    assertEquals(pathMsg.getWayBillId(), "wb-path-1");
    assertEquals(pathMsg.getOrderId(), "ord-path-1");
    assertEquals(pathMsg.getExpressVersion(), Integer.valueOf(2));
    assertEquals(pathMsg.getActions().get(0).getActionMsg(), "已揽件");
  }

  @Test
  public void testMerchantExpressEventsAndUpdateWaybillStatus() {
    String bindXml = "<xml><ToUserName><![CDATA[toUser]]></ToUserName>"
        + "<FromUserName><![CDATA[fromUser]]></FromUserName><CreateTime>1546924844</CreateTime>"
        + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[update_business_bind_result]]></Event>"
        + "<errcode>0</errcode><errmsg><![CDATA[ok]]></errmsg>"
        + "<delivery_id><![CDATA[EMS]]></delivery_id><biz_id><![CDATA[1234567]]></biz_id></xml>";
    WxMaMessage bindMsg = WxMaMessage.fromXml(bindXml);
    assertEquals(bindMsg.getEvent(), WxMaConstants.EventType.UPDATE_BUSINESS_BIND_RESULT);
    assertEquals(bindMsg.getErrcode(), Integer.valueOf(0));
    assertEquals(bindMsg.getDeliveryId(), "EMS");
    assertEquals(bindMsg.getBizIdLower(), "1234567");

    String claimXml = "<xml><ToUserName>gh_abcdefg</ToUserName><FromUserName>oABCD</FromUserName>"
        + "<CreateTime>1234455555</CreateTime><MsgType>event</MsgType>"
        + "<Event>wxainsurance_claim_result</Event>"
        + "<upload_event><OrderNo><![CDATA[42000021662024]]></OrderNo><Status>5</Status>"
        + "<FinishTime>1234455555</FinishTime></upload_event></xml>";
    WxMaMessage claimMsg = WxMaMessage.fromXml(claimXml);
    assertEquals(claimMsg.getEvent(), WxMaConstants.EventType.WXAINSURANCE_CLAIM_RESULT);
    assertNotNull(claimMsg.getUploadEvent());
    assertEquals(claimMsg.getUploadEvent().getOrderNo(), "42000021662024");
    assertEquals(claimMsg.getUploadEvent().getStatus(), Integer.valueOf(5));
    assertFalse(claimMsg.getUploadEvent().toString().contains("42000021662024"));

    String deliveryJson = "{\"ToUserName\":\"toUser\",\"FromUserName\":\"fromUser\","
        + "\"CreateTime\":1546924844,\"MsgType\":\"event\",\"Event\":\"update_waybill_status\","
        + "\"shopid\":\"shop-1\",\"shop_order_id\":\"sord-1\",\"waybill_id\":\"dwb-1\","
        + "\"action_time\":1546924844,\"order_status\":102,\"action_msg\":\"已接单\","
        + "\"shop_no\":\"no-1\",\"agent\":{\"name\":\"骑手张\",\"phone\":\"13899990000\",\"reach_time\":1546926000}}";
    WxMaMessage deliveryMsg = WxMaMessage.fromJson(deliveryJson);
    assertEquals(deliveryMsg.getEvent(), WxMaConstants.EventType.UPDATE_WAYBILL_STATUS);
    assertEquals(deliveryMsg.getShopid(), "shop-1");
    assertEquals(deliveryMsg.getShopOrderId(), "sord-1");
    assertEquals(deliveryMsg.getDeliveryWaybillId(), "dwb-1");
    assertEquals(deliveryMsg.getOrderStatus(), Integer.valueOf(102));
    assertEquals(deliveryMsg.getAgent().getName(), "骑手张");
    assertEquals(deliveryMsg.getAgent().getPhone(), "13899990000");
    assertEquals(deliveryMsg.getAgent().getReachTime(), Long.valueOf(1546926000L));
    assertFalse(deliveryMsg.getAgent().toString().contains("13899990000"));

    WxMaDeliveryWaybillStatusResponse deliveryResp = new WxMaDeliveryWaybillStatusResponse()
        .setToUserName("fromUser")
        .setFromUserName("toUser")
        .setCreateTime(1546924844L)
        .setResultCode(0)
        .setResultMsg("ok");
    assertTrue(deliveryResp.toJson().contains("\"resultcode\":0"));
    assertTrue(deliveryResp.toXml().contains("<resultcode>0</resultcode>"));
    assertFalse(deliveryResp.toString().contains("fromUser"));
  }

  @Test
  public void testNotifySingleWaybillPayAndWaybillComplaint() {
    String payXml = "<xml>\n"
        + "  <ToUserName><![CDATA[gh_express_001]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[wx_team_openid]]></FromUserName>\n"
        + "  <CreateTime>1710000100</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[NOTIFY_SINGLE_WAYBILL_PAY]]></Event>\n"
        + "  <Token><![CDATA[tok_pay_001]]></Token>\n"
        + "  <WXAppId><![CDATA[wxMerchant001]]></WXAppId>\n"
        + "  <OrderID><![CDATA[ord_pay_001]]></OrderID>\n"
        + "  <WayBillID><![CDATA[wb_pay_001]]></WayBillID>\n"
        + "  <Fee>1250</Fee>\n"
        + "  <OriginalFee>1500</OriginalFee>\n"
        + "  <PayOrderId><![CDATA[420000123456789]]></PayOrderId>\n"
        + "  <PayFinishTime>1710000099</PayFinishTime>\n"
        + "</xml>";
    WxMaMessage payXmlMsg = WxMaMessage.fromXml(payXml);
    assertEquals(payXmlMsg.getEvent(), "NOTIFY_SINGLE_WAYBILL_PAY");
    assertEquals(payXmlMsg.getExpressToken(), "tok_pay_001");
    assertEquals(payXmlMsg.getWxAppId(), "wxMerchant001");
    assertEquals(payXmlMsg.getOrderId(), "ord_pay_001");
    assertEquals(payXmlMsg.getWayBillId(), "wb_pay_001");
    assertEquals(payXmlMsg.getFee(), Long.valueOf(1250L));
    assertEquals(payXmlMsg.getOriginalFee(), Long.valueOf(1500L));
    assertEquals(payXmlMsg.getPayOrderId(), "420000123456789");
    assertEquals(payXmlMsg.getPayFinishTime(), Long.valueOf(1710000099L));
    assertFalse(payXmlMsg.toString().contains("tok_pay_001"));
    assertFalse(payXmlMsg.toString().contains("420000123456789"));
    assertFalse(payXmlMsg.toString().contains("ord_pay_001"));
    assertFalse(payXmlMsg.toString().contains("wb_pay_001"));
    assertFalse(payXmlMsg.toString().contains("wx_team_openid"));

    String payJson = "{\"ToUserName\":\"gh_express_001\",\"FromUserName\":\"wx_team_openid\","
        + "\"CreateTime\":1710000100,\"MsgType\":\"event\",\"Event\":\"notify_single_waybill_pay\","
        + "\"Token\":\"tok_pay_002\",\"WXAppId\":\"wxMerchant002\",\"OrderID\":\"ord_pay_002\","
        + "\"WayBillID\":\"wb_pay_002\",\"Fee\":880,\"OriginalFee\":1000,"
        + "\"PayOrderId\":\"420000987654321\",\"PayFinishTime\":1710000199}";
    WxMaMessage payJsonMsg = WxMaMessage.fromJson(payJson);
    assertEquals(payJsonMsg.getEvent(), WxMaConstants.EventType.NOTIFY_SINGLE_WAYBILL_PAY);
    assertEquals(payJsonMsg.getPayOrderId(), "420000987654321");
    assertEquals(payJsonMsg.getFee(), Long.valueOf(880L));
    assertEquals(payJsonMsg.getOriginalFee(), Long.valueOf(1000L));
    assertFalse(payJsonMsg.toString().contains("tok_pay_002"));
    assertFalse(payJsonMsg.toString().contains("420000987654321"));

    WxMaExpressProviderEventResponse payResp = new WxMaExpressProviderEventResponse()
        .setToUserName(payXmlMsg.getFromUser())
        .setFromUserName(payXmlMsg.getToUser())
        .setCreateTime(1710000101L)
        .setEvent(WxMaConstants.EventType.QUERY_SINGLE_WAYBILL_PAY)
        .setResultCode(0)
        .setResultMsg("ok");
    assertTrue(payResp.toXml().contains("<Event><![CDATA[query_single_waybill_pay]]></Event>"));
    assertTrue(payResp.toXml().contains("<ResultCode>0</ResultCode>"));
    assertFalse(payResp.toString().contains("wx_team_openid"));

    String complaintXml = "<xml>\n"
        + "  <ToUserName><![CDATA[gh_express_001]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[wx_team_openid]]></FromUserName>\n"
        + "  <CreateTime>1710000200</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[waybill_complaint]]></Event>\n"
        + "  <Token><![CDATA[tok_cmp_001]]></Token>\n"
        + "  <WXAppId><![CDATA[wxMerchant001]]></WXAppId>\n"
        + "  <OrderID><![CDATA[ord_cmp_001]]></OrderID>\n"
        + "  <WayBillID><![CDATA[wb_cmp_001]]></WayBillID>\n"
        + "  <ComplainType>1004</ComplainType>\n"
        + "  <Content><![CDATA[快件派送延迟两天]]></Content>\n"
        + "  <Pic><![CDATA[https://example.com/1.jpg|https://example.com/2.jpg]]></Pic>\n"
        + "  <Name><![CDATA[李四]]></Name>\n"
        + "  <Phone><![CDATA[13900001111]]></Phone>\n"
        + "</xml>";
    WxMaMessage complaintXmlMsg = WxMaMessage.fromXml(complaintXml);
    assertEquals(complaintXmlMsg.getEvent(), WxMaConstants.EventType.WAYBILL_COMPLAINT);
    assertEquals(complaintXmlMsg.getWxAppId(), "wxMerchant001");
    assertEquals(complaintXmlMsg.getComplainType(), Integer.valueOf(WxMaConstants.WaybillComplainType.DELAY));
    assertEquals(complaintXmlMsg.getContent(), "快件派送延迟两天");
    assertEquals(complaintXmlMsg.getComplaintPic(), "https://example.com/1.jpg|https://example.com/2.jpg");
    assertEquals(complaintXmlMsg.getComplaintName(), "李四");
    assertEquals(complaintXmlMsg.getComplaintPhone(), "13900001111");
    assertFalse(complaintXmlMsg.toString().contains("李四"));
    assertFalse(complaintXmlMsg.toString().contains("13900001111"));
    assertFalse(complaintXmlMsg.toString().contains("https://example.com/1.jpg"));
    assertFalse(complaintXmlMsg.toString().contains("快件派送延迟两天"));
    assertFalse(complaintXmlMsg.toString().contains("tok_cmp_001"));
    assertFalse(complaintXmlMsg.toString().contains("ord_cmp_001"));
    assertFalse(complaintXmlMsg.toString().contains("wb_cmp_001"));
    assertFalse(complaintXmlMsg.toString().contains("wx_team_openid"));

    String complaintJson = "{\"ToUserName\":\"gh_express_001\",\"FromUserName\":\"wx_team_openid\","
        + "\"CreateTime\":1710000201,\"MsgType\":\"event\",\"Event\":\"WAYBILL_COMPLAINT\","
        + "\"Token\":\"tok_cmp_002\",\"WXAppId\":\"wxMerchant002\",\"OrderID\":\"ord_cmp_002\","
        + "\"WayBillID\":\"wb_cmp_002\",\"ComplainType\":1006,\"Content\":\"外包装破损\","
        + "\"Pic\":\"https://example.com/3.jpg\",\"Name\":\"王五\",\"Phone\":\"13700002222\"}";
    WxMaMessage complaintJsonMsg = WxMaMessage.fromJson(complaintJson);
    assertEquals(complaintJsonMsg.getComplainType(),
        Integer.valueOf(WxMaConstants.WaybillComplainType.DAMAGED_OR_SHORT));
    assertEquals(complaintJsonMsg.getComplaintName(), "王五");
    assertEquals(complaintJsonMsg.getComplaintPhone(), "13700002222");
    assertFalse(complaintJsonMsg.toString().contains("王五"));
    assertFalse(complaintJsonMsg.toString().contains("13700002222"));
    assertFalse(complaintJsonMsg.toString().contains("https://example.com/3.jpg"));
    assertFalse(complaintJsonMsg.toString().contains("外包装破损"));
    assertFalse(complaintJsonMsg.toString().contains("tok_cmp_002"));

    WxMaExpressProviderEventResponse complaintResp = new WxMaExpressProviderEventResponse()
        .setToUserName(complaintXmlMsg.getFromUser())
        .setFromUserName(complaintXmlMsg.getToUser())
        .setCreateTime(1710000202L)
        .setEvent(WxMaConstants.EventType.WAYBILL_COMPLAINT)
        .setResultCode(0)
        .setResultMsg("received");
    assertTrue(complaintResp.toXml().contains("<Event><![CDATA[waybill_complaint]]></Event>"));

    // 验证 WxMaMessageRouter 不区分大小写事件路由命中
    WxMaMessageRouter router = new WxMaMessageRouter(null);
    AtomicReference<String> routed = new AtomicReference<>();
    router.rule().async(false).msgType("event").event(WxMaConstants.EventType.NOTIFY_SINGLE_WAYBILL_PAY)
        .handler((msg, ctx, svc, mgr) -> {
          routed.set("pay:" + msg.getPayOrderId());
          return null;
        }).end()
        .rule().async(false).msgType("event").event(WxMaConstants.EventType.WAYBILL_COMPLAINT)
        .handler((msg, ctx, svc, mgr) -> {
          routed.set("complaint:" + msg.getComplainType());
          return null;
        }).end();

    router.route(payXmlMsg);
    assertEquals(routed.get(), "pay:420000123456789");
    router.route(complaintJsonMsg);
    assertEquals(routed.get(), "complaint:1006");

    // 加密 XML 推送场景脱敏校验（确保不通过 context 或明文 XML 泄露敏感字段）
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wxMerchant001");
    config.setToken("express_token");
    config.setAesKey("abcdefghijklmnopqrstuvwxyz0123456789ABCDEFG");
    WxMaCryptUtils cryptUtils = new WxMaCryptUtils(config);
    String timestamp = "1710000300";
    String nonce = "nonce_express";

    String encryptedPayPayload = cryptUtils.encrypt("1234567890abcdef", payXml);
    String paySignature = SHA1.gen(config.getToken(), timestamp, nonce, encryptedPayPayload);
    String encryptedPayXml = "<xml><Encrypt><![CDATA[" + encryptedPayPayload + "]]></Encrypt></xml>";
    WxMaMessage decryptedPay =
        WxMaMessage.fromEncryptedXml(encryptedPayXml, config, timestamp, nonce, paySignature);
    assertEquals(decryptedPay.getPayOrderId(), "420000123456789");
    String decryptedPayStr = decryptedPay.toString();
    assertFalse(decryptedPayStr.contains("<xml>"));
    assertFalse(decryptedPayStr.contains("\"context\""));
    assertFalse(decryptedPayStr.contains("tok_pay_001"));
    assertFalse(decryptedPayStr.contains("420000123456789"));
    assertFalse(decryptedPayStr.contains("ord_pay_001"));
    assertFalse(decryptedPayStr.contains("wb_pay_001"));
    assertFalse(decryptedPayStr.contains("wx_team_openid"));

    String encryptedComplaintPayload = cryptUtils.encrypt("1234567890abcdef", complaintXml);
    String complaintSignature = SHA1.gen(config.getToken(), timestamp, nonce, encryptedComplaintPayload);
    String encryptedComplaintXml = "<xml><Encrypt><![CDATA[" + encryptedComplaintPayload + "]]></Encrypt></xml>";
    WxMaMessage decryptedComplaint =
        WxMaMessage.fromEncryptedXml(encryptedComplaintXml, config, timestamp, nonce, complaintSignature);
    assertEquals(decryptedComplaint.getComplaintName(), "李四");
    String decryptedComplaintStr = decryptedComplaint.toString();
    assertFalse(decryptedComplaintStr.contains("<xml>"));
    assertFalse(decryptedComplaintStr.contains("\"context\""));
    assertFalse(decryptedComplaintStr.contains("李四"));
    assertFalse(decryptedComplaintStr.contains("13900001111"));
    assertFalse(decryptedComplaintStr.contains("https://example.com/1.jpg"));
    assertFalse(decryptedComplaintStr.contains("快件派送延迟两天"));
    assertFalse(decryptedComplaintStr.contains("tok_cmp_001"));
    assertFalse(decryptedComplaintStr.contains("ord_cmp_001"));
    assertFalse(decryptedComplaintStr.contains("wb_cmp_001"));
    assertFalse(decryptedComplaintStr.contains("wx_team_openid"));
  }

  @Test
  public void testRemindCancelAndEvaluateProviderEvents() {
    String remindXml = "<xml>\n"
        + "  <ToUserName><![CDATA[gh_express_001]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[wx_team_openid]]></FromUserName>\n"
        + "  <CreateTime>1710001001</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[REMIND_WAYBILL]]></Event>\n"
        + "  <Token><![CDATA[tok_rem_001]]></Token>\n"
        + "  <WXAppId><![CDATA[wxMerchant001]]></WXAppId>\n"
        + "  <OrderID><![CDATA[ord_rem_001]]></OrderID>\n"
        + "</xml>";
    WxMaMessage remindMsg = WxMaMessage.fromXml(remindXml);
    assertEquals(remindMsg.getExpressToken(), "tok_rem_001");
    assertEquals(remindMsg.getWxAppId(), "wxMerchant001");
    assertEquals(remindMsg.getOrderId(), "ord_rem_001");
    assertFalse(remindMsg.toString().contains("tok_rem_001"));
    assertFalse(remindMsg.toString().contains("ord_rem_001"));

    WxMaExpressProviderEventResponse remindResp = new WxMaExpressProviderEventResponse()
        .setToUserName(remindMsg.getFromUser())
        .setFromUserName(remindMsg.getToUser())
        .setCreateTime(1710001002L)
        .setEvent(WxMaConstants.EventType.REMIND_WAYBILL)
        .setResultCode(0)
        .setResultMsg("ok")
        .setWayBillId("wb_rem_001")
        .setEstimatedDeliveryTime("2026-12-31");
    assertTrue(remindResp.toXml().contains("<EstimatedDeliveryTime><![CDATA[2026-12-31]]></EstimatedDeliveryTime>"));
    assertTrue(remindResp.toJson().contains("\"EstimatedDeliveryTime\":\"2026-12-31\""));

    String cancelJson = "{\"ToUserName\":\"gh_express_001\",\"FromUserName\":\"wx_team_openid\","
        + "\"CreateTime\":1710001003,\"MsgType\":\"event\",\"Event\":\"cancel_single_waybill\","
        + "\"Token\":\"tok_c_001\",\"WXAppId\":\"wxMerchant001\",\"OrderID\":\"ord_c_001\","
        + "\"WayBillID\":\"wb_c_001\",\"CancelID\":2,\"CancelReason\":\"填错地址重新下单\"}";
    WxMaMessage cancelMsg = WxMaMessage.fromJson(cancelJson);
    assertEquals(cancelMsg.getEvent(), WxMaConstants.EventType.CANCEL_SINGLE_WAYBILL);
    assertEquals(cancelMsg.getCancelId(), Integer.valueOf(WxMaConstants.SingleWaybillCancelId.WRONG_ORDER));
    assertEquals(cancelMsg.getCancelReason(), "填错地址重新下单");
    assertFalse(cancelMsg.toString().contains("tok_c_001"));
    assertFalse(cancelMsg.toString().contains("wb_c_001"));

    String evalXml = "<xml>\n"
        + "  <ToUserName><![CDATA[gh_express_001]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[wx_team_openid]]></FromUserName>\n"
        + "  <CreateTime>1710001004</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[waybill_evaluate_agent]]></Event>\n"
        + "  <Token><![CDATA[tok_eval_001]]></Token>\n"
        + "  <WXAppId><![CDATA[wxMerchant001]]></WXAppId>\n"
        + "  <OrderID><![CDATA[ord_eval_001]]></OrderID>\n"
        + "  <WayBillID><![CDATA[wb_eval_001]]></WayBillID>\n"
        + "  <CourierType>1</CourierType>\n"
        + "  <Score>5</Score>\n"
        + "</xml>";
    WxMaMessage evalMsg = WxMaMessage.fromXml(evalXml);
    assertEquals(evalMsg.getEvent(), WxMaConstants.EventType.WAYBILL_EVALUATE_AGENT);
    assertEquals(evalMsg.getCourierType(), Integer.valueOf(1));
    assertEquals(evalMsg.getScore(), Integer.valueOf(5));
    assertFalse(evalMsg.toString().contains("tok_eval_001"));
    assertFalse(evalMsg.toString().contains("wb_eval_001"));
  }

  @Test
  public void testAddSingleWaybillAndQueryFeeAndQueryWaybill() {
    String addSingleXml = "<xml>\n"
        + "  <ToUserName><![CDATA[gh_express_001]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[wx_team_openid]]></FromUserName>\n"
        + "  <CreateTime>1710002001</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[add_single_waybill]]></Event>\n"
        + "  <Token><![CDATA[tok_add_001]]></Token>\n"
        + "  <WXAppId><![CDATA[wxMerchant001]]></WXAppId>\n"
        + "  <OrderID><![CDATA[ord_add_001]]></OrderID>\n"
        + "  <Sender><Name><![CDATA[寄件甲]]></Name><Tel><![CDATA[020-88888888]]></Tel>"
        + "<Mobile><![CDATA[13811110001]]></Mobile><Province><![CDATA[广东省]]></Province>"
        + "<City><![CDATA[广州市]]></City><Area><![CDATA[海珠区]]></Area>"
        + "<Street><![CDATA[新港中路]]></Street><Address><![CDATA[397号]]></Address><Id><![CDATA[addr_s_1]]></Id></Sender>\n"
        + "  <Receiver><Name><![CDATA[收件乙]]></Name><Mobile><![CDATA[13922220002]]></Mobile>"
        + "<Province><![CDATA[北京市]]></Province><City><![CDATA[北京市]]></City>"
        + "<Area><![CDATA[朝阳区]]></Area><Street><![CDATA[建国路]]></Street>"
        + "<Address><![CDATA[88号]]></Address><Id><![CDATA[addr_r_1]]></Id></Receiver>\n"
        + "  <GoodDetail><Weight>2.5</Weight><Special>1</Special></GoodDetail>\n"
        + "  <Insured><UseInsured>1</UseInsured><InsuredValue>20000</InsuredValue></Insured>\n"
        + "  <ExpectStartTime>1710003000</ExpectStartTime>\n"
        + "  <ExpectEndTime>1710006600</ExpectEndTime>\n"
        + "  <Settingment>2</Settingment>\n"
        + "  <CompanyID><![CDATA[zto_comp_01]]></CompanyID>\n"
        + "  <Account><![CDATA[monthly_acc_01]]></Account>\n"
        + "  <AccountPwd><![CDATA[secret_pwd_999]]></AccountPwd>\n"
        + "  <Remark><![CDATA[轻拿轻放]]></Remark>\n"
        + "  <PickUpStartTime>1710004000</PickUpStartTime>\n"
        + "  <PickUpEndTime>1710007600</PickUpEndTime>\n"
        + "  <Scene>1</Scene>\n"
        + "</xml>";

    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wxMerchant001");
    config.setToken("single_token");
    config.setAesKey("abcdefghijklmnopqrstuvwxyz0123456789ABCDEFG");
    WxMaCryptUtils cryptUtils = new WxMaCryptUtils(config);
    String timestamp = "1710002001";
    String nonce = "nonce_single";
    String encPayload = cryptUtils.encrypt("1234567890abcdef", addSingleXml);
    String sig = SHA1.gen(config.getToken(), timestamp, nonce, encPayload);
    WxMaMessage addMsg = WxMaMessage.fromEncryptedXml(
        "<xml><Encrypt><![CDATA[" + encPayload + "]]></Encrypt></xml>", config, timestamp, nonce, sig);

    assertEquals(addMsg.getEvent(), WxMaConstants.EventType.ADD_SINGLE_WAYBILL);
    assertEquals(addMsg.getSender().getStreet(), "新港中路");
    assertEquals(addMsg.getSender().getId(), "addr_s_1");
    assertEquals(addMsg.getReceiver().getStreet(), "建国路");
    assertEquals(addMsg.getGoodDetail().getWeight(), Double.valueOf(2.5));
    assertEquals(addMsg.getGoodDetail().getSpecial(), Integer.valueOf(1));
    assertEquals(addMsg.getExpectStartTime(), Long.valueOf(1710003000L));
    assertEquals(addMsg.getExpectEndTime(), Long.valueOf(1710006600L));
    assertEquals(addMsg.getSettingment(), Integer.valueOf(2));
    assertEquals(addMsg.getCompanyId(), "zto_comp_01");
    assertEquals(addMsg.getAccount(), "monthly_acc_01");
    assertEquals(addMsg.getAccountPwd(), "secret_pwd_999");
    assertEquals(addMsg.getPickUpStartTime(), Long.valueOf(1710004000L));
    assertEquals(addMsg.getPickUpEndTime(), Long.valueOf(1710007600L));
    assertEquals(addMsg.getScene(), Integer.valueOf(WxMaConstants.SingleWaybillScene.C_SCATTER));

    String addMsgStr = addMsg.toString();
    assertFalse(addMsgStr.contains("<xml>"));
    assertFalse(addMsgStr.contains("\"context\""));
    assertFalse(addMsgStr.contains("secret_pwd_999"));
    assertFalse(addMsgStr.contains("monthly_acc_01"));
    assertFalse(addMsgStr.contains("13811110001"));
    assertFalse(addMsgStr.contains("13922220002"));
    assertFalse(addMsgStr.contains("寄件甲"));
    assertFalse(addMsgStr.contains("tok_add_001"));

    WxMaExpressProviderEventResponse addResp = new WxMaExpressProviderEventResponse()
        .setToUserName(addMsg.getFromUser())
        .setFromUserName(addMsg.getToUser())
        .setCreateTime(1710002002L)
        .setEvent(WxMaConstants.EventType.ADD_SINGLE_WAYBILL)
        .setResultCode(0)
        .setResultMsg("ok")
        .setWayBillId("wb_single_001")
        .setEstimatedDeliveryTime("2026-12-30")
        .setJumpPath("/pages/order/detail?id=1")
        .setPickCode("8912");
    String addRespXml = addResp.toXml();
    assertTrue(addRespXml.contains("<JumpPath><![CDATA[/pages/order/detail?id=1]]></JumpPath>"));
    assertTrue(addRespXml.contains("<PickCode><![CDATA[8912]]></PickCode>"));

    String queryFeeJson = "{\"ToUserName\":\"gh_express_001\",\"FromUserName\":\"wx_team_openid\","
        + "\"CreateTime\":1710002003,\"MsgType\":\"event\",\"Event\":\"query_single_waybill_fee\","
        + "\"Sender\":{\"Name\":\"发件A\",\"Mobile\":\"13800001111\",\"Province\":\"广东省\",\"City\":\"深圳市\","
        + "\"Area\":\"南山区\",\"Street\":\"高新南一道\",\"Address\":\"9号\"},"
        + "\"Receiver\":{\"Name\":\"收件B\",\"Mobile\":\"13900002222\",\"Province\":\"上海市\",\"City\":\"上海市\","
        + "\"Area\":\"浦东新区\",\"Street\":\"世纪大道\",\"Address\":\"1号\"},"
        + "\"GoodDetail\":{\"Weight\":1.5,\"Special\":0},\"Scene\":3}";
    WxMaMessage feeMsg = WxMaMessage.fromJson(queryFeeJson);
    assertEquals(feeMsg.getEvent(), WxMaConstants.EventType.QUERY_SINGLE_WAYBILL_FEE);
    assertEquals(feeMsg.getGoodDetail().getWeight(), Double.valueOf(1.5));
    assertEquals(feeMsg.getScene(), Integer.valueOf(WxMaConstants.SingleWaybillScene.B_DELIVERY));
    assertFalse(feeMsg.toString().contains("13800001111"));
    assertFalse(feeMsg.toString().contains("13900002222"));

    String queryWaybillXml = "<xml><ToUserName><![CDATA[gh_express_001]]></ToUserName>"
        + "<FromUserName><![CDATA[wx_team_openid]]></FromUserName><CreateTime>1710002004</CreateTime>"
        + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[query_single_waybill]]></Event>"
        + "<Token><![CDATA[tok_qw_001]]></Token><WXAppId><![CDATA[wxMerchant001]]></WXAppId>"
        + "<WaybillId><![CDATA[wb_qw_001]]></WaybillId><OrderID><![CDATA[ord_qw_001]]></OrderID></xml>";
    WxMaMessage qwMsg = WxMaMessage.fromXml(queryWaybillXml);
    assertEquals(qwMsg.getEvent(), WxMaConstants.EventType.QUERY_SINGLE_WAYBILL);
    assertEquals(qwMsg.getWayBillId(), "wb_qw_001");
    assertFalse(qwMsg.toString().contains("tok_qw_001"));
    assertFalse(qwMsg.toString().contains("wb_qw_001"));

    WxMaExpressProviderEventResponse qwResp = new WxMaExpressProviderEventResponse()
        .setToUserName(qwMsg.getFromUser())
        .setFromUserName(qwMsg.getToUser())
        .setCreateTime(1710002005L)
        .setEvent(WxMaConstants.EventType.QUERY_SINGLE_WAYBILL)
        .setResultCode(0)
        .setResultMsg("ok")
        .setWayBillId("wb_qw_001")
        .setSender(new WxMaExpressEventContact().setName("寄件人").setMobile("13800000001"))
        .setReceiver(new WxMaExpressEventContact().setName("收件人").setMobile("13900000002"))
        .setGoodDetail(new WxMaExpressEventGoodDetail().setWeight(1.8).setSpecial(0))
        .setInsured(new WxMaExpressEventInsured().setUseInsured(1).setInsuredValue(5000L))
        .setPathInfo(new WxMaExpressProviderEventResponse.PathInfo()
            .setPathInfo(Collections.singletonList(
                new WxMaExpressProviderEventResponse.SingleWaybillPathItem()
                    .setActionTime(1710002000L)
                    .setActionType(100001)
                    .setActionMsg("已揽件")
                    .setPickupCourierName("王取件")
                    .setPickupCourierPhone("13700003333"))))
        .setFee(1200L)
        .setOriginalFee(1500L)
        .setOnlinePay(1)
        .setPayResult(1);
    String qwRespXml = qwResp.toXml();
    String qwRespJson = qwResp.toJson();
    assertTrue(qwRespXml.contains("<OnlinePay>1</OnlinePay>"));
    assertTrue(qwRespXml.contains("<PayResult>1</PayResult>"));
    assertTrue(qwRespXml.contains("<action_type>100001</action_type>"));
    assertTrue(qwRespJson.contains("\"path_info\""));
    assertTrue(qwRespJson.contains("\"Fee\":1200"));
    assertFalse(qwResp.toString().contains("13700003333"));
  }

  @Test
  public void testWaybillQueryExpectTimeRange() {
    String xml = "<xml>\n"
        + "  <ToUserName><![CDATA[gh_express_001]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[wx_team_openid]]></FromUserName>\n"
        + "  <CreateTime>1710003001</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[waybill_query_expect_time_range]]></Event>\n"
        + "  <WXAppId><![CDATA[wxMerchant001]]></WXAppId>\n"
        + "  <Province><![CDATA[广东省]]></Province>\n"
        + "  <City><![CDATA[广州市]]></City>\n"
        + "  <Area><![CDATA[海珠区]]></Area>\n"
        + "  <Street><![CDATA[新港中路]]></Street>\n"
        + "  <Address><![CDATA[397号T.I.T创意园]]></Address>\n"
        + "  <Id><![CDATA[addr_range_1]]></Id>\n"
        + "</xml>";
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wxMerchant001");
    config.setToken("range_token");
    config.setAesKey("abcdefghijklmnopqrstuvwxyz0123456789ABCDEFG");
    String encPayload = new WxMaCryptUtils(config).encrypt("1234567890abcdef", xml);
    String timestamp = "1710003001";
    String nonce = "nonce_range";
    String sig = SHA1.gen(config.getToken(), timestamp, nonce, encPayload);
    WxMaMessage msg = WxMaMessage.fromEncryptedXml(
        "<xml><Encrypt><![CDATA[" + encPayload + "]]></Encrypt></xml>", config, timestamp, nonce, sig);

    assertEquals(msg.getEvent(), WxMaConstants.EventType.WAYBILL_QUERY_EXPECT_TIME_RANGE);
    assertEquals(msg.getProvince(), "广东省");
    assertEquals(msg.getCity(), "广州市");
    assertEquals(msg.getArea(), "海珠区");
    assertEquals(msg.getStreet(), "新港中路");
    assertEquals(msg.getAddress(), "397号T.I.T创意园");
    assertEquals(msg.getAddressId(), "addr_range_1");

    String msgStr = msg.toString();
    assertFalse(msgStr.contains("<xml>"));
    assertFalse(msgStr.contains("\"context\""));
    assertFalse(msgStr.contains("397号T.I.T创意园"));
    assertFalse(msgStr.contains("新港中路"));
    assertFalse(msgStr.contains("wx_team_openid"));

    WxMaExpressProviderEventResponse resp = new WxMaExpressProviderEventResponse()
        .setToUserName(msg.getFromUser())
        .setFromUserName(msg.getToUser())
        .setCreateTime(1710003002L)
        .setEvent(WxMaConstants.EventType.WAYBILL_QUERY_EXPECT_TIME_RANGE)
        .setResultCode(0)
        .setResultMsg("ok")
        .setExpectTimeRange(2)
        .setValidTimeRange(Arrays.asList(
            new WxMaExpressProviderEventResponse.TimeRangeItem()
                .setStartTime(9).setEndTime(11).setDayDelta(0).setStatus(0),
            new WxMaExpressProviderEventResponse.TimeRangeItem()
                .setStartTime(14).setEndTime(16).setDayDelta(1).setStatus(1)))
        .setAsap(new WxMaExpressProviderEventResponse.TimeRangeItem()
            .setStartTime(10).setEndTime(12).setDayDelta(0).setStatus(0));
    String respXml = resp.toXml();
    String respJson = resp.toJson();
    assertTrue(respXml.contains("<ValidTimeRange>"));
    assertTrue(respXml.contains("<StartTime>9</StartTime>"));
    assertTrue(respXml.contains("<Asap>"));
    assertTrue(respJson.contains("\"ValidTimeRange\":["));
    assertTrue(respJson.contains("\"Asap\":{"));

    // 校验 7 项事件 Router 匹配
    WxMaMessageRouter router = new WxMaMessageRouter(null);
    AtomicReference<String> routed = new AtomicReference<>();
    router.rule().async(false).msgType("event").event(WxMaConstants.EventType.WAYBILL_QUERY_EXPECT_TIME_RANGE)
        .handler((m, ctx, svc, mgr) -> {
          routed.set(m.getAddressId());
          return null;
        }).end();
    router.route(msg);
    assertEquals(routed.get(), "addr_range_1");
  }

  @Test
  public void testDeliveryProviderEvents() {
    // 1. 模拟更新订单状态接口 (mock_update_order_status)
    String mockXml = "<xml>\n"
        + "  <ToUserName><![CDATA[gh_delivery_001]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[wx_team_openid]]></FromUserName>\n"
        + "  <CreateTime>1710004001</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[mock_update_order_status]]></Event>\n"
        + "  <shopid><![CDATA[shop_d_01]]></shopid>\n"
        + "  <shop_order_id><![CDATA[sord_d_01]]></shop_order_id>\n"
        + "  <shop_no><![CDATA[no_d_01]]></shop_no>\n"
        + "  <waybill_id><![CDATA[dwb_d_01]]></waybill_id>\n"
        + "  <delivery_sign><![CDATA[sign_secret_mock_01]]></delivery_sign>\n"
        + "  <order_status>102</order_status>\n"
        + "  <action_time>1710004000</action_time>\n"
        + "  <action_msg><![CDATA[已分配骑手]]></action_msg>\n"
        + "</xml>";
    WxMaMessage mockMsg = WxMaMessage.fromXml(mockXml);
    assertEquals(mockMsg.getEvent(), WxMaConstants.EventType.MOCK_UPDATE_ORDER_STATUS);
    assertEquals(mockMsg.getShopid(), "shop_d_01");
    assertEquals(mockMsg.getShopOrderId(), "sord_d_01");
    assertEquals(mockMsg.getShopNo(), "no_d_01");
    assertEquals(mockMsg.getDeliveryWaybillId(), "dwb_d_01");
    assertEquals(mockMsg.getDeliverySign(), "sign_secret_mock_01");
    assertEquals(mockMsg.getOrderStatus(), Integer.valueOf(WxMaConstants.DeliveryOrderStatus.COURIER_ASSIGNED));
    assertEquals(mockMsg.getActionTime(), Long.valueOf(1710004000L));
    assertEquals(mockMsg.getActionMsg(), "已分配骑手");
    assertFalse(mockMsg.toString().contains("sign_secret_mock_01"));
    assertFalse(mockMsg.toString().contains("sord_d_01"));
    assertFalse(mockMsg.toString().contains("dwb_d_01"));
    assertFalse(mockMsg.toString().contains("wx_team_openid"));

    WxMaDeliveryProviderEventResponse mockResp = new WxMaDeliveryProviderEventResponse()
        .setToUserName(mockMsg.getFromUser())
        .setFromUserName(mockMsg.getToUser())
        .setCreateTime(1710004002L)
        .setEvent(WxMaConstants.EventType.MOCK_UPDATE_ORDER_STATUS)
        .setResultCode(0)
        .setResultMsg("ok");
    assertTrue(mockResp.toXml().contains("<Event><![CDATA[mock_update_order_status]]></Event>"));
    assertTrue(mockResp.toJson().contains("\"resultcode\":0"));

    // 2. 取消订单操作 (transport_cancel_order) 加密 XML 解析与脱敏
    String cancelXml = "<xml>\n"
        + "  <ToUserName><![CDATA[gh_delivery_001]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[wx_team_openid]]></FromUserName>\n"
        + "  <CreateTime>1710004003</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[transport_cancel_order]]></Event>\n"
        + "  <shopid><![CDATA[shop_d_01]]></shopid>\n"
        + "  <shop_order_id><![CDATA[sord_cancel_01]]></shop_order_id>\n"
        + "  <shop_no><![CDATA[no_d_01]]></shop_no>\n"
        + "  <waybill_id><![CDATA[dwb_cancel_01]]></waybill_id>\n"
        + "  <delivery_sign><![CDATA[sign_secret_cancel_01]]></delivery_sign>\n"
        + "  <cancel_reason_id>6</cancel_reason_id>\n"
        + "  <cancel_reason><![CDATA[客户临时改变行程]]></cancel_reason>\n"
        + "</xml>";
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wxDelivery001");
    config.setToken("delivery_token");
    config.setAesKey("abcdefghijklmnopqrstuvwxyz0123456789ABCDEFG");
    String encPayload = new WxMaCryptUtils(config).encrypt("1234567890abcdef", cancelXml);
    String timestamp = "1710004003";
    String nonce = "nonce_delivery";
    String sig = SHA1.gen(config.getToken(), timestamp, nonce, encPayload);
    WxMaMessage cancelMsg = WxMaMessage.fromEncryptedXml(
        "<xml><Encrypt><![CDATA[" + encPayload + "]]></Encrypt></xml>", config, timestamp, nonce, sig);

    assertEquals(cancelMsg.getEvent(), WxMaConstants.EventType.TRANSPORT_CANCEL_ORDER);
    assertEquals(cancelMsg.getCancelReasonId(), Integer.valueOf(WxMaConstants.DeliveryCancelReasonId.OTHER));
    assertEquals(cancelMsg.getCancelReason(), "客户临时改变行程");
    String cancelStr = cancelMsg.toString();
    assertFalse(cancelStr.contains("<xml>"));
    assertFalse(cancelStr.contains("\"context\""));
    assertFalse(cancelStr.contains("sign_secret_cancel_01"));
    assertFalse(cancelStr.contains("sord_cancel_01"));
    assertFalse(cancelStr.contains("dwb_cancel_01"));
    assertFalse(cancelStr.contains("wx_team_openid"));

    WxMaDeliveryProviderEventResponse cancelResp = new WxMaDeliveryProviderEventResponse()
        .setToUserName(cancelMsg.getFromUser())
        .setFromUserName(cancelMsg.getToUser())
        .setCreateTime(1710004004L)
        .setEvent(WxMaConstants.EventType.TRANSPORT_CANCEL_ORDER)
        .setResultCode(0)
        .setResultMsg("ok")
        .setDeductFee(new BigDecimal("5.50"))
        .setDesc("骑手已接单扣除违约金");
    String cancelRespXml = cancelResp.toXml();
    String cancelRespJson = cancelResp.toJson();
    assertTrue(cancelRespXml.contains("<deduct_fee>5.50</deduct_fee>"));
    assertTrue(cancelRespXml.contains("<desc><![CDATA[骑手已接单扣除违约金]]></desc>"));
    assertTrue(cancelRespJson.contains("\"deduct_fee\":5.5"));

    // 3. 预取消订单操作 (transport_precancel_order)
    String precancelJson = "{\"ToUserName\":\"gh_delivery_001\",\"FromUserName\":\"wx_team_openid\","
        + "\"CreateTime\":1710004005,\"MsgType\":\"event\",\"Event\":\"transport_precancel_order\","
        + "\"shopid\":\"shop_d_01\",\"shop_order_id\":\"sord_pre_01\",\"shop_no\":\"no_d_01\","
        + "\"waybill_id\":\"dwb_pre_01\",\"delivery_sign\":\"sign_secret_pre_01\","
        + "\"cancel_reason_id\":2,\"cancel_reason\":\"价格不合适\"}";
    WxMaMessage precancelMsg = WxMaMessage.fromJson(precancelJson);
    assertEquals(precancelMsg.getEvent(), WxMaConstants.EventType.TRANSPORT_PRECANCEL_ORDER);
    assertEquals(precancelMsg.getCancelReasonId(), Integer.valueOf(WxMaConstants.DeliveryCancelReasonId.PRICE_UNSUITABLE));
    assertEquals(precancelMsg.getCancelReason(), "价格不合适");
    assertFalse(precancelMsg.toString().contains("sign_secret_pre_01"));

    // 4. 异常妥投商户收货确认 (transport_confirm_return_to_biz)
    String confirmJson = "{\"ToUserName\":\"gh_delivery_001\",\"FromUserName\":\"wx_team_openid\","
        + "\"CreateTime\":1710004006,\"MsgType\":\"event\",\"Event\":\"transport_confirm_return_to_biz\","
        + "\"shopid\":\"shop_d_01\",\"shop_order_id\":\"sord_ret_01\",\"shop_no\":\"no_d_01\","
        + "\"waybill_id\":\"dwb_ret_01\",\"delivery_sign\":\"sign_secret_ret_01\"}";
    WxMaMessage confirmMsg = WxMaMessage.fromJson(confirmJson);
    assertEquals(confirmMsg.getEvent(), WxMaConstants.EventType.TRANSPORT_CONFIRM_RETURN_TO_BIZ);
    assertFalse(confirmMsg.toString().contains("sign_secret_ret_01"));

    // 5. 查询订单状态 (transport_query_order_status)
    String queryXml = "<xml><ToUserName><![CDATA[gh_delivery_001]]></ToUserName>"
        + "<FromUserName><![CDATA[wx_team_openid]]></FromUserName><CreateTime>1710004007</CreateTime>"
        + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[transport_query_order_status]]></Event>"
        + "<shopid><![CDATA[shop_d_01]]></shopid><shop_order_id><![CDATA[sord_qry_01]]></shop_order_id>"
        + "<shop_no><![CDATA[no_d_01]]></shop_no><waybill_id><![CDATA[dwb_qry_01]]></waybill_id>"
        + "<delivery_sign><![CDATA[sign_secret_qry_01]]></delivery_sign></xml>";
    WxMaMessage queryMsg = WxMaMessage.fromXml(queryXml);
    assertEquals(queryMsg.getEvent(), WxMaConstants.EventType.TRANSPORT_QUERY_ORDER_STATUS);
    assertFalse(queryMsg.toString().contains("sign_secret_qry_01"));

    WxMaDeliveryProviderEventResponse queryResp = new WxMaDeliveryProviderEventResponse()
        .setToUserName(queryMsg.getFromUser())
        .setFromUserName(queryMsg.getToUser())
        .setCreateTime(1710004008L)
        .setEvent(WxMaConstants.EventType.TRANSPORT_QUERY_ORDER_STATUS)
        .setResultCode(0)
        .setResultMsg("ok")
        .setOrderStatus(WxMaConstants.DeliveryOrderStatus.DELIVERING)
        .setActionMsg("骑手正在配送中")
        .setWaybillId("dwb_qry_01");
    String queryRespXml = queryResp.toXml();
    String queryRespJson = queryResp.toJson();
    assertTrue(queryRespXml.contains("<order_status>301</order_status>"));
    assertTrue(queryRespXml.contains("<waybill_id><![CDATA[dwb_qry_01]]></waybill_id>"));
    assertTrue(queryRespJson.contains("\"order_status\":301"));

    // 验证 Router 路由命中
    WxMaMessageRouter router = new WxMaMessageRouter(null);
    AtomicReference<String> routed = new AtomicReference<>();
    router.rule().async(false).msgType("event").event(WxMaConstants.EventType.TRANSPORT_QUERY_ORDER_STATUS)
        .handler((m, ctx, svc, mgr) -> {
          routed.set(m.getDeliveryWaybillId());
          return null;
        }).end();
    router.route(queryMsg);
    assertEquals(routed.get(), "dwb_qry_01");
  }
}
