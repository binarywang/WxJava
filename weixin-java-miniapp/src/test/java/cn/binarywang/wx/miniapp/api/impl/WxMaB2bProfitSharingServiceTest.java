package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaB2bService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.b2b.*;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaB2bProfitSharingServiceTest {
  private final WxMaService client = mock(WxMaService.class);
  private final WxMaB2bService service = new WxMaB2bServiceImpl(client);

  @Test
  public void addProfitSharingAccount() throws Exception {
    WxMaB2bAddProfitSharingAccountRequest request = new WxMaB2bAddProfitSharingAccountRequest()
      .setProfitSharingRelationType("SERVICE_PROVIDER")
      .setPayeeType("MCHID")
      .setPayeeId("recipient");
    when(client.post("https://api.weixin.qq.com/retail/B2b/addprofitsharingaccount"
      + "?pay_sig=36597058219a9d4b0c5da14823558198634c290679c9ac0d0f2151e522417bf7",
      "{\"profit_sharing_relation_type\":\"SERVICE_PROVIDER\",\"payee_type\":\"MCHID\","
      + "\"payee_id\":\"recipient\"}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.addProfitSharingAccount(request, "test-key").getErrcode().intValue(), 0);
  }

  @Test
  public void deleteProfitSharingAccount() throws Exception {
    WxMaB2bDeleteProfitSharingAccountRequest request = new WxMaB2bDeleteProfitSharingAccountRequest()
      .setPayeeType("MCHID")
      .setPayeeId("recipient");
    when(client.post("https://api.weixin.qq.com/retail/B2b/delprofitsharingaccount"
      + "?pay_sig=b3cf432980e6724ad2384c5d5e85fe6442dee7a7b00cc706747fef583ea4fe13",
      "{\"payee_type\":\"MCHID\",\"payee_id\":\"recipient\"}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.deleteProfitSharingAccount(request, "test-key").getErrcode().intValue(), 0);
  }

  @Test
  public void queryProfitSharingAccounts() throws Exception {
    WxMaB2bQueryProfitSharingAccountsRequest request = new WxMaB2bQueryProfitSharingAccountsRequest()
      .setOffset(0)
      .setLimit(10);
    when(client.post("https://api.weixin.qq.com/retail/B2b/queryprofitsharingaccount"
      + "?pay_sig=cbd4ff14f6c43044edfe408fca47cdc8419cd2ff4d2379522833ad5293af85b9",
      "{\"offset\":0,\"limit\":10}"))
      .thenReturn("{\"errcode\":0,\"account_list\":[{\"sharing_account\":\"recipient\"}]}");
    assertEquals(service.queryProfitSharingAccounts(request, "test-key").getAccountList().get(0).getSharingAccount(), "recipient");
  }

  @Test
  public void createProfitSharingOrder() throws Exception {
    WxMaB2bCreateProfitSharingOrderRequest request = new WxMaB2bCreateProfitSharingOrderRequest()
      .setMchid("m")
      .setOutTradeNo("t")
      .setProfitFee(100L)
      .setReceiverType("MCHID")
      .setReceiverAccount("recipient");
    when(client.post("https://api.weixin.qq.com/retail/B2b/createprofitsharingorder"
      + "?pay_sig=4de53e4751621a56dbb5c6f54a8a0c642eaf5367c21bac386a2f0bf69bcb24af",
      "{\"mchid\":\"m\",\"out_trade_no\":\"t\",\"profit_fee\":100,\"receiver_type\":\"MCHID\","
      + "\"receiver_account\":\"recipient\"}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.createProfitSharingOrder(request, "test-key").getErrcode().intValue(), 0);
  }

  @Test
  public void queryProfitSharingOrder() throws Exception {
    WxMaB2bQueryProfitSharingOrderRequest request = new WxMaB2bQueryProfitSharingOrderRequest()
      .setOutTradeNo("t")
      .setReceiverType("MCHID")
      .setReceiverAccount("recipient")
      .setMchid("m");
    when(client.post("https://api.weixin.qq.com/retail/B2b/queryprofitsharingorder"
      + "?pay_sig=ab9116c988cd0089c9750cc578b20f0b0f2a431ec5d69f733b1e7b8e51148797",
      "{\"out_trade_no\":\"t\",\"receiver_type\":\"MCHID\",\"receiver_account\":\"recipient\","
      + "\"mchid\":\"m\"}"))
      .thenReturn("{\"errcode\":0,\"order_status\":1}");
    assertEquals(service.queryProfitSharingOrder(request, "test-key").getOrderStatus().intValue(), 1);
  }

  @Test
  public void queryProfitSharingRemaining() throws Exception {
    WxMaB2bQueryProfitSharingRemainingRequest request = new WxMaB2bQueryProfitSharingRemainingRequest()
      .setMchid("m")
      .setOutTradeNo("t");
    when(client.post("https://api.weixin.qq.com/retail/B2b/queryprofitsharingremainamt"
      + "?pay_sig=c0f678f66ba8b1e67bc1ff3ec6c01e380e62fc1c5883d9a48fa525e750381e1a",
      "{\"mchid\":\"m\",\"out_trade_no\":\"t\"}"))
      .thenReturn("{\"errcode\":0,\"remain_amt\":200}");
    assertEquals(service.queryProfitSharingRemaining(request, "test-key").getRemainAmt().longValue(), 200L);
  }

  @Test
  public void finishProfitSharingOrder() throws Exception {
    WxMaB2bFinishProfitSharingOrderRequest request = new WxMaB2bFinishProfitSharingOrderRequest()
      .setMchid("m")
      .setOutTradeNo("t");
    when(client.post("https://api.weixin.qq.com/retail/B2b/finishprofitsharingorder"
      + "?pay_sig=d87a1e2fee812e6d3895c58527c4ac9eb13d8e0aeaaca735156f9e1f5415984a",
      "{\"mchid\":\"m\",\"out_trade_no\":\"t\"}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.finishProfitSharingOrder(request, "test-key").getErrcode().intValue(), 0);
  }

  @Test
  public void refundProfitSharing() throws Exception {
    WxMaB2bRefundProfitSharingRequest request = new WxMaB2bRefundProfitSharingRequest()
      .setOutTradeNo("t")
      .setOutRefundNo("r")
      .setPayeeType("MCHID")
      .setPayeeId("recipient")
      .setMchid("m")
      .setRefundAmt(100L);
    when(client.post("https://api.weixin.qq.com/retail/B2b/refundprofitsharing"
      + "?pay_sig=e06b0cb0de15cb36804ea998f908a9233f01202099f107a7d79c4e1a876814dd",
      "{\"out_trade_no\":\"t\",\"out_refund_no\":\"r\",\"payee_type\":\"MCHID\","
      + "\"payee_id\":\"recipient\",\"mchid\":\"m\",\"refund_amt\":100}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.refundProfitSharing(request, "test-key").getErrcode().intValue(), 0);
  }

  @Test
  public void queryProfitSharingRefund() throws Exception {
    WxMaB2bQueryProfitSharingRefundRequest request = new WxMaB2bQueryProfitSharingRefundRequest()
      .setOutTradeNo("t")
      .setOutRefundNo("r")
      .setMchid("m")
      .setPayeeType("MCHID")
      .setPayeeId("recipient");
    when(client.post("https://api.weixin.qq.com/retail/B2b/queryrefundprofitsharingorder"
      + "?pay_sig=6c2ff2e93a51a0166590b349e2aec434606dff57a9e81e43c8f72b92a9f8ae96",
      "{\"out_trade_no\":\"t\",\"out_refund_no\":\"r\",\"mchid\":\"m\",\"payee_type\":\"MCHID\","
      + "\"payee_id\":\"recipient\"}"))
      .thenReturn("{\"errcode\":0,\"order_status\":2}");
    assertEquals(service.queryProfitSharingRefund(request, "test-key").getOrderStatus().intValue(), 2);
  }
}
