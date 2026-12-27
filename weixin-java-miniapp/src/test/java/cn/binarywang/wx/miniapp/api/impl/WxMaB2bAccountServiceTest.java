package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaB2bService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.b2b.*;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaB2bAccountServiceTest {
  private final WxMaService client = mock(WxMaService.class);
  private final WxMaB2bService service = new WxMaB2bServiceImpl(client);

  @Test
  public void downloadBill() throws Exception {
    WxMaB2bDownloadBillRequest request = new WxMaB2bDownloadBillRequest()
      .setMchid("m")
      .setBillDate("2025-01-01");
    when(client.post("https://api.weixin.qq.com/retail/B2b/downloadbill"
      + "?pay_sig=97d784a6ddee7fa5ee85c9295a942a77ca11a0c231d020d925bc7d2768b795c7",
      "{\"mchid\":\"m\",\"bill_date\":\"2025-01-01\"}"))
      .thenReturn("{\"errcode\":0,\"ended_day_total_amt\":8000000000}");
    assertEquals(service.downloadBill(request, "test-key").getEndedDayTotalAmt().longValue(), 8000000000L);
  }

  @Test
  public void getBalance() throws Exception {
    WxMaB2bGetBalanceRequest request = new WxMaB2bGetBalanceRequest()
      .setMchid("m");
    when(client.post("https://api.weixin.qq.com/retail/B2b/getmchbalance"
      + "?pay_sig=01bb9918042ddd147a8ed750b90c42016647746789fe5f4252b48ac431572465",
      "{\"mchid\":\"m\"}"))
      .thenReturn("{\"errcode\":0,\"balance_list\":[{\"amount\":\"450\"}]}");
    assertEquals(service.getBalance(request, "test-key").getBalanceList().get(0).getAmount(), "450");
  }

  @Test
  public void withdraw() throws Exception {
    WxMaB2bWithdrawRequest request = new WxMaB2bWithdrawRequest()
      .setMchid("m")
      .setWithdrawAmount(200L)
      .setOutWithdrawNo("withdraw");
    when(client.post("https://api.weixin.qq.com/retail/B2b/withdraw"
      + "?pay_sig=fc601d7025a1e220ba3f8082d8869ebd880e285484f910d018b0bf19b3829269",
      "{\"mchid\":\"m\",\"withdraw_amount\":200,\"out_withdraw_no\":\"withdraw\"}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.withdraw(request, "test-key").getErrcode().intValue(), 0);
  }

  @Test
  public void queryWithdraw() throws Exception {
    WxMaB2bQueryWithdrawRequest request = new WxMaB2bQueryWithdrawRequest()
      .setMchid("m")
      .setOutWithdrawNo("withdraw");
    when(client.post("https://api.weixin.qq.com/retail/B2b/querywithdraw"
      + "?pay_sig=2d56def8db06602df58afe9b6e15857c7e598db041932d3f13fd1ecd57fea1b5",
      "{\"mchid\":\"m\",\"out_withdraw_no\":\"withdraw\"}"))
      .thenReturn("{\"errcode\":0,\"withdraw_amount\":200}");
    assertEquals(service.queryWithdraw(request, "test-key").getWithdrawAmount().longValue(), 200L);
  }

  @Test
  public void setAutoWithdraw() throws Exception {
    WxMaB2bSetAutoWithdrawRequest request = new WxMaB2bSetAutoWithdrawRequest()
      .setMchid("m")
      .setStatus(1)
      .setRetainAmt(200L);
    when(client.post("https://api.weixin.qq.com/retail/B2b/setautowithdraw"
      + "?pay_sig=2732316f87c2128fc5fd6e20a7c815aca4727ffaada3f8cc39207348b354d336",
      "{\"mchid\":\"m\",\"status\":1,\"retain_amt\":200}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.setAutoWithdraw(request, "test-key").getErrcode().intValue(), 0);
  }
}
