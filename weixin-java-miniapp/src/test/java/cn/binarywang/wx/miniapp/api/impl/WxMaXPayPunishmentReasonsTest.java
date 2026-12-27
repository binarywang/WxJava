package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaXPayService;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayQueryPunishmentReasonsResponse;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPaySigParams;
import com.google.gson.JsonElement;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.Answers.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaXPayPunishmentReasonsTest {
  private static final String SIGNED_URL = "https://api.weixin.qq.com/xpay/query_punishment_reasons?pay_sig="
    + "9edf1c52cb5aea4555f75b15d62f854df52a2b2b85a489144b629012b5dc5971";

  @DataProvider
  public Object[][] relatedLimitations() {
    return new Object[][]{{"\"payment\""}, {"[{\"function\":\"payment\"}]"}};
  }

  @Test(dataProvider = "relatedLimitations")
  public void signsEmptyJsonAndParsesPunishmentReasons(String relatedLimitations) throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(SIGNED_URL, "{}")).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"appid\":\"FAKE_APP\",\"nickname\":\"示例\","
        + "\"merchant_code\":\"FAKE_MERCHANT\",\"limited_functions\":[\"payment\"],"
        + "\"other_limited_functions\":\"提现\",\"recovery_specifications\":[{"
        + "\"limitation_case_id\":\"CASE_1\",\"limitation_reason_type\":\"type\","
        + "\"limitation_reason\":\"reason\",\"limitation_reason_describe\":\"details\","
        + "\"relate_limitations\":" + relatedLimitations + ",\"other_relate_limitations\":\"提现\","
        + "\"recover_way\":\"appeal\",\"recover_way_param\":\"CASE_2\","
        + "\"recover_help_url\":\"https://example.test/help\",\"limitation_action_type\":\"delayed\","
        + "\"limitation_start_date\":\"2026-01-02\",\"limitation_date\":\"2026-01-01\"}]}");
    WxMaXPayQueryPunishmentReasonsResponse response = new WxMaXPayServiceImpl(service)
      .queryPunishmentReasons(WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build());

    verify(service).post(SIGNED_URL, "{}");
    assertEquals(response.getErrcode(), Integer.valueOf(0));
    assertEquals(response.getErrmsg(), "ok");
    assertEquals(response.getAppid(), "FAKE_APP");
    assertEquals(response.getNickname(), "示例");
    assertEquals(response.getMerchantCode(), "FAKE_MERCHANT");
    assertEquals(response.getLimitedFunctions(), Collections.singletonList("payment"));
    assertEquals(response.getOtherLimitedFunctions(), "提现");
    assertEquals(response.getRecoverySpecifications().size(), 1);
    WxMaXPayQueryPunishmentReasonsResponse.RecoverySpecification specification =
      response.getRecoverySpecifications().get(0);
    assertEquals(specification.getLimitationCaseId(), "CASE_1");
    assertEquals(specification.getLimitationReasonType(), "type");
    assertEquals(specification.getLimitationReason(), "reason");
    assertEquals(specification.getLimitationReasonDescribe(), "details");
    JsonElement expected = GsonParser.parse("{\"field\":" + relatedLimitations + "}").get("field");
    assertEquals(specification.getRelateLimitations(), expected);
    assertEquals(specification.getOtherRelateLimitations(), "提现");
    assertEquals(specification.getRecoverWay(), "appeal");
    assertEquals(specification.getRecoverWayParam(), "CASE_2");
    assertEquals(specification.getRecoverHelpUrl(), "https://example.test/help");
    assertEquals(specification.getLimitationActionType(), "delayed");
    assertEquals(specification.getLimitationStartDate(), "2026-01-02");
    assertEquals(specification.getLimitationDate(), "2026-01-01");
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void legacyImplementationInheritsUnsupportedQuery() throws Exception {
    WxMaXPayService legacyService = mock(WxMaXPayService.class, CALLS_REAL_METHODS);
    legacyService.queryPunishmentReasons(WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build());
  }
}
