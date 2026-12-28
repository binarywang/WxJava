package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalSettlementRequest;
import com.github.binarywang.wxpay.bean.global.GlobalSettlementResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GlobalSettlementTest {

  private GlobalSettlementRequest request() {
    return new GlobalSettlementRequest().setSettleState("SETTLED").setSettleStartDate("20240229")
      .setSettleEndDate("20240301").setOffset(0L).setLimit(30);
  }

  @Test
  public void readsNegativeValuesAndSplitAmountsInSmallestUnit() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"data\":[{\"batch_id\":\"0001\","
      + "\"settlement_date\":\"20240229\",\"trade_start_date\":\"20240227\",\"trade_end_date\":\"20240228\","
      + "\"amount\":{\"net\":-100,\"fee\":-1,\"currency\":\"HKD\",\"unsettle\":-99,\"settled\":20},"
      + "\"split_amount\":{\"pay\":3000000000,\"refund\":400,\"currency\":\"HKD\"},"
      + "\"wallet_region\":\"CHINA_HONGKONG\"}],\"total_count\":1,\"offset\":0,\"limit\":30}");
    GlobalSettlementResult page = client.getGlobalTransactionService().querySettlements(request().setSubMchId("id +&"));
    client.check("GET", "/v3/global/settle/settlements?sub_mchid=id%20%2B%26&settle_state=SETTLED"
      + "&settle_start_date=20240229&settle_end_date=20240301&limit=30&offset=0", null);
    assertEquals(page.getTotalCount().longValue(), 1L);
    GlobalSettlementResult.Settlement entry = page.getData().get(0);
    assertEquals(entry.getBatchId(), "0001");
    assertEquals(entry.getAmount().getUnsettle().longValue(), -99L);
    assertEquals(entry.getAmount().getFee().longValue(), -1L);
    assertEquals(entry.getSplitAmount().getPay().longValue(), 3000000000L);
    assertEquals(entry.getWalletRegion(), "CHINA_HONGKONG");
  }

  @Test
  public void unsettledAllowsOmittingDatesAndMerchant() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"data\":[],\"offset\":4294967295,\"limit\":1}");
    GlobalSettlementRequest request = new GlobalSettlementRequest().setSettleState("UNSETTLE")
      .setOffset(4294967295L).setLimit(1);
    GlobalSettlementResult result = client.getGlobalTransactionService().querySettlements(request);
    client.check("GET", "/v3/global/settle/settlements?settle_state=UNSETTLE&limit=1&offset=4294967295", null);
    assertEquals(result.getOffset().longValue(), 4294967295L);
    assertTrue(result.getData().isEmpty());
  }

  @Test
  public void validatesDatesStatusAndPaginationBeforeSending() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient(null);
    for (GlobalSettlementRequest bad : new GlobalSettlementRequest[]{request().setLimit(31), request().setOffset(-1L),
      request().setOffset(4294967296L), request().setSettleStartDate("20230229"), request().setSettleEndDate(null),
      request().setSettleEndDate("20240228"), request().setSettleState("UNKNOWN")}) {
      try {
        client.getGlobalTransactionService().querySettlements(bad);
        fail("应拒绝无效查询条件");
      } catch (WxPayException expected) {
        assertNotNull(expected.getMessage());
      }
    }
  }
}
