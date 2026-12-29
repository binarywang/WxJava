package example;

import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.ProfitSharingService;
import com.github.binarywang.wxpay.service.WxPayService;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class SharingQueryAcceptance {
  private static void check(ProfitSharingV3Result row, String known, String expected) throws Exception {
    WxPayService pay = mock(WxPayService.class);
    ProfitSharingService sharing = mock(ProfitSharingService.class);
    when(pay.getProfitSharingService()).thenReturn(sharing);
    when(sharing.profitSharingQueryV3("S_1@*|-", "42001")).thenReturn(row);
    if (expected == null) {
      expectThrows(IllegalArgumentException.class, () -> SharingQueryAdapter.query(pay, "S_1@*|-", "42001", known));
    } else {
      assertEquals(SharingQueryAdapter.query(pay, "S_1@*|-", "42001", known), expected);
    }
    verify(pay).getProfitSharingService();
    verify(sharing).profitSharingQueryV3("S_1@*|-", "42001");
    verifyNoMoreInteractions(pay, sharing);
  }

  public static void main(String[] args) throws Exception {
    WxPayService pay = mock(WxPayService.class);
    for (String bad : new String[]{null, "", " ", "42/1", "42?x", "42&x", new String(new char[65]).replace((char) 0, '1')}) {
      expectThrows(IllegalArgumentException.class, () -> SharingQueryAdapter.query(pay, bad, "42001", null));
      expectThrows(IllegalArgumentException.class, () -> SharingQueryAdapter.query(pay, "S-2", bad, null));
    }
    verifyNoMoreInteractions(pay);
    check(null, null, null);
    ProfitSharingV3Result row = new ProfitSharingV3Result();
    row.setOutOrderNo("S_1@*|-");
    row.setTransactionId("42001");
    row.setOrderId("wx-1");
    row.setState("PROCESSING");
    check(row, null, "PROCESSING");
    row.setState("FINISHED");
    ProfitSharingV3Result.Receiver receiver = new ProfitSharingV3Result.Receiver();
    receiver.setResult("CLOSED");
    row.setReceivers(java.util.Collections.singletonList(receiver));
    check(row, "wx-1", "FINISHED");
    check(row, "wx-2", null);
    row.setSubMchId("other");
    check(row, null, null);
    row.setSubMchId(null);
    row.setOutOrderNo("other");
    check(row, null, null);
    row.setOutOrderNo("S_1@*|-");
    row.setTransactionId("42002");
    check(row, null, null);
    row.setTransactionId("42001");
    row.setOrderId(" ");
    check(row, null, null);
    row.setOrderId("wx-1");
    row.setState("SUCCESS");
    check(row, null, null);

    ProfitSharingService sharing = mock(ProfitSharingService.class);
    when(pay.getProfitSharingService()).thenReturn(sharing);
    WxPayException failure = new WxPayException("mock");
    when(sharing.profitSharingQueryV3("S-2", "42002")).thenThrow(failure);
    assertSame(expectThrows(WxPayException.class,
        () -> SharingQueryAdapter.query(pay, "S-2", "42002", null)), failure);
    verify(pay).getProfitSharingService();
    verify(sharing).profitSharingQueryV3("S-2", "42002");
    verifyNoMoreInteractions(pay, sharing);
  }
}
