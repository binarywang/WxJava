package com.github.binarywang.wxpay.bean.result;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

/**
 * 合单查单结果反序列化与脱敏单元测试.
 */
public class CombineQueryResultTest {
  private static final Gson GSON = new GsonBuilder().create();

  @Test
  public void shouldDeserializeSettlementRateAndMaskSensitiveFields() {
    String json = "{"
      + "\"combine_appid\":\"wxd678efh567hg6787\","
      + "\"combine_mchid\":\"1900000109\","
      + "\"combine_out_trade_no\":\"P20150806125346\","
      + "\"combine_payer_info\":{\"openid\":\"sensitive_combine_query_openid\"},"
      + "\"scene_info\":{\"device_id\":\"POS1:1\"},"
      + "\"sub_orders\":[{"
      + "  \"mchid\":\"1900000109\","
      + "  \"trade_type\":\"JSAPI\","
      + "  \"trade_state\":\"SUCCESS\","
      + "  \"bank_type\":\"CMB_DEBIT\","
      + "  \"attach\":\"深圳分店\","
      + "  \"success_time\":\"2026-12-29T12:00:00+08:00\","
      + "  \"transaction_id\":\"4200000000202612290001\","
      + "  \"out_trade_no\":\"SUB_001\","
      + "  \"amount\":{"
      + "    \"total_amount\":1000,"
      + "    \"payer_amount\":900,"
      + "    \"currency\":\"USD\","
      + "    \"payer_currency\":\"CNY\","
      + "    \"settlement_rate\":650000000"
      + "  }"
      + "}]"
      + "}";

    CombineQueryResult result = GSON.fromJson(json, CombineQueryResult.class);
    assertNotNull(result);
    assertEquals(result.getCombineOutTradeNo(), "P20150806125346");
    assertEquals(result.getCombinePayerInfo().getOpenid(), "sensitive_combine_query_openid");
    assertEquals(result.getSubOrders().get(0).getBankType(), "CMB_DEBIT");
    assertEquals(result.getSubOrders().get(0).getAmount().getSettlementRate(), Integer.valueOf(650000000));

    assertFalse(result.toString().contains("sensitive_combine_query_openid"));
    assertFalse(result.toString().contains("CMB_DEBIT"));
    assertFalse(result.getCombinePayerInfo().toString().contains("sensitive_combine_query_openid"));
    assertFalse(result.getSubOrders().get(0).toString().contains("CMB_DEBIT"));
  }
}
