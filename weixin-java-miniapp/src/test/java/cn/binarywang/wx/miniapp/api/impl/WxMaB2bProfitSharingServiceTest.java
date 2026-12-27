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
      .setProfitSharingRelationType("RELATION_TYPE_SERVICE_PROVIDER")
      .setPayeeType("PAYEE_TYPE_EXTERNAL_MERCHANT")
      .setPayeeId("recipient");
    when(client.post("https://api.weixin.qq.com/retail/B2b/addprofitsharingaccount"
      + "?pay_sig=198abb4c062785b169e51f8657910cb226e543a9c5f672c9e715a2bdc6849633",
      "{\"profit_sharing_relation_type\":\"RELATION_TYPE_SERVICE_PROVIDER\",\"payee_type\":\"PAYEE_TYPE_EXTERNAL_MERCHANT\","
      + "\"payee_id\":\"recipient\"}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.addProfitSharingAccount(request, "test-key").getErrcode().intValue(), 0);
  }

  @Test
  public void deleteProfitSharingAccount() throws Exception {
    WxMaB2bDeleteProfitSharingAccountRequest request = new WxMaB2bDeleteProfitSharingAccountRequest()
      .setPayeeType("PAYEE_TYPE_EXTERNAL_MERCHANT")
      .setPayeeId("recipient");
    when(client.post("https://api.weixin.qq.com/retail/B2b/delprofitsharingaccount"
      + "?pay_sig=6343deb9d474ff001a4ed291cf6cbfe19abd0349b22cd63ca7a56138de03455d",
      "{\"payee_type\":\"PAYEE_TYPE_EXTERNAL_MERCHANT\",\"payee_id\":\"recipient\"}"))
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
      .setReceiverType("PAYEE_TYPE_EXTERNAL_MERCHANT")
      .setReceiverAccount("recipient");
    when(client.post("https://api.weixin.qq.com/retail/B2b/createprofitsharingorder"
      + "?pay_sig=46d2a8a7de79ed2a1e6094cb2c7fef1e4259736ff611b359d26d2af23710693e",
      "{\"mchid\":\"m\",\"out_trade_no\":\"t\",\"profit_fee\":100,\"receiver_type\":\"PAYEE_TYPE_EXTERNAL_MERCHANT\","
      + "\"receiver_account\":\"recipient\"}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.createProfitSharingOrder(request, "test-key").getErrcode().intValue(), 0);
  }

  @Test
  public void queryProfitSharingOrder() throws Exception {
    WxMaB2bQueryProfitSharingOrderRequest request = new WxMaB2bQueryProfitSharingOrderRequest()
      .setOutTradeNo("t")
      .setReceiverType("PAYEE_TYPE_EXTERNAL_MERCHANT")
      .setReceiverAccount("recipient")
      .setMchid("m");
    when(client.post("https://api.weixin.qq.com/retail/B2b/queryprofitsharingorder"
      + "?pay_sig=228171338cbcfcb9062a2dea39cc1c260a67a91b5ba90520453b25e6bc641b14",
      "{\"out_trade_no\":\"t\",\"receiver_type\":\"PAYEE_TYPE_EXTERNAL_MERCHANT\",\"receiver_account\":\"recipient\","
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
      .setPayeeType("PAYEE_TYPE_EXTERNAL_MERCHANT")
      .setPayeeId("recipient")
      .setMchid("m")
      .setRefundAmt(100L);
    when(client.post("https://api.weixin.qq.com/retail/B2b/refundprofitsharing"
      + "?pay_sig=8935e7a35b8ad71c368c742234a6f98381c81124852d00993215c02a1b117610",
      "{\"out_trade_no\":\"t\",\"out_refund_no\":\"r\",\"payee_type\":\"PAYEE_TYPE_EXTERNAL_MERCHANT\","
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
      .setPayeeType("PAYEE_TYPE_EXTERNAL_MERCHANT")
      .setPayeeId("recipient");
    when(client.post("https://api.weixin.qq.com/retail/B2b/queryrefundprofitsharingorder"
      + "?pay_sig=02e522470be6c01f3c44101a9322260e4e101c556453373f075143ca6fb7fb36",
      "{\"out_trade_no\":\"t\",\"out_refund_no\":\"r\",\"mchid\":\"m\",\"payee_type\":\"PAYEE_TYPE_EXTERNAL_MERCHANT\","
      + "\"payee_id\":\"recipient\"}"))
      .thenReturn("{\"errcode\":0,\"order_status\":2}");
    assertEquals(service.queryProfitSharingRefund(request, "test-key").getOrderStatus().intValue(), 2);
  }
}
