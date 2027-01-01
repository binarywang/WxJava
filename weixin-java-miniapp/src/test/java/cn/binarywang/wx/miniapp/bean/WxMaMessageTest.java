package cn.binarywang.wx.miniapp.bean;

import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayTeamInfo;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.util.crypt.WxMaCryptUtils;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.crypto.SHA1;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Test
public class WxMaMessageTest {

  public void testFromXml() {
    String xml = "<xml>\n" +
      "   <ToUserName><![CDATA[toUser]]></ToUserName>\n" +
      "   <FromUserName><![CDATA[fromUser]]></FromUserName>\n" +
      "   <CreateTime>1482048670</CreateTime>\n" +
      "   <MsgType><![CDATA[text]]></MsgType>\n" +
      "   <Content><![CDATA[this is a test]]></Content>\n" +
      "   <MsgId>1234567890123456</MsgId>\n" +
      "   <PicUrl><![CDATA[this is a url]]></PicUrl>\n" +
      "   <MediaId><![CDATA[media_id]]></MediaId>\n" +
      "   <Title><![CDATA[Title]]></Title>\n" +
      "   <AppId><![CDATA[AppId]]></AppId>\n" +
      "   <PagePath><![CDATA[PagePath]]></PagePath>\n" +
      "   <ThumbUrl><![CDATA[ThumbUrl]]></ThumbUrl>\n" +
      "   <ThumbMediaId><![CDATA[ThumbMediaId]]></ThumbMediaId>\n" +
      "   <Event><![CDATA[user_enter_tempsession]]></Event>\n" +
      "   <SessionFrom><![CDATA[sessionFrom]]></SessionFrom>\n" +
      "</xml>";
    WxMaMessage wxMessage = WxMaMessage.fromXml(xml);
    assertEquals(wxMessage.getToUser(), "toUser");
    assertEquals(wxMessage.getFromUser(), "fromUser");
    assertEquals(wxMessage.getCreateTime(), Integer.valueOf(1482048670));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.TEXT);
    assertEquals(wxMessage.getContent(), "this is a test");
    assertEquals(wxMessage.getMsgId(), Long.valueOf(1234567890123456L));
    assertEquals(wxMessage.getPicUrl(), "this is a url");
    assertEquals(wxMessage.getMediaId(), "media_id");
    assertEquals(wxMessage.getTitle(), "Title");
    assertEquals(wxMessage.getPagePath(), "PagePath");
    assertEquals(wxMessage.getThumbUrl(), "ThumbUrl");
    assertEquals(wxMessage.getThumbMediaId(), "ThumbMediaId");
    assertEquals(wxMessage.getAppId(), "AppId");
    assertEquals(wxMessage.getEvent(), "user_enter_tempsession");
    assertEquals(wxMessage.getSessionFrom(), "sessionFrom");
  }

  public void testSubscribeMsgPopupEvent() {
    // xml 格式
    String xml = "<xml>" +
      "<ToUserName><![CDATA[gh_123456789abc]]></ToUserName>\n" +
      "<FromUserName><![CDATA[otFpruAK8D-E6EfStSYonYSBZ8_4]]></FromUserName>\n" +
      "<CreateTime>1610969440</CreateTime>\n" +
      "<MsgType><![CDATA[event]]></MsgType>\n" +
      "<Event><![CDATA[subscribe_msg_popup_event]]></Event>\n" +
      "<SubscribeMsgPopupEvent>\n" +
      " <List>\n" +
      "   <TemplateId><![CDATA[VRR0UEO9VJOLs0MHlU0OilqX6MVFDwH3_3gz3Oc0NIc]]></TemplateId>\n" +
      "   <SubscribeStatusString><![CDATA[accept]]></SubscribeStatusString>\n" +
      "   <PopupScene>0</PopupScene>\n" +
      " </List>\n" +
      "</SubscribeMsgPopupEvent>" +
      "</xml>";

    WxMaMessage wxMessage = WxMaMessage.fromXml(xml);
    checkSubscribeMsgPopupEvent(wxMessage);

    // 订阅单个模板  json格式 (对象）
    String json = "{\n" +
      "  \"ToUserName\": \"gh_123456789abc\",\n" +
      "  \"FromUserName\": \"otFpruAK8D-E6EfStSYonYSBZ8_4\",\n" +
      "  \"CreateTime\": \"1610969440\",\n" +
      "  \"MsgType\": \"event\",\n" +
      "  \"Event\": \"subscribe_msg_popup_event\",\n" +
      "  \"List\": {\n" +
      "        \"TemplateId\": \"VRR0UEO9VJOLs0MHlU0OilqX6MVFDwH3_3gz3Oc0NIc\",\n" +
      "        \"SubscribeStatusString\": \"accept\",\n" +
      "        \"PopupScene\": \"0\"\n" +
      "    }\n" +
      " }";
    wxMessage = WxMaMessage.fromJson(json);
    checkSubscribeMsgPopupEvent(wxMessage);
    // 订阅多条模板的  json格式（数组）
    json = "{\n" +
      "  \"ToUserName\": \"gh_123456789abc\",\n" +
      "  \"FromUserName\": \"otFpruAK8D-E6EfStSYonYSBZ8_4\",\n" +
      "  \"CreateTime\": \"1610969440\",\n" +
      "  \"MsgType\": \"event\",\n" +
      "  \"Event\": \"subscribe_msg_popup_event\",\n" +
      "  \"List\": [{\n" +
      "        \"TemplateId\": \"VRR0UEO9VJOLs0MHlU0OilqX6MVFDwH3_3gz3Oc0NIc\",\n" +
      "        \"SubscribeStatusString\": \"accept\",\n" +
      "        \"PopupScene\": \"0\"\n" +
      "    }]\n" +
      " }";
    wxMessage = WxMaMessage.fromJson(json);
    checkSubscribeMsgPopupEvent(wxMessage);
  }

  private void checkSubscribeMsgPopupEvent(WxMaMessage wxMessage) {
    assertEquals(wxMessage.getToUser(), "gh_123456789abc");
    assertEquals(wxMessage.getFromUser(), "otFpruAK8D-E6EfStSYonYSBZ8_4");
    assertEquals(wxMessage.getCreateTime(), Integer.valueOf(1610969440));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getEvent(), "subscribe_msg_popup_event");
    assertEquals(wxMessage.getSubscribeMsgPopupEvent().getList().size(), 1);
    WxMaSubscribeMsgEvent.PopupEvent event = wxMessage.getSubscribeMsgPopupEvent().getList().get(0);
    assertEquals(event.getTemplateId(), "VRR0UEO9VJOLs0MHlU0OilqX6MVFDwH3_3gz3Oc0NIc");
    assertEquals(event.getSubscribeStatusString(), "accept");
    assertEquals(event.getPopupScene(), "0");
  }

  public void testSubscribeMsgChangeEvent() {
    // xml 格式
    String xml = "<xml>\n" +
      "    <ToUserName><![CDATA[gh_123456789abc]]></ToUserName>\n" +
      "    <FromUserName><![CDATA[o7esq5OI1Uej6Xixw1lA2H7XDVbc]]></FromUserName>\n" +
      "    <CreateTime>1610968440</CreateTime>\n" +
      "    <MsgType><![CDATA[event]]></MsgType>\n" +
      "    <Event><![CDATA[subscribe_msg_change_event]]></Event>\n" +
      "    <SubscribeMsgChangeEvent>\n" +
      "        <List>" +
      "             <TemplateId><![CDATA[BEwX0BOT3MqK3Uc5oTU3CGBqzjpndk2jzUf7VfExd8]]></TemplateId>\n" +
      "            <SubscribeStatusString><![CDATA[reject]]></SubscribeStatusString>\n" +
      "        </List>\n" +
      "    </SubscribeMsgChangeEvent>\n" +
      "</xml>";

    WxMaMessage wxMessage = WxMaMessage.fromXml(xml);
    checkSubscribeMsgChangeEvent(wxMessage);

    // json格式 (对象）
    String json = "{\n" +
      "      \"ToUserName\": \"gh_123456789abc\",\n" +
      "      \"FromUserName\": \"o7esq5OI1Uej6Xixw1lA2H7XDVbc\",\n" +
      "      \"CreateTime\": \"1610968440\",\n" +
      "      \"MsgType\": \"event\",\n" +
      "      \"Event\": \"subscribe_msg_change_event\",\n" +
      "      \"List\": {\n" +
      "                \"TemplateId\":\"BEwX0BOT3MqK3Uc5oTU3CGBqzjpndk2jzUf7VfExd8\",\n" +
      "                \"SubscribeStatusString\": \"reject\"\n" +
      "      }\n" +
      "}\n";
    wxMessage = WxMaMessage.fromJson(json);
    checkSubscribeMsgChangeEvent(wxMessage);
    // json格式（数组）
    json = "{\n" +
      "      \"ToUserName\": \"gh_123456789abc\",\n" +
      "      \"FromUserName\": \"o7esq5OI1Uej6Xixw1lA2H7XDVbc\",\n" +
      "      \"CreateTime\": \"1610968440\",\n" +
      "      \"MsgType\": \"event\",\n" +
      "      \"Event\": \"subscribe_msg_change_event\",\n" +
      "      \"List\": [  {\n" +
      "                \"TemplateId\":\"BEwX0BOT3MqK3Uc5oTU3CGBqzjpndk2jzUf7VfExd8\",\n" +
      "                \"SubscribeStatusString\": \"reject\"\n" +
      "      }]" +
      "}";
    wxMessage = WxMaMessage.fromJson(json);
    checkSubscribeMsgChangeEvent(wxMessage);
  }

  private void checkSubscribeMsgChangeEvent(WxMaMessage wxMessage) {
    assertEquals(wxMessage.getToUser(), "gh_123456789abc");
    assertEquals(wxMessage.getFromUser(), "o7esq5OI1Uej6Xixw1lA2H7XDVbc");
    assertEquals(wxMessage.getCreateTime(), Integer.valueOf(1610968440));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getEvent(), "subscribe_msg_change_event");
    assertEquals(wxMessage.getSubscribeMsgChangeEvent().getList().size(), 1);
    WxMaSubscribeMsgEvent.ChangeEvent event = wxMessage.getSubscribeMsgChangeEvent().getList().get(0);
    assertEquals(event.getTemplateId(), "BEwX0BOT3MqK3Uc5oTU3CGBqzjpndk2jzUf7VfExd8");
    assertEquals(event.getSubscribeStatusString(), "reject");
  }

  public void testSubscribeMsgSentEvent() {
    // xml 格式
    String xml = "<xml>\n" +
      "    <ToUserName><![CDATA[gh_123456789abc]]></ToUserName>\n" +
      "    <FromUserName><![CDATA[o7esq5PHRGBQYmeNyfG064wEFVpQ]]></FromUserName>\n" +
      "    <CreateTime>1620963428</CreateTime>\n" +
      "    <MsgType><![CDATA[event]]></MsgType>\n" +
      "    <Event><![CDATA[subscribe_msg_sent_event]]></Event>\n" +
      "    <SubscribeMsgSentEvent>\n" +
      "        <List>" +
      "             <TemplateId><![CDATA[BEwX0BO-T3MqK3Uc5oTU3CGBqzjpndk2jzUf7VfExd8]]></TemplateId>\n" +
      "            <MsgID>1864323726461255680</MsgID>\n" +
      "            <ErrorCode>0</ErrorCode>\n" +
      "            <ErrorStatus><![CDATA[success]]></ErrorStatus>\n" +
      "        </List>\n" +
      "    </SubscribeMsgSentEvent>\n" +
      "</xml>";

    WxMaMessage wxMessage = WxMaMessage.fromXml(xml);
    checkSubscribeMsgSentEvent(wxMessage);

    // json格式 (对象）
    String json = "{\n" +
      "    \"ToUserName\": \"gh_123456789abc\",\n" +
      "    \"FromUserName\": \"o7esq5PHRGBQYmeNyfG064wEFVpQ\",\n" +
      "    \"CreateTime\": \"1620963428\",\n" +
      "    \"MsgType\": \"event\",\n" +
      "    \"Event\": \"subscribe_msg_sent_event\",\n" +
      "    \"List\": {\n" +
      "        \"TemplateId\": \"BEwX0BO-T3MqK3Uc5oTU3CGBqzjpndk2jzUf7VfExd8\",\n" +
      "        \"MsgID\": \"1864323726461255680\",\n" +
      "        \"ErrorCode\": \"0\",\n" +
      "        \"ErrorStatus\": \"success\"\n" +
      "      }\n" +
      "}";
    wxMessage = WxMaMessage.fromJson(json);
    checkSubscribeMsgSentEvent(wxMessage);
  }

  private void checkSubscribeMsgSentEvent(WxMaMessage wxMessage) {
    assertEquals(wxMessage.getToUser(), "gh_123456789abc");
    assertEquals(wxMessage.getFromUser(), "o7esq5PHRGBQYmeNyfG064wEFVpQ");
    assertEquals(wxMessage.getCreateTime(), Integer.valueOf(1620963428));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getEvent(), "subscribe_msg_sent_event");
    assertNotNull(wxMessage.getSubscribeMsgSentEvent());
    WxMaSubscribeMsgEvent.SentEvent event = wxMessage.getSubscribeMsgSentEvent().getList();
    assertEquals(event.getTemplateId(), "BEwX0BO-T3MqK3Uc5oTU3CGBqzjpndk2jzUf7VfExd8");
    assertEquals(event.getMsgId(), "1864323726461255680");
    assertEquals(event.getErrorCode(), "0");
    assertEquals(event.getErrorStatus(), "success");
  }

  @Test
  public void testFromXmlForAllFieldsMap() {
    String xml = "<xml>\n" +
      "    <ToUserName><![CDATA[gh_3953b390c11d]]></ToUserName>\n" +
      "    <FromUserName><![CDATA[ofYMP5JFT4SD7EX1LQv3IWrciBSo]]></FromUserName>\n" +
      "    <CreateTime>1642658087</CreateTime>\n" +
      "    <MsgType><![CDATA[event]]></MsgType>\n" +
      "    <Event><![CDATA[add_express_path]]></Event>\n" +
      "    <DeliveryID><![CDATA[TEST]]></DeliveryID>\n" +
      "    <WayBillId><![CDATA[01234567894_waybill_id]]></WayBillId>\n" +
      "    <Version>16</Version>\n" +
      "    <Count>2</Count>\n" +
      "    <Actions>\n" +
      "        <ActionTime>1642605533</ActionTime>\n" +
      "        <ActionType>300001</ActionType>\n" +
      "        <ActionMsg><![CDATA[揽件阶段-揽件成功]]></ActionMsg>\n" +
      "        <Lat>0</Lat>\n" +
      "        <Lng>0</Lng>\n" +
      "    </Actions>\n" +
      "    <Actions>\n" +
      "        <ActionTime>1642605533</ActionTime>\n" +
      "        <ActionType>100001</ActionType>\n" +
      "        <ActionMsg><![CDATA[揽件阶段-揽件成功]]></ActionMsg>\n" +
      "        <Lat>0</Lat>\n" +
      "        <Lng>0</Lng>\n" +
      "    </Actions>\n" +
      "    <OrderId><![CDATA[01234567894]]></OrderId>\n" +
      "</xml>";

    WxMaMessage wxMessage = WxMaMessage.fromXml(xml);
    Map<String, Object> allFieldsMap = wxMessage.getAllFieldsMap();
    assertThat(allFieldsMap).isNotEmpty()
      .containsEntry("ToUserName", "gh_3953b390c11d")
      .containsEntry("FromUserName", "ofYMP5JFT4SD7EX1LQv3IWrciBSo")
      .containsEntry("CreateTime", "1642658087")
      .containsEntry("MsgType", "event")
      .containsEntry("Event", "add_express_path")
      .containsEntry("DeliveryID", "TEST")
      .containsEntry("WayBillId", "01234567894_waybill_id")
      .containsEntry("Version", "16")
      .containsEntry("Count", "2")
      .containsEntry("OrderId", "01234567894");

    List<Map<String, Object>> actions = (List<Map<String, Object>>) allFieldsMap.get("Actions");
    assertThat(actions).isNotEmpty().hasSize(2);

    assertThat(actions.get(0))
      .containsEntry("ActionTime", "1642605533")
      .containsEntry("ActionType", "300001")
      .containsEntry("ActionMsg", "揽件阶段-揽件成功")
      .containsEntry("Lat", "0")
      .containsEntry("Lng", "0");

    assertThat(actions.get(1))
      .containsEntry("ActionTime", "1642605533")
      .containsEntry("ActionType", "100001")
      .containsEntry("ActionMsg", "揽件阶段-揽件成功")
      .containsEntry("Lat", "0")
      .containsEntry("Lng", "0");
  }

  /**
   * 虚拟支付退款推送事件 xpay_refund_notify 测试用例（XML格式，含TeamInfo）
   */
  @Test
  public void testXPayRefundNotifyFromXml() {
    String xml = "<xml>\n" +
      "  <ToUserName><![CDATA[gh_abcdefg]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[oABCDEFG]]></FromUserName>\n" +
      "  <CreateTime>1700000000</CreateTime>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[xpay_refund_notify]]></Event>\n" +
      "  <OpenId><![CDATA[oABCDEFG]]></OpenId>\n" +
      "  <WxRefundId><![CDATA[wx_refund_123]]></WxRefundId>\n" +
      "  <MchRefundId><![CDATA[mch_refund_456]]></MchRefundId>\n" +
      "  <WxOrderId><![CDATA[wx_order_789]]></WxOrderId>\n" +
      "  <MchOrderId><![CDATA[mch_order_101]]></MchOrderId>\n" +
      "  <RefundFee>100</RefundFee>\n" +
      "  <RetCode>0</RetCode>\n" +
      "  <RetMsg><![CDATA[success]]></RetMsg>\n" +
      "  <RefundStartTimestamp>1700000000</RefundStartTimestamp>\n" +
      "  <RefundSuccTimestamp>1700000010</RefundSuccTimestamp>\n" +
      "  <WxpayRefundTransactionId><![CDATA[wxpay_refund_tx_202]]></WxpayRefundTransactionId>\n" +
      "  <RetryTimes>0</RetryTimes>\n" +
      "  <TeamInfo>\n" +
      "    <ActivityId><![CDATA[act_001]]></ActivityId>\n" +
      "    <TeamId><![CDATA[team_002]]></TeamId>\n" +
      "    <TeamType>1</TeamType>\n" +
      "    <TeamAction>0</TeamAction>\n" +
      "  </TeamInfo>\n" +
      "</xml>";

    WxMaMessage msg = WxMaMessage.fromXml(xml);
    checkXPayRefundNotifyMessage(msg);
  }

  /**
   * 虚拟支付退款推送事件 xpay_refund_notify 测试用例（JSON格式，含TeamInfo）
   */
  @Test
  public void testXPayRefundNotifyFromJson() {
    String json = "{\n" +
      "  \"ToUserName\": \"gh_abcdefg\",\n" +
      "  \"FromUserName\": \"oABCDEFG\",\n" +
      "  \"CreateTime\": 1700000000,\n" +
      "  \"MsgType\": \"event\",\n" +
      "  \"Event\": \"xpay_refund_notify\",\n" +
      "  \"OpenId\": \"oABCDEFG\",\n" +
      "  \"WxRefundId\": \"wx_refund_123\",\n" +
      "  \"MchRefundId\": \"mch_refund_456\",\n" +
      "  \"WxOrderId\": \"wx_order_789\",\n" +
      "  \"MchOrderId\": \"mch_order_101\",\n" +
      "  \"RefundFee\": 100,\n" +
      "  \"RetCode\": 0,\n" +
      "  \"RetMsg\": \"success\",\n" +
      "  \"RefundStartTimestamp\": 1700000000,\n" +
      "  \"RefundSuccTimestamp\": 1700000010,\n" +
      "  \"WxpayRefundTransactionId\": \"wxpay_refund_tx_202\",\n" +
      "  \"RetryTimes\": 0,\n" +
      "  \"TeamInfo\": {\n" +
      "    \"ActivityId\": \"act_001\",\n" +
      "    \"TeamId\": \"team_002\",\n" +
      "    \"TeamType\": 1,\n" +
      "    \"TeamAction\": 0\n" +
      "  }\n" +
      "}";

    WxMaMessage msg = WxMaMessage.fromJson(json);
    checkXPayRefundNotifyMessage(msg);
  }

  private void checkXPayRefundNotifyMessage(WxMaMessage msg) {
    assertEquals(msg.getToUser(), "gh_abcdefg");
    assertEquals(msg.getFromUser(), "oABCDEFG");
    assertEquals(msg.getCreateTime(), Integer.valueOf(1700000000));
    assertEquals(msg.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(msg.getEvent(), "xpay_refund_notify");
    assertEquals(msg.getWxRefundId(), "wx_refund_123");
    assertEquals(msg.getMchRefundId(), "mch_refund_456");
    assertEquals(msg.getWxOrderId(), "wx_order_789");
    assertEquals(msg.getMchOrderId(), "mch_order_101");
    assertEquals(msg.getRefundFee(), Integer.valueOf(100));
    assertEquals(msg.getRetCode(), Integer.valueOf(0));
    assertEquals(msg.getRetMsg(), "success");
    assertEquals(msg.getRefundStartTimestamp(), Long.valueOf(1700000000L));
    assertEquals(msg.getRefundSuccTimestamp(), Long.valueOf(1700000010L));
    assertEquals(msg.getWxpayRefundTransactionId(), "wxpay_refund_tx_202");
    assertEquals(msg.getRetryTimes(), Integer.valueOf(0));
    WxMaXPayTeamInfo teamInfo = msg.getTeamInfo();
    assertNotNull(teamInfo);
    assertEquals(teamInfo.getActivityId(), "act_001");
    assertEquals(teamInfo.getTeamId(), "team_002");
    assertEquals(teamInfo.getTeamType(), Integer.valueOf(1));
    assertEquals(teamInfo.getTeamAction(), Integer.valueOf(0));
  }

  /**
   * 个人主体虚拟支付发货通知事件 xpay_goods_deliver_notify 测试用例（XML格式）。
   */
  @Test
  public void testXPayGoodsDeliverNotifyFromXml() {
    String xml = "<xml>\n" +
      "  <ToUserName><![CDATA[gh_abcdefg]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[oABCDEFG]]></FromUserName>\n" +
      "  <CreateTime>1700000000</CreateTime>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[xpay_goods_deliver_notify]]></Event>\n" +
      "  <OpenId><![CDATA[oABCDEFG]]></OpenId>\n" +
      "  <OutTradeNo><![CDATA[order12345]]></OutTradeNo>\n" +
      "  <WeChatPayInfo>\n" +
      "    <MchOrderNo><![CDATA[wx_order_123]]></MchOrderNo>\n" +
      "  </WeChatPayInfo>\n" +
      "  <GoodsInfo>\n" +
      "    <ProductId><![CDATA[product_001]]></ProductId>\n" +
      "    <Quantity>2</Quantity>\n" +
      "  </GoodsInfo>\n" +
      "  <RetryTimes>0</RetryTimes>\n" +
      "</xml>";

    WxMaMessage msg = WxMaMessage.fromXml(xml);

    checkXPayGoodsDeliverNotifyMessage(msg);
  }

  /**
   * 个人主体虚拟支付发货通知事件 xpay_goods_deliver_notify 测试用例（JSON格式）。
   */
  @Test
  public void testXPayGoodsDeliverNotifyFromJson() {
    String json = "{\n" +
      "  \"ToUserName\": \"gh_abcdefg\",\n" +
      "  \"FromUserName\": \"oABCDEFG\",\n" +
      "  \"CreateTime\": 1700000000,\n" +
      "  \"MsgType\": \"event\",\n" +
      "  \"Event\": \"xpay_goods_deliver_notify\",\n" +
      "  \"OpenId\": \"oABCDEFG\",\n" +
      "  \"OutTradeNo\": \"order12345\",\n" +
      "  \"WeChatPayInfo\": {\n" +
      "    \"MchOrderNo\": \"wx_order_123\"\n" +
      "  },\n" +
      "  \"GoodsInfo\": {\n" +
      "    \"ProductId\": \"product_001\",\n" +
      "    \"Quantity\": 2\n" +
      "  },\n" +
      "  \"RetryTimes\": 0\n" +
      "}";

    WxMaMessage msg = WxMaMessage.fromJson(json);
    checkXPayGoodsDeliverNotifyMessage(msg);
  }

  private void checkXPayGoodsDeliverNotifyMessage(WxMaMessage msg) {
    assertEquals(msg.getToUser(), "gh_abcdefg");
    assertEquals(msg.getFromUser(), "oABCDEFG");
    assertEquals(msg.getCreateTime(), Integer.valueOf(1700000000));
    assertEquals(msg.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(msg.getEvent(), WxMaConstants.XPayNotifyEvent.GOODS_DELIVER);
    assertEquals(msg.getOpenId(), "oABCDEFG");
    assertEquals(msg.getOutTradeNo(), "order12345");
    assertNotNull(msg.getWeChatPayInfo());
    assertEquals(msg.getWeChatPayInfo().getMchOrderNo(), "wx_order_123");
    assertNotNull(msg.getGoodsInfo());
    assertEquals(msg.getGoodsInfo().getProductId(), "product_001");
    assertEquals(msg.getGoodsInfo().getQuantity(), Integer.valueOf(2));
    assertEquals(msg.getRetryTimes(), Integer.valueOf(0));
  }

  /**
   * 虚拟支付投诉推送事件 xpay_complaint_notify 测试用例（XML格式）
   */
  @Test
  public void testXPayComplaintNotifyFromXml() {
    String xml = "<xml>\n" +
      "  <ToUserName><![CDATA[gh_abcdefg]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[official_openid]]></FromUserName>\n" +
      "  <CreateTime>1700000100</CreateTime>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[xpay_complaint_notify]]></Event>\n" +
      "  <OpenId><![CDATA[user_openid_abc]]></OpenId>\n" +
      "  <WxOrderId><![CDATA[wx_order_cmp_001]]></WxOrderId>\n" +
      "  <MchOrderId><![CDATA[mch_order_cmp_002]]></MchOrderId>\n" +
      "  <TransactionId><![CDATA[transaction_cmp_003]]></TransactionId>\n" +
      "  <ComplaintId><![CDATA[complaint_004]]></ComplaintId>\n" +
      "  <ComplaintDetail><![CDATA[商品未收到]]></ComplaintDetail>\n" +
      "  <ComplaintTime>1700000050</ComplaintTime>\n" +
      "  <RetryTimes>0</RetryTimes>\n" +
      "  <RequestId><![CDATA[req_005]]></RequestId>\n" +
      "</xml>";

    WxMaMessage msg = WxMaMessage.fromXml(xml);
    checkXPayComplaintNotifyMessage(msg);
  }

  /**
   * 虚拟支付投诉推送事件 xpay_complaint_notify 测试用例（JSON格式）
   */
  @Test
  public void testXPayComplaintNotifyFromJson() {
    String json = "{\n" +
      "  \"ToUserName\": \"gh_abcdefg\",\n" +
      "  \"FromUserName\": \"official_openid\",\n" +
      "  \"CreateTime\": 1700000100,\n" +
      "  \"MsgType\": \"event\",\n" +
      "  \"Event\": \"xpay_complaint_notify\",\n" +
      "  \"OpenId\": \"user_openid_abc\",\n" +
      "  \"WxOrderId\": \"wx_order_cmp_001\",\n" +
      "  \"MchOrderId\": \"mch_order_cmp_002\",\n" +
      "  \"TransactionId\": \"transaction_cmp_003\",\n" +
      "  \"ComplaintId\": \"complaint_004\",\n" +
      "  \"ComplaintDetail\": \"商品未收到\",\n" +
      "  \"ComplaintTime\": 1700000050,\n" +
      "  \"RetryTimes\": 0,\n" +
      "  \"RequestId\": \"req_005\"\n" +
      "}";

    WxMaMessage msg = WxMaMessage.fromJson(json);
    checkXPayComplaintNotifyMessage(msg);
  }

  private void checkXPayComplaintNotifyMessage(WxMaMessage msg) {
    assertEquals(msg.getToUser(), "gh_abcdefg");
    assertEquals(msg.getFromUser(), "official_openid");
    assertEquals(msg.getCreateTime(), Integer.valueOf(1700000100));
    assertEquals(msg.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(msg.getEvent(), "xpay_complaint_notify");
    assertEquals(msg.getOpenId(), "user_openid_abc");
    assertEquals(msg.getWxOrderId(), "wx_order_cmp_001");
    assertEquals(msg.getMchOrderId(), "mch_order_cmp_002");
    assertEquals(msg.getComplaintTransactionId(), "transaction_cmp_003");
    assertEquals(msg.getComplaintId(), "complaint_004");
    assertEquals(msg.getComplaintDetail(), "商品未收到");
    assertEquals(msg.getComplaintTime(), Long.valueOf(1700000050L));
    assertEquals(msg.getRetryTimes(), Integer.valueOf(0));
    assertEquals(msg.getRequestId(), "req_005");
  }

  @Test
  public void testFromEncryptedJsonWithSignature() {
    WxMaDefaultConfigImpl config = buildMessagePushConfig();
    String plainJson = "{\"ToUserName\":\"gh_123456789abc\",\"FromUserName\":\"fromUser\",\"CreateTime\":1710000000,"
      + "\"MsgType\":\"event\",\"Event\":\"subscribe_msg_popup_event\"}";
    String encrypt = new WxMaCryptUtils(config).encrypt("1234567890abcdef", plainJson);
    String timestamp = "1710000000";
    String nonce = "nonce123";
    String msgSignature = SHA1.gen(config.getToken(), timestamp, nonce, encrypt);
    String encryptedJson = "{\"Encrypt\":\"" + encrypt + "\"}";

    WxMaMessage wxMessage = WxMaMessage.fromEncryptedJson(new ByteArrayInputStream(
      encryptedJson.getBytes(StandardCharsets.UTF_8)), config, timestamp, nonce, msgSignature);

    assertEquals(wxMessage.getToUser(), "gh_123456789abc");
    assertEquals(wxMessage.getFromUser(), "fromUser");
    assertEquals(wxMessage.getCreateTime(), Integer.valueOf(1710000000));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getEvent(), "subscribe_msg_popup_event");
  }

  @Test
  public void testFromEncryptedJsonWithSignatureInvalidMsgSignature() {
    WxMaDefaultConfigImpl config = buildMessagePushConfig();
    String plainJson = "{\"ToUserName\":\"gh_123456789abc\",\"FromUserName\":\"fromUser\"}";
    String encrypt = new WxMaCryptUtils(config).encrypt("1234567890abcdef", plainJson);
    String encryptedJson = "{\"Encrypt\":\"" + encrypt + "\"}";

    assertThatThrownBy(() -> WxMaMessage.fromEncryptedJson(encryptedJson, config,
      "1710000000", "nonce123", "invalidSignature"))
      .isInstanceOf(WxRuntimeException.class)
      .hasMessageContaining("加密消息签名校验失败");
  }

  private WxMaDefaultConfigImpl buildMessagePushConfig() {
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wx1234567890abcdef");
    config.setToken("testToken");
    config.setAesKey("abcdefghijklmnopqrstuvwxyz0123456789ABCDEFG");
    return config;
  }

  /**
   * 虚拟支付 iOS 退款查询通知事件 xpay_subscribe_ios_refund_query_notify 测试用例（XML格式）
   */
  @Test
  public void testXPaySubscribeIosRefundQueryNotifyFromXml() {
    String xml = "<xml>\n" +
      "  <ToUserName><![CDATA[gh_abcdefg]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[oABCDEFG]]></FromUserName>\n" +
      "  <CreateTime>1700001000</CreateTime>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[xpay_subscribe_ios_refund_query_notify]]></Event>\n" +
      "  <refund_time><![CDATA[1700000900]]></refund_time>\n" +
      "  <order_time><![CDATA[1699990000]]></order_time>\n" +
      "  <channel_bill><![CDATA[apple_bill_001]]></channel_bill>\n" +
      "  <bundleid><![CDATA[com.example.app]]></bundleid>\n" +
      "  <product_id><![CDATA[product_xyz]]></product_id>\n" +
      "  <p_count><![CDATA[1]]></p_count>\n" +
      "  <refund_request_reason><![CDATA[不喜欢]]></refund_request_reason>\n" +
      "  <provide_status><![CDATA[1]]></provide_status>\n" +
      "</xml>";

    WxMaMessage msg = WxMaMessage.fromXml(xml);
    checkXPaySubscribeIosRefundQueryNotifyMessage(msg);
  }

  /**
   * 虚拟支付 iOS 退款查询通知事件 xpay_subscribe_ios_refund_query_notify 测试用例（JSON格式）
   */
  @Test
  public void testXPaySubscribeIosRefundQueryNotifyFromJson() {
    String json = "{\n" +
      "  \"ToUserName\": \"gh_abcdefg\",\n" +
      "  \"FromUserName\": \"oABCDEFG\",\n" +
      "  \"CreateTime\": 1700001000,\n" +
      "  \"MsgType\": \"event\",\n" +
      "  \"Event\": \"xpay_subscribe_ios_refund_query_notify\",\n" +
      "  \"refund_time\": \"1700000900\",\n" +
      "  \"order_time\": \"1699990000\",\n" +
      "  \"channel_bill\": \"apple_bill_001\",\n" +
      "  \"bundleid\": \"com.example.app\",\n" +
      "  \"product_id\": \"product_xyz\",\n" +
      "  \"p_count\": \"1\",\n" +
      "  \"refund_request_reason\": \"不喜欢\",\n" +
      "  \"provide_status\": \"1\"\n" +
      "}";

    WxMaMessage msg = WxMaMessage.fromJson(json);
    checkXPaySubscribeIosRefundQueryNotifyMessage(msg);
  }

  private void checkXPaySubscribeIosRefundQueryNotifyMessage(WxMaMessage msg) {
    assertEquals(msg.getToUser(), "gh_abcdefg");
    assertEquals(msg.getFromUser(), "oABCDEFG");
    assertEquals(msg.getCreateTime(), Integer.valueOf(1700001000));
    assertEquals(msg.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(msg.getEvent(), WxMaConstants.XPayNotifyEvent.IOS_REFUND_QUERY);
    assertEquals(msg.getRefundTime(), "1700000900");
    assertEquals(msg.getOrderTime(), "1699990000");
    assertEquals(msg.getChannelBill(), "apple_bill_001");
    assertEquals(msg.getBundleid(), "com.example.app");
    assertEquals(msg.getXpayProductId(), "product_xyz");
    assertEquals(msg.getPCount(), "1");
    assertEquals(msg.getRefundRequestReason(), "不喜欢");
    assertEquals(msg.getProvideStatus(), "1");
  }

  @Test
  public void testUserAuthorizationRevokeEvents() {
    String xml = "<xml>\n" +
      "  <ToUserName><![CDATA[gh_870882ca4b1]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[owAqB1v0ahK_Xlc7GshIDdf2yf7E]]></FromUserName>\n" +
      "  <CreateTime>1626857200</CreateTime>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[user_authorization_revoke]]></Event>\n" +
      "  <OpenID><![CDATA[owAqB1nqaOYYWl0Ng484G2z5NIwU]]></OpenID>\n" +
      "  <AppID><![CDATA[wx13974bf780d3dc89]]></AppID>\n" +
      "  <RevokeInfo><![CDATA[1]]></RevokeInfo>\n" +
      "  <PluginID><![CDATA[wx13974bf780d3dc89]]></PluginID>\n" +
      "  <OpenPID><![CDATA[G7esq5NVzP76HIHoB95t4CVBP6to]]></OpenPID>\n" +
      "</xml>";

    WxMaMessage xmlMsg = WxMaMessage.fromXml(xml);
    assertEquals(xmlMsg.getEvent(), WxConsts.EventType.USER_AUTHORIZATION_REVOKE);
    assertEquals(xmlMsg.getEvent(), WxMaConstants.EventType.USER_AUTHORIZATION_REVOKE);
    assertEquals(xmlMsg.getOpenId(), "owAqB1nqaOYYWl0Ng484G2z5NIwU");
    assertEquals(xmlMsg.getAppID(), "wx13974bf780d3dc89");
    assertEquals(xmlMsg.getRevokeInfo(), "1");
    assertEquals(xmlMsg.getPluginId(), "wx13974bf780d3dc89");
    assertEquals(xmlMsg.getOpenPid(), "G7esq5NVzP76HIHoB95t4CVBP6to");

    String json = "{\"ToUserName\":\"gh_870882ca4b1\",\"FromUserName\":\"fromUser\","
      + "\"CreateTime\":1627359464,\"MsgType\":\"event\",\"Event\":\"user_authorization_cancellation\","
      + "\"OpenID\":\"u-open-1\",\"AppID\":\"wx13974bf780d3dc89\",\"RevokeInfo\":\"6\"}";
    WxMaMessage jsonMsg = WxMaMessage.fromJson(json);
    assertEquals(jsonMsg.getEvent(), WxMaConstants.EventType.USER_AUTHORIZATION_CANCELLATION);
    assertEquals(jsonMsg.getOpenId(), "u-open-1");
    assertEquals(jsonMsg.getRevokeInfo(), "6");
    assertEquals(WxMaConstants.EventType.USER_INFO_MODIFIED, "user_info_modified");
  }

  @Test
  public void testWxaPunishEventFromJson() {
    String jsonWarn = "{\n" +
      "  \"ToUserName\": \"gh_1d6c1222test\",\n" +
      "  \"FromUserName\": \"oyeHc4i5LqBbWLVTfnhf-3TZ4BNk\",\n" +
      "  \"CreateTime\": 1699803867,\n" +
      "  \"MsgType\": \"event\",\n" +
      "  \"Event\": \"wxa_punish_event\",\n" +
      "  \"punish_id\": \"649557\",\n" +
      "  \"appid\": \"wx54a8eaa26606test\",\n" +
      "  \"punish_time\": 1699803865,\n" +
      "  \"illegal_reason\": \"存在诱导分享行为\",\n" +
      "  \"illegal_content\": [\"违规内容测试\"],\n" +
      "  \"detail\": \"{\\\"warned_type\\\":2,\\\"rectify_deadline\\\":1699796571,"
      + "\\\"warned_function_names\\\":[\\\"分享朋友圈\\\"],\\\"warned_ban_days\\\":[1]}\",\n" +
      "  \"rule_url\": \"https://developers.weixin.qq.com/miniprogram/product/index.html\",\n" +
      "  \"rule_name\": \"《微信小程序平台运营规范》\",\n" +
      "  \"adjust_guide_url\": \"https://mp.weixin.qq.com/s/test\",\n" +
      "  \"event_type\": 1\n" +
      "}";

    WxMaMessage msg = WxMaMessage.fromJson(jsonWarn);
    assertEquals(msg.getEvent(), WxMaConstants.EventType.WXA_PUNISH_EVENT);
    assertEquals(msg.getEventType(), Integer.valueOf(1));
    assertEquals(msg.getPunishId(), "649557");
    assertEquals(msg.getAppid(), "wx54a8eaa26606test");
    assertEquals(msg.getPunishTime(), Long.valueOf(1699803865L));
    assertEquals(msg.getIllegalReason(), "存在诱导分享行为");
    assertEquals(msg.getIllegalContent(), Collections.singletonList("违规内容测试"));
    assertNull(msg.getDetail());
    assertNotNull(msg.getPunishDetail());
    assertEquals(msg.getPunishDetail().getWarnedType(), Integer.valueOf(2));
    assertEquals(msg.getPunishDetail().getWarnedFunctionNames(), Collections.singletonList("分享朋友圈"));
    assertEquals(msg.getPunishDetail().getWarnedBanDays(), Collections.singletonList(1));
    assertFalse(msg.getPunishDetail().toString().contains("分享朋友圈"));

    String jsonBan = "{\"MsgType\":\"event\",\"Event\":\"wxa_punish_event\",\"event_type\":4,"
      + "\"punish_id\":\"649558\",\"detail\":\"{\\\"banned_days\\\":7}\"}";
    WxMaMessage banMsg = WxMaMessage.fromJson(jsonBan);
    assertEquals(banMsg.getPunishDetail().getBannedDays(), Arrays.asList(7));

    String jsonPath = "{\"MsgType\":\"event\",\"Event\":\"wxa_punish_event\",\"event_type\":5,"
      + "\"detail\":\"{\\\"path\\\":\\\"pages/illegal/index\\\"}\"}";
    WxMaMessage pathMsg = WxMaMessage.fromJson(jsonPath);
    assertEquals(pathMsg.getPunishDetail().getPath(), "pages/illegal/index");
  }

  @Test
  public void testWxaCommentBadScoreEvent() {
    String json = "{\n" +
      "  \"ToUserName\": \"gh_abcdefg\",\n" +
      "  \"FromUserName\": \"oABCD\",\n" +
      "  \"CreateTime\": 1704038400,\n" +
      "  \"MsgType\": \"event\",\n" +
      "  \"Event\": \"wxa_comment_bad_score\",\n" +
      "  \"result\": {\"comment_id\": \"2272502024443330610\"}\n" +
      "}";
    WxMaMessage jsonMsg = WxMaMessage.fromJson(json);
    assertEquals(jsonMsg.getEvent(), WxMaConstants.EventType.WXA_COMMENT_BAD_SCORE);
    assertNotNull(jsonMsg.getResult());
    assertEquals(jsonMsg.getResult().getCommentId(), "2272502024443330610");

    String xml = "<xml>\n" +
      "  <ToUserName><![CDATA[gh_abcdefg]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[oABCD]]></FromUserName>\n" +
      "  <CreateTime>1704038400</CreateTime>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[wxa_comment_bad_score]]></Event>\n" +
      "  <result><comment_id>2272502024443330610</comment_id></result>\n" +
      "</xml>";
    WxMaMessage xmlMsg = WxMaMessage.fromXml(xml);
    assertEquals(xmlMsg.getEvent(), WxMaConstants.EventType.WXA_COMMENT_BAD_SCORE);
    assertNotNull(xmlMsg.getResult());
    assertEquals(xmlMsg.getResult().getCommentId(), "2272502024443330610");
  }

  @Test
  public void testWxaPunishEventFromXmlAndMediaCheckAsyncRegression() {
    String detailJson = "{\"warned_type\":2,\"rectify_deadline\":1699796571,"
      + "\"warned_function_names\":[\"分享朋友圈\"],\"warned_ban_days\":[1]}";
    String xml = "<xml>\n" +
      "  <ToUserName><![CDATA[gh_1d6c1222test]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[oyeHc4i5LqBbWLVTfnhf-3TZ4BNk]]></FromUserName>\n" +
      "  <CreateTime>1699803867</CreateTime>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[wxa_punish_event]]></Event>\n" +
      "  <punish_id><![CDATA[649557]]></punish_id>\n" +
      "  <appid><![CDATA[wx54a8eaa26606test]]></appid>\n" +
      "  <punish_time>1699803865</punish_time>\n" +
      "  <illegal_reason><![CDATA[存在诱导分享行为]]></illegal_reason>\n" +
      "  <illegal_content><![CDATA[违规内容1]]></illegal_content>\n" +
      "  <illegal_content><![CDATA[违规内容2]]></illegal_content>\n" +
      "  <detail><![CDATA[" + detailJson + "]]></detail>\n" +
      "  <rule_url><![CDATA[https://developers.weixin.qq.com/miniprogram/product/index.html]]></rule_url>\n" +
      "  <rule_name><![CDATA[《微信小程序平台运营规范》]]></rule_name>\n" +
      "  <adjust_guide_url><![CDATA[https://mp.weixin.qq.com/s/test]]></adjust_guide_url>\n" +
      "  <event_type>1</event_type>\n" +
      "</xml>";

    WxMaMessage msg = WxMaMessage.fromXml(xml);
    assertEquals(msg.getEvent(), WxMaConstants.EventType.WXA_PUNISH_EVENT);
    assertEquals(msg.getEventType(), Integer.valueOf(1));
    assertEquals(msg.getPunishId(), "649557");
    assertEquals(msg.getAppid(), "wx54a8eaa26606test");
    assertEquals(msg.getPunishTime(), Long.valueOf(1699803865L));
    assertEquals(msg.getIllegalReason(), "存在诱导分享行为");
    assertEquals(msg.getIllegalContent(), Arrays.asList("违规内容1", "违规内容2"));
    assertNull(msg.getDetail());
    assertEquals(msg.getPunishDetailJson(), detailJson);
    assertNotNull(msg.getPunishDetail());
    assertEquals(msg.getPunishDetail().getWarnedType(), Integer.valueOf(2));
    assertEquals(msg.getPunishDetail().getWarnedFunctionNames(), Collections.singletonList("分享朋友圈"));
    assertEquals(msg.getPunishDetail().getWarnedBanDays(), Collections.singletonList(1));
    assertEquals(msg.getAllFieldsMap().get("detail"), detailJson);

    // 验证加密 XML 推送走 fromEncryptedXml -> fromXml 行为一致
    WxMaDefaultConfigImpl config = buildMessagePushConfig();
    String encrypt = new WxMaCryptUtils(config).encrypt("1234567890abcdef", xml);
    String timestamp = "1699803867";
    String nonce = "nonce123";
    String msgSignature = SHA1.gen(config.getToken(), timestamp, nonce, encrypt);
    String encryptedXml = "<xml><Encrypt><![CDATA[" + encrypt + "]]></Encrypt></xml>";
    WxMaMessage encryptedMsg = WxMaMessage.fromEncryptedXml(
      encryptedXml, config, timestamp, nonce, msgSignature);
    assertEquals(encryptedMsg.getIllegalContent(), Arrays.asList("违规内容1", "违规内容2"));
    assertNull(encryptedMsg.getDetail());
    assertEquals(encryptedMsg.getPunishDetailJson(), detailJson);
    assertNotNull(encryptedMsg.getPunishDetail());
    assertEquals(encryptedMsg.getPunishDetail().getWarnedType(), Integer.valueOf(2));

    // 回归校验：wxa_media_check 嵌套 <detail> 子元素结构 XML 不受影响
    String mediaCheckXml = "<xml>\n" +
      "  <ToUserName><![CDATA[gh_123456]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[oABCD]]></FromUserName>\n" +
      "  <CreateTime>1631100000</CreateTime>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[wxa_media_check]]></Event>\n" +
      "  <appid><![CDATA[wx123456]]></appid>\n" +
      "  <trace_id><![CDATA[trace_001]]></trace_id>\n" +
      "  <result>\n" +
      "    <suggest><![CDATA[risky]]></suggest>\n" +
      "    <label><![CDATA[20001]]></label>\n" +
      "  </result>\n" +
      "  <detail>\n" +
      "    <strategy><![CDATA[content_model]]></strategy>\n" +
      "    <errcode>0</errcode>\n" +
      "    <suggest><![CDATA[risky]]></suggest>\n" +
      "    <label>20006</label>\n" +
      "    <prob>90</prob>\n" +
      "  </detail>\n" +
      "</xml>";
    WxMaMessage mediaCheckMsg = WxMaMessage.fromXml(mediaCheckXml);
    assertEquals(mediaCheckMsg.getEvent(), "wxa_media_check");
    assertNull(mediaCheckMsg.getPunishDetailJson());
    assertNull(mediaCheckMsg.getPunishDetail());
    assertNotNull(mediaCheckMsg.getResult());
    assertEquals(mediaCheckMsg.getResult().getSuggest(), "risky");
    assertNotNull(mediaCheckMsg.getDetail());
    assertEquals(mediaCheckMsg.getDetail().size(), 1);
    assertEquals(mediaCheckMsg.getDetail().get(0).getStrategy(), "content_model");
    assertEquals(mediaCheckMsg.getDetail().get(0).getErrcode(), Integer.valueOf(0));
    assertEquals(mediaCheckMsg.getDetail().get(0).getSuggest(), "risky");
    assertEquals(mediaCheckMsg.getDetail().get(0).getLabel(), "20006");
    assertEquals(mediaCheckMsg.getDetail().get(0).getProb(), Integer.valueOf(90));
  }
}
