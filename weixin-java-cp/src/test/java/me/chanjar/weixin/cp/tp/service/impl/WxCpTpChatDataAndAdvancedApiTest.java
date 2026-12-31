package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpChatDataService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpChatDataServiceImpl;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataCorpAuthInfoResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpDocDataAuthInfoResult;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import me.chanjar.weixin.cp.bean.order.WxCpTpAdvancedApiCorpBuyInfoResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpAdvancedApiCreateOrderRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpAdvancedApiCreateOrderResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpAdvancedApiListOrderRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpAdvancedApiListOrderResult;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.constant.WxCpTpConsts;
import me.chanjar.weixin.cp.tp.service.WxCpTpOrderService;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ChatData.DOCDATA_GET_AUTH_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ChatData.GET_CORP_AUTH_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.ADVANCED_API_CREATE_ORDER;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.ADVANCED_API_GET_CORP_BUY_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.ADVANCED_API_LIST_ORDER;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 数据与智能专区授权信息、高级接口订单与回调事件单元测试.
 */
public class WxCpTpChatDataAndAdvancedApiTest {

  private WxCpService cpService;
  private WxCpDefaultConfigImpl cpConfig;
  private WxCpChatDataService chatDataService;

  private WxCpTpServiceApacheHttpClientImpl tpService;
  private WxCpTpDefaultConfigImpl tpConfig;
  private WxCpTpOrderService orderService;

  @BeforeMethod
  public void setUp() throws WxErrorException {
    cpService = Mockito.mock(WxCpService.class);
    cpConfig = new WxCpDefaultConfigImpl();
    Mockito.when(cpService.getWxCpConfigStorage()).thenReturn(cpConfig);
    chatDataService = new WxCpChatDataServiceImpl(cpService);

    tpService = Mockito.mock(WxCpTpServiceApacheHttpClientImpl.class);
    tpConfig = new WxCpTpDefaultConfigImpl();
    Mockito.when(tpService.getWxCpTpConfigStorage()).thenReturn(tpConfig);
    Mockito.when(tpService.getWxCpProviderToken()).thenReturn("provider_tok");
    orderService = new WxCpTpOrderServiceImpl(tpService);
  }

  private String providerUrl(String path) {
    return tpConfig.getApiUrl(path) + "?provider_access_token=provider_tok";
  }

  @Test
  public void testChatDataAndDocDataAuthInfo() throws WxErrorException {
    Mockito.when(cpService.post(cpConfig.getApiUrl(GET_CORP_AUTH_INFO), "{}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"auth_edition_list\":[{\"edition\":2,"
        + "\"auth_scope\":{\"userid_list\":[\"SECRET_U1\"],\"department_id_list\":[101],\"tag_id_list\":[202]},"
        + "\"status\":3,\"begin_time\":1726588800,\"end_time\":1729180799,\"msg_duration_days\":90,\"auth_user_count\":20}]}");

    WxCpChatDataCorpAuthInfoResult chatAuth = chatDataService.getCorpAuthInfo();
    Assert.assertEquals(chatAuth.getAuthEditionList().size(), 1);
    Assert.assertEquals(chatAuth.getAuthEditionList().get(0).getEdition(), Integer.valueOf(2));
    Assert.assertEquals(chatAuth.getAuthEditionList().get(0).getAuthScope().getUseridList().get(0), "SECRET_U1");
    Assert.assertFalse(chatAuth.toString().contains("SECRET_U1"));
    Assert.assertFalse(chatAuth.getAuthEditionList().get(0).getAuthScope().toString().contains("SECRET_U1"));

    Mockito.when(cpService.post(cpConfig.getApiUrl(DOCDATA_GET_AUTH_INFO), "{}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"status\":1,"
        + "\"auth_scope\":{\"userid_list\":[\"SECRET_DOC_U1\"],\"department_id_list\":[1],\"tag_id_list\":[10]},"
        + "\"begin_time\":1726588800,\"end_time\":1729180799,\"auth_user_count\":20}");

    WxCpDocDataAuthInfoResult docAuth = chatDataService.getDocDataAuthInfo();
    Assert.assertEquals(docAuth.getStatus(), Integer.valueOf(1));
    Assert.assertEquals(docAuth.getAuthScope().getUseridList().get(0), "SECRET_DOC_U1");
    Assert.assertFalse(docAuth.toString().contains("SECRET_DOC_U1"));
  }

  @Test
  public void testAdvancedApiOrderApis() throws WxErrorException {
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/chatdata/get_corp_auth_info"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/docdata/get_auth_info"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/advanced_api/create_order"));

    WxCpTpAdvancedApiCreateOrderRequest createReq = new WxCpTpAdvancedApiCreateOrderRequest()
      .setAdvancedApiType(1)
      .setCustomCorpId("SECRET_CORP_1")
      .setBuyerUserId("SECRET_BUYER_1")
      .setOrderType(0)
      .setChatArchiveApi(new WxCpTpAdvancedApiCreateOrderRequest.ChatArchiveApi()
        .setEdition(2)
        .setPurchaseCount(100));
    Assert.assertFalse(createReq.toString().contains("SECRET_CORP_1"));
    Assert.assertFalse(createReq.toString().contains("SECRET_BUYER_1"));

    Mockito.when(tpService.post(eq(providerUrl(ADVANCED_API_CREATE_ORDER)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"order_id\":\"ORD_ADV_1\"}");
    WxCpTpAdvancedApiCreateOrderResult createRes = orderService.createAdvancedApiOrder(createReq);
    Assert.assertEquals(createRes.getOrderId(), "ORD_ADV_1");
    Assert.assertFalse(createRes.toString().contains("ORD_ADV_1"));

    WxCpTpAdvancedApiListOrderRequest listReq = new WxCpTpAdvancedApiListOrderRequest()
      .setAdvancedApiType(1)
      .setCustomCorpId("SECRET_CORP_1")
      .setStartTime(1500000000L)
      .setEndTime(1600000000L)
      .setLimit(10);
    Assert.assertFalse(listReq.toString().contains("SECRET_CORP_1"));
    Mockito.when(tpService.post(eq(providerUrl(ADVANCED_API_LIST_ORDER)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":0,\"order_list\":[{\"order_id\":\"SECRET_ORD_1\",\"order_type\":1,\"order_status\":1,\"create_time\":1704038400}]}");
    WxCpTpAdvancedApiListOrderResult listRes = orderService.listAdvancedApiOrder(listReq);
    Assert.assertEquals(listRes.getOrderList().get(0).getOrderId(), "SECRET_ORD_1");
    Assert.assertFalse(listRes.toString().contains("SECRET_ORD_1"));

    Mockito.when(tpService.post(eq(providerUrl(ADVANCED_API_GET_CORP_BUY_INFO)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"chat_archive_api_buy_info\":{\"edition_list\":[{\"edition\":2,\"purchase_count\":100,\"begin_time\":1726588800,\"end_time\":1729180800}]},"
        + "\"doc_acthive_api_buy_info\":{\"edition_list\":[{\"purchase_count\":200,\"begin_time\":1729180800,\"end_time\":1760716800}]}}");
    WxCpTpAdvancedApiCorpBuyInfoResult buyInfo = orderService.getAdvancedApiCorpBuyInfo(1, "SECRET_CORP_1");
    Assert.assertEquals(buyInfo.getChatArchiveApiBuyInfo().getEditionList().get(0).getPurchaseCount(), Integer.valueOf(100));
    Assert.assertEquals(buyInfo.getDocArchiveApiBuyInfo().getEditionList().get(0).getPurchaseCount(), Integer.valueOf(200));
    Assert.assertFalse(buyInfo.toString().contains("1726588800"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectMismatchedStartEndTimeInListOrder() throws WxErrorException {
    orderService.listAdvancedApiOrder(new WxCpTpAdvancedApiListOrderRequest()
      .setAdvancedApiType(1)
      .setStartTime(1500000000L));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectLimitOver1000InListOrder() throws WxErrorException {
    orderService.listAdvancedApiOrder(new WxCpTpAdvancedApiListOrderRequest()
      .setAdvancedApiType(1)
      .setLimit(1001));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectMissingChatArchiveApi() throws WxErrorException {
    orderService.createAdvancedApiOrder(new WxCpTpAdvancedApiCreateOrderRequest()
      .setAdvancedApiType(1)
      .setCustomCorpId("ww1")
      .setBuyerUserId("u1"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectNullAdvancedApiType() throws WxErrorException {
    orderService.createAdvancedApiOrder(new WxCpTpAdvancedApiCreateOrderRequest()
      .setCustomCorpId("ww1")
      .setBuyerUserId("u1"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidOrderTypeRange() throws WxErrorException {
    orderService.createAdvancedApiOrder(new WxCpTpAdvancedApiCreateOrderRequest()
      .setAdvancedApiType(1)
      .setOrderType(4)
      .setCustomCorpId("ww1")
      .setBuyerUserId("u1")
      .setChatArchiveApi(new WxCpTpAdvancedApiCreateOrderRequest.ChatArchiveApi()));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectUpgradeOrderTypeForDocArchiveApi() throws WxErrorException {
    orderService.createAdvancedApiOrder(new WxCpTpAdvancedApiCreateOrderRequest()
      .setAdvancedApiType(2)
      .setOrderType(3)
      .setCustomCorpId("ww1")
      .setBuyerUserId("u1")
      .setDocArchiveApi(new WxCpTpAdvancedApiCreateOrderRequest.DocArchiveApi()));
  }

  @Test
  public void testSanitizeExceptionInOrderService() throws WxErrorException {
    Mockito.when(tpService.post(eq(providerUrl(ADVANCED_API_GET_CORP_BUY_INFO)), anyString(), eq(true)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(701146).errorMsg("SECRET_ORDER_ERR").build()));
    try {
      orderService.getAdvancedApiCorpBuyInfo(1, "ww1");
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 701146);
      Assert.assertFalse(e.getMessage().contains("SECRET_ORDER_ERR"));
    }
  }

  @Test
  public void testAdvancedApiCallbacksXml() {
    String payXml = "<xml>\n" +
      "  <ServiceCorpId><![CDATA[wwSrv]]></ServiceCorpId>\n" +
      "  <InfoType><![CDATA[advanced_api_pay_success]]></InfoType>\n" +
      "  <AuthCorpId><![CDATA[wwCust]]></AuthCorpId>\n" +
      "  <AdvanceApiType><![CDATA[1]]></AdvanceApiType>\n" +
      "  <OrderId><![CDATA[ORD1]]></OrderId>\n" +
      "  <BuyerUserId><![CDATA[SECRET_BUYER_XML]]></BuyerUserId>\n" +
      "  <TimeStamp>1403610513</TimeStamp>\n" +
      "</xml>";
    WxCpTpXmlMessage payMsg = WxCpTpXmlMessage.fromXml(payXml);
    Assert.assertEquals(payMsg.getInfoType(), WxCpTpConsts.InfoType.ADVANCED_API_PAY_SUCCESS);
    Assert.assertEquals(payMsg.getAdvanceApiType(), Integer.valueOf(1));
    Assert.assertEquals(payMsg.getBuyerUserId(), "SECRET_BUYER_XML");
    Assert.assertFalse(payMsg.toString().contains("SECRET_BUYER_XML"));

    String refundXml = "<xml>\n" +
      "  <ServiceCorpId><![CDATA[wwSrv]]></ServiceCorpId>\n" +
      "  <InfoType><![CDATA[advanced_api_refund]]></InfoType>\n" +
      "  <AuthCorpId><![CDATA[wwCust]]></AuthCorpId>\n" +
      "  <AdvanceApiType><![CDATA[1]]></AdvanceApiType>\n" +
      "  <OrderId><![CDATA[ORD1]]></OrderId>\n" +
      "  <OrderStatus>1</OrderStatus>\n" +
      "  <TimeStamp>1403610513</TimeStamp>\n" +
      "</xml>";
    WxCpTpXmlMessage refundMsg = WxCpTpXmlMessage.fromXml(refundXml);
    Assert.assertEquals(refundMsg.getInfoType(), WxCpTpConsts.InfoType.ADVANCED_API_REFUND);
    Assert.assertEquals(refundMsg.getOrderStatus(), Integer.valueOf(1));

    String insufficientXml = "<xml>\n" +
      "  <ServiceCorpId><![CDATA[wwSrv]]></ServiceCorpId>\n" +
      "  <InfoType><![CDATA[advanced_api_insufficient]]></InfoType>\n" +
      "  <AuthCorpId><![CDATA[wwCust]]></AuthCorpId>\n" +
      "  <AdvanceApiType><![CDATA[1]]></AdvanceApiType>\n" +
      "  <ChatArchiveApi><Edition><![CDATA[2]]></Edition></ChatArchiveApi>\n" +
      "  <TimeStamp>1403610513</TimeStamp>\n" +
      "</xml>";
    WxCpTpXmlMessage insuffMsg = WxCpTpXmlMessage.fromXml(insufficientXml);
    Assert.assertEquals(insuffMsg.getInfoType(), WxCpTpConsts.InfoType.ADVANCED_API_INSUFFICIENT);
    Assert.assertEquals(insuffMsg.getChatArchiveApi().getEdition(), Integer.valueOf(2));

    String expiredXml = "<xml>\n" +
      "  <ServiceCorpId><![CDATA[wwSrv]]></ServiceCorpId>\n" +
      "  <InfoType><![CDATA[advanced_api_expired]]></InfoType>\n" +
      "  <AuthCorpId><![CDATA[wwCust]]></AuthCorpId>\n" +
      "  <AdvanceApiType><![CDATA[1]]></AdvanceApiType>\n" +
      "  <ChatArchiveApi><Edition><![CDATA[3]]></Edition></ChatArchiveApi>\n" +
      "  <TimeStamp>1403610513</TimeStamp>\n" +
      "</xml>";
    WxCpTpXmlMessage expMsg = WxCpTpXmlMessage.fromXml(expiredXml);
    Assert.assertEquals(expMsg.getInfoType(), WxCpTpConsts.InfoType.ADVANCED_API_EXPIRED);
    Assert.assertEquals(expMsg.getChatArchiveApi().getEdition(), Integer.valueOf(3));

    String trialXml = "<xml>\n" +
      "  <ServiceCorpId><![CDATA[wwSrv]]></ServiceCorpId>\n" +
      "  <InfoType><![CDATA[advanced_api_trial_expired]]></InfoType>\n" +
      "  <AuthCorpId><![CDATA[wwCust]]></AuthCorpId>\n" +
      "  <AdvanceApiType><![CDATA[2]]></AdvanceApiType>\n" +
      "  <TimeStamp>1403610513</TimeStamp>\n" +
      "</xml>";
    WxCpTpXmlMessage trialMsg = WxCpTpXmlMessage.fromXml(trialXml);
    Assert.assertEquals(trialMsg.getInfoType(), WxCpTpConsts.InfoType.ADVANCED_API_TRIAL_EXPIRED);
    Assert.assertEquals(trialMsg.getAdvanceApiType(), Integer.valueOf(2));
  }
}
