package com.github.binarywang.wxpay.bean.notify;

import com.github.binarywang.wxpay.bean.result.WxSignQueryResult;
import com.github.binarywang.wxpay.bean.result.WxSignStatusNotifyResult;
import com.github.binarywang.wxpay.bean.result.WxWithholdNotifyResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxEntrustPapService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxEntrustPapServiceImpl;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import com.github.binarywang.wxpay.util.SignUtils;
import org.testng.ITestContext;
import org.testng.Reporter;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 异步通知验签防绕过单元测试.
 * 覆盖去掉 sign 且置空/省略 return_code 等伪造通知场景，确保不会跳过验签.
 */
public class WxPayNotifySignCheckTest {

  private static final String TEST_APP_ID = "";
  private static final String TEST_MCH_ID = "";
  private static final String TEST_MCH_KEY = "";
  private static final String TEST_OPEN_ID = "test_openid";
  private static final String TEST_NONCE_STR = "test_nonce_str";
  private static final String TEST_OUT_TRADE_NO = "test_out_trade_no";
  private static final String TEST_TRANSACTION_ID = "test_transaction_id";
  private static final String TEST_PRODUCT_ID = "test_product_id";
  private static final String TEST_CONTRACT_CODE = "test_contract_code";
  private static final String TEST_PLAN_ID = "test_plan_id";

  private WxPayService wxPayService;

  @BeforeMethod
  public void setUp() {
    WxPayConfig config = new WxPayConfig();
    config.setAppId(TEST_APP_ID);
    config.setMchId(TEST_MCH_ID);
    config.setMchKey(TEST_MCH_KEY);
    config.setSignType(WxPayConstants.SignType.MD5);

    WxPayServiceImpl service = new WxPayServiceImpl();
    service.setConfig(config);
    this.wxPayService = service;
  }

  // Surefire 默认只输出 TestSuite 汇总，单独记录验签用例的执行结果供 CI 核对。
  @AfterClass
  public void reportPassedTests(ITestContext context) {
    long passed = context.getPassedTests().getAllResults().stream()
      .filter(result -> result.getInstance() == this)
      .count();
    Reporter.log(getClass().getSimpleName() + " passed: " + passed, true);
  }

  @Test
  public void testParseOrderNotifyResultWithValidSign() throws WxPayException {
    Map<String, String> params = buildBaseOrderNotifyParams("SUCCESS");
    params.put("sign", SignUtils.createSign(params, WxPayConstants.SignType.MD5, TEST_MCH_KEY, new String[0]));

    WxPayOrderNotifyResult result = this.wxPayService.parseOrderNotifyResult(toXml(params));
    assertThat(result.getOutTradeNo()).isEqualTo(TEST_OUT_TRADE_NO);
    assertThat(result.getReturnCode()).isEqualTo("SUCCESS");
  }

  @Test
  public void testParseOrderNotifyResultWithoutSignAndEmptyReturnCodeShouldFail() {
    Map<String, String> params = buildBaseOrderNotifyParams("");

    assertThatThrownBy(() -> this.wxPayService.parseOrderNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("伪造的通知");
  }

  @Test
  public void testParseOrderNotifyResultWithoutSignAndMissingReturnCodeShouldFail() {
    Map<String, String> params = buildBaseOrderNotifyParams(null);

    assertThatThrownBy(() -> this.wxPayService.parseOrderNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("伪造的通知");
  }

  @Test
  public void testParseOrderNotifyResultWithBlankSignAndEmptyReturnCodeShouldFail() {
    Map<String, String> params = buildBaseOrderNotifyParams("");
    params.put("sign", "   ");

    assertThatThrownBy(() -> this.wxPayService.parseOrderNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("伪造的通知");
  }

  @Test
  public void testParseOrderNotifyResultWithoutSignAndFailReturnCodeShouldFail() {
    Map<String, String> params = buildBaseOrderNotifyParams("FAIL");

    assertThatThrownBy(() -> this.wxPayService.parseOrderNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("伪造的通知");
  }

  @Test
  public void testParseOrderNotifyResultWithInvalidSignAndEmptyReturnCodeShouldFail() {
    Map<String, String> params = buildBaseOrderNotifyParams("");
    params.put("sign", "INVALID_SIGN_VALUE");

    assertThatThrownBy(() -> this.wxPayService.parseOrderNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("参数格式校验错误");
  }

  @Test
  public void testParseScanPayNotifyResultRequiresSign() throws WxPayException {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("appid", TEST_APP_ID);
    params.put("mch_id", TEST_MCH_ID);
    params.put("openid", TEST_OPEN_ID);
    params.put("is_subscribe", "Y");
    params.put("nonce_str", TEST_NONCE_STR);
    params.put("product_id", TEST_PRODUCT_ID);

    // 去掉 sign 时必须拒绝
    assertThatThrownBy(() -> this.wxPayService.parseScanPayNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("伪造的通知");

    // 补齐合法 sign 时应通过
    params.put("sign", SignUtils.createSign(params, WxPayConstants.SignType.MD5, TEST_MCH_KEY, new String[0]));
    WxScanPayNotifyResult result = this.wxPayService.parseScanPayNotifyResult(toXml(params));
    assertThat(result.getProductId()).isEqualTo(TEST_PRODUCT_ID);
  }

  @Test
  public void testSignStatusNotifyResultRequiresSign() throws WxPayException {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("return_code", "");
    params.put("appid", TEST_APP_ID);
    params.put("mch_id", TEST_MCH_ID);
    params.put("contract_code", TEST_CONTRACT_CODE);
    params.put("plan_id", TEST_PLAN_ID);
    params.put("openid", TEST_OPEN_ID);
    params.put("change_type", "ADD");

    WxSignStatusNotifyResult forged = WxSignStatusNotifyResult.fromXML(toXml(params));
    assertThatThrownBy(() -> forged.checkResult(this.wxPayService, WxPayConstants.SignType.MD5, false))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("伪造的通知");

    params.put("return_code", "SUCCESS");
    params.put("sign", SignUtils.createSign(params, WxPayConstants.SignType.MD5, TEST_MCH_KEY, new String[0]));
    WxSignStatusNotifyResult valid = WxSignStatusNotifyResult.fromXML(toXml(params));
    valid.checkResult(this.wxPayService, WxPayConstants.SignType.MD5, false);
  }

  @Test
  public void testWithholdNotifyResultRequiresSign() throws WxPayException {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("return_code", "");
    params.put("result_code", "SUCCESS");
    params.put("appid", TEST_APP_ID);
    params.put("mch_id", TEST_MCH_ID);
    params.put("nonce_str", TEST_NONCE_STR);
    params.put("out_trade_no", TEST_OUT_TRADE_NO);
    params.put("total_fee", "1");

    WxWithholdNotifyResult forged = WxWithholdNotifyResult.fromXML(toXml(params));
    assertThatThrownBy(() -> forged.checkResult(this.wxPayService, WxPayConstants.SignType.MD5, false))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("伪造的通知");

    params.put("return_code", "SUCCESS");
    params.put("sign", SignUtils.createSign(params, WxPayConstants.SignType.MD5, TEST_MCH_KEY, new String[0]));
    WxWithholdNotifyResult valid = WxWithholdNotifyResult.fromXML(toXml(params));
    valid.checkResult(this.wxPayService, WxPayConstants.SignType.MD5, false);
  }

  @Test
  public void testParseSignNotifyResultRequiresSign() throws Exception {
    WxEntrustPapService papService = new WxEntrustPapServiceImpl(this.wxPayService);
    Map<String, String> params = new LinkedHashMap<>();
    params.put("return_code", "");
    params.put("result_code", "SUCCESS");
    params.put("appid", TEST_APP_ID);
    params.put("mch_id", TEST_MCH_ID);
    params.put("contract_code", TEST_CONTRACT_CODE);
    params.put("plan_id", TEST_PLAN_ID);
    params.put("openid", TEST_OPEN_ID);
    params.put("contract_id", "test_contract_id");
    params.put("change_type", "DELETE");
    params.put("operate_time", "20240101120000");
    params.put("contract_termination_mode", "2");

    assertThatThrownBy(() -> papService.parseSignNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("伪造的通知");
    assertThatThrownBy(() -> papService.parseSignStatusNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("伪造的通知");

    params.put("return_code", "SUCCESS");
    params.put("sign", "INVALID_SIGN_VALUE");
    assertThatThrownBy(() -> papService.parseSignNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class);
    assertThatThrownBy(() -> papService.parseSignStatusNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class);

    params.remove("sign");
    params.put("sign", SignUtils.createSign(params, WxPayConstants.SignType.MD5, TEST_MCH_KEY, new String[0]));
    WxSignQueryResult legacy = papService.parseSignNotifyResult(toXml(params));
    assertThat(legacy.getContractCode()).isEqualTo(TEST_CONTRACT_CODE);
    WxSignStatusNotifyResult valid = papService.parseSignStatusNotifyResult(toXml(params));
    assertThat(valid.getContractCode()).isEqualTo(TEST_CONTRACT_CODE);
    assertThat(valid.getContractId()).isEqualTo("test_contract_id");
    assertThat(valid.getChangeType()).isEqualTo("DELETE");
    assertThat(valid.getOperateTime()).isEqualTo("20240101120000");
    assertThat(valid.getContractTerminationMode()).isEqualTo(2);

    // Java 8 客户端使用修复前的支付 SDK JAR 编译，分别通过接口和实现类调用旧方法。
    String legacyClass = "yv66vgAAADQAGwoABQASCwATABQKAAUAFAcAFQcAFgEABjxpbml0PgEANShMY29tL2dpdGh1Yi9iaW5hcnl3YW5nL3d4cGF5L3NlcnZpY2UvV3hQYXlTZXJ2aWNlOylWAQAEQ29kZQEAD0xpbmVOdW1iZXJUYWJsZQEADWNhbGxJbnRlcmZhY2UBAIgoTGNvbS9naXRodWIvYmluYXJ5d2FuZy93eHBheS9zZXJ2aWNlL1d4RW50cnVzdFBhcFNlcnZpY2U7TGphdmEvbGFuZy9TdHJpbmc7KUxjb20vZ2l0aHViL2JpbmFyeXdhbmcvd3hwYXkvYmVhbi9yZXN1bHQvV3hTaWduUXVlcnlSZXN1bHQ7AQAKRXhjZXB0aW9ucwcAFwEADGNhbGxDb25jcmV0ZQEAkShMY29tL2dpdGh1Yi9iaW5hcnl3YW5nL3d4cGF5L3NlcnZpY2UvaW1wbC9XeEVudHJ1c3RQYXBTZXJ2aWNlSW1wbDtMamF2YS9sYW5nL1N0cmluZzspTGNvbS9naXRodWIvYmluYXJ5d2FuZy93eHBheS9iZWFuL3Jlc3VsdC9XeFNpZ25RdWVyeVJlc3VsdDsBAApTb3VyY2VGaWxlAQAbTGVnYWN5U2lnbk5vdGlmeUNhbGxlci5qYXZhDAAGAAcHABgMABkAGgEAFkxlZ2FjeVNpZ25Ob3RpZnlDYWxsZXIBAEBjb20vZ2l0aHViL2JpbmFyeXdhbmcvd3hwYXkvc2VydmljZS9pbXBsL1d4RW50cnVzdFBhcFNlcnZpY2VJbXBsAQA0Y29tL2dpdGh1Yi9iaW5hcnl3YW5nL3d4cGF5L2V4Y2VwdGlvbi9XeFBheUV4Y2VwdGlvbgEAN2NvbS9naXRodWIvYmluYXJ5d2FuZy93eHBheS9zZXJ2aWNlL1d4RW50cnVzdFBhcFNlcnZpY2UBABVwYXJzZVNpZ25Ob3RpZnlSZXN1bHQBAE8oTGphdmEvbGFuZy9TdHJpbmc7KUxjb20vZ2l0aHViL2JpbmFyeXdhbmcvd3hwYXkvYmVhbi9yZXN1bHQvV3hTaWduUXVlcnlSZXN1bHQ7ACEABAAFAAAAAAADAAEABgAHAAEACAAAAB4AAgACAAAABiortwABsQAAAAEACQAAAAYAAQAAAAgAAQAKAAsAAgAIAAAAIAACAAMAAAAIKyy5AAICALAAAAABAAkAAAAGAAEAAAAKAAwAAAAEAAEADQABAA4ADwACAAgAAAAeAAIAAwAAAAYrLLYAA7AAAAABAAkAAAAGAAEAAAANAAwAAAAEAAEADQABABAAAAACABE=";
    byte[] bytecode = Base64.getDecoder().decode(legacyClass);
    Class<?> callerClass = new ClassLoader(getClass().getClassLoader()) {
      Class<?> loadLegacyClass() {
        return defineClass(null, bytecode, 0, bytecode.length);
      }
    }.loadLegacyClass();
    WxEntrustPapServiceImpl caller = (WxEntrustPapServiceImpl) callerClass.getConstructor(WxPayService.class)
      .newInstance(this.wxPayService);
    WxSignQueryResult interfaceResult = (WxSignQueryResult) callerClass
      .getMethod("callInterface", WxEntrustPapService.class, String.class).invoke(caller, caller, toXml(params));
    WxSignQueryResult concreteResult = (WxSignQueryResult) callerClass
      .getMethod("callConcrete", WxEntrustPapServiceImpl.class, String.class).invoke(caller, caller, toXml(params));
    assertThat(interfaceResult.getContractCode()).isEqualTo(TEST_CONTRACT_CODE);
    assertThat(concreteResult.getContractCode()).isEqualTo(TEST_CONTRACT_CODE);
    assertThat(caller.parseSignStatusNotifyResult(toXml(params)).getChangeType()).isEqualTo("DELETE");

    params.remove("sign");
    params.remove("contract_termination_mode");
    params.put("change_type", "ADD");
    params.put("sign", SignUtils.createSign(params, WxPayConstants.SignType.MD5, TEST_MCH_KEY, new String[0]));
    valid = papService.parseSignStatusNotifyResult(toXml(params));
    assertThat(valid.getChangeType()).isEqualTo("ADD");
    assertThat(valid.getContractTerminationMode()).isNull();
  }

  @Test
  public void testParseSignStatusNotifyResultUsesExistingImplementation() throws WxPayException {
    WxEntrustPapService papService = new WxEntrustPapServiceImpl(this.wxPayService) {
      @Override
      public WxSignQueryResult parseSignNotifyResult(String xmlData) throws WxPayException {
        if (xmlData.contains("rejected")) {
          throw new WxPayException("rejected");
        }
        return new WxSignQueryResult();
      }
    };

    assertThat(papService.parseSignStatusNotifyResult("<xml><change_type>ADD</change_type></xml>").getChangeType())
      .isEqualTo("ADD");
    assertThatThrownBy(() -> papService.parseSignStatusNotifyResult("<xml><rejected/></xml>"))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("rejected");
  }

  @Test
  public void testParseWithholdNotifyResultRequiresSignSupportsFailNotifyAndMasksSensitiveFields() throws Exception {
    WxEntrustPapService papService = new WxEntrustPapServiceImpl(this.wxPayService);
    Map<String, String> params = new LinkedHashMap<>();
    params.put("return_code", "SUCCESS");
    params.put("result_code", "SUCCESS");
    params.put("appid", TEST_APP_ID);
    params.put("mch_id", TEST_MCH_ID);
    params.put("nonce_str", TEST_NONCE_STR);
    params.put("openid", TEST_OPEN_ID);
    params.put("sub_openid", "sub_openid_secret");
    params.put("bank_type", "CFT_SECRET_BANK");
    params.put("total_fee", "100");
    params.put("cash_fee", "100");
    params.put("trade_state", "SUCCESS");
    params.put("transaction_id", TEST_TRANSACTION_ID);
    params.put("out_trade_no", TEST_OUT_TRADE_NO);
    params.put("time_end", "20240101120000");
    params.put("contract_id", "Wx15463511252015071056489715");

    // 缺失签名拒绝
    assertThatThrownBy(() -> papService.parseWithholdNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("伪造的通知");

    // 非法签名拒绝
    params.put("sign", "INVALID_SIGN_VALUE");
    assertThatThrownBy(() -> papService.parseWithholdNotifyResult(toXml(params)))
      .isInstanceOf(WxPayException.class);

    // 扣款成功验签+敏感字段脱敏
    params.put("sign", SignUtils.createSign(params, WxPayConstants.SignType.MD5, TEST_MCH_KEY, new String[0]));
    WxWithholdNotifyResult success = papService.parseWithholdNotifyResult(toXml(params));
    assertThat(success.getContractId()).isEqualTo("Wx15463511252015071056489715");
    assertThat(success.getOpenId()).isEqualTo(TEST_OPEN_ID);
    assertThat(success.getSubOpenId()).isEqualTo("sub_openid_secret");
    assertThat(success.toString()).doesNotContain(TEST_OPEN_ID);
    assertThat(success.toString()).doesNotContain("sub_openid_secret");
    assertThat(success.toString()).doesNotContain("CFT_SECRET_BANK");

    // 扣款失败通知（result_code=FAIL）合法验签应正常返回失败详情，支持 HMAC-SHA256
    String hmacKey = "test_mch_key_1234567890abcdef1234";
    WxPayConfig hmacConfig = new WxPayConfig();
    hmacConfig.setAppId(TEST_APP_ID);
    hmacConfig.setMchId(TEST_MCH_ID);
    hmacConfig.setMchKey(hmacKey);
    WxPayService hmacPayService = new WxPayServiceImpl();
    hmacPayService.setConfig(hmacConfig);
    WxEntrustPapService hmacPapService = new WxEntrustPapServiceImpl(hmacPayService);

    Map<String, String> failParams = new LinkedHashMap<>();
    failParams.put("return_code", "SUCCESS");
    failParams.put("result_code", "FAIL");
    failParams.put("err_code", "NOTENOUGH");
    failParams.put("err_code_des", "余额不足");
    failParams.put("appid", TEST_APP_ID);
    failParams.put("mch_id", TEST_MCH_ID);
    failParams.put("sub_appid", "wxsubappid");
    failParams.put("sub_mch_id", "1900000109");
    failParams.put("nonce_str", TEST_NONCE_STR);
    failParams.put("out_trade_no", TEST_OUT_TRADE_NO);
    failParams.put("contract_id", "Wx15463511252015071056489715");
    failParams.put("extra_reserved_field", "ext_val");
    failParams.put("sign", SignUtils.createSign(failParams, WxPayConstants.SignType.HMAC_SHA256, hmacKey, new String[0]));
    WxWithholdNotifyResult failNotify = hmacPapService.parseWithholdNotifyResult(toXml(failParams), WxPayConstants.SignType.HMAC_SHA256);
    assertThat(failNotify.getResultCode()).isEqualTo("FAIL");
    assertThat(failNotify.getErrCode()).isEqualTo("NOTENOUGH");
    assertThat(failNotify.getSubMchId()).isEqualTo("1900000109");
    assertThat(failNotify.toMap()).containsEntry("extra_reserved_field", "ext_val");
  }

  private Map<String, String> buildBaseOrderNotifyParams(String returnCode) {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("appid", TEST_APP_ID);
    params.put("mch_id", TEST_MCH_ID);
    params.put("nonce_str", TEST_NONCE_STR);
    params.put("openid", TEST_OPEN_ID);
    params.put("out_trade_no", TEST_OUT_TRADE_NO);
    params.put("result_code", "SUCCESS");
    if (returnCode != null) {
      params.put("return_code", returnCode);
    }
    params.put("total_fee", "1");
    params.put("trade_type", "JSAPI");
    params.put("transaction_id", TEST_TRANSACTION_ID);
    return params;
  }

  private String toXml(Map<String, String> params) {
    StringBuilder xml = new StringBuilder("<xml>");
    for (Map.Entry<String, String> entry : params.entrySet()) {
      xml.append("<").append(entry.getKey()).append(">")
        .append(entry.getValue())
        .append("</").append(entry.getKey()).append(">");
    }
    xml.append("</xml>");
    return xml.toString();
  }
}
