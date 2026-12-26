package com.github.binarywang.wxpay.bean.result;

import com.github.binarywang.wxpay.exception.WxPayException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

import static org.testng.Assert.*;

public class WxPayResultCompatibilityTest {
  @Test
  public void testDirectElementsAndRepeatedNames() {
    WxPayCommonResult result = new WxPayCommonResult();
    result.setXmlString("<xml>text<!--skip--><item>first</item><empty/>"
      + "<outer><inner>nested</inner><![CDATA[&]]></outer><item>last</item></xml>");
    Map<String, String> fields = result.toMap();
    assertEquals(fields.size(), 3);
    assertEquals(fields.get("empty"), "");
    assertEquals(fields.get("outer"), "nested&");
    assertEquals(fields.get("item"), "last");
    fields.clear();
    assertEquals(result.toMap().size(), 3);
  }

  @Test
  public void testDifferentRoot() {
    WxPayCommonResult result = new WxPayCommonResult();
    result.setXmlString("<other><item>ignored</item></other>");
    assertTrue(result.toMap().isEmpty());
  }

  @DataProvider
  public Object[][] resultTypes() {
    return new Object[][]{{new WxPayCommonResult()}, {new WxPayEntrustResult()}};
  }

  @Test(dataProvider = "resultTypes")
  public void testBusinessStatusAndExceptionFields(BaseWxPayResult result) throws WxPayException {
    result.setXmlString("<xml/>");
    result.checkResult(null, null, true);
    result.setReturnCode(" success ");
    result.setResultCode(" ");
    result.checkResult(null, null, true);
    result.setResultCode("FAIL");
    result.setErrCode("MOCK_ERROR");
    result.setErrCodeDes("test");
    result.checkResult(null, null, false);
    try {
      result.checkResult(null, null, true);
      fail("业务失败时应抛出异常");
    } catch (WxPayException expected) {
      assertEquals(expected.getResultCode(), "FAIL");
      assertEquals(expected.getErrCode(), "MOCK_ERROR");
      assertEquals(expected.getErrCodeDes(), "test");
    }
    result.setReturnCode("FAIL");
    result.setResultCode("SUCCESS");
    try {
      result.checkResult(null, null, true);
      fail("通信失败时应抛出异常");
    } catch (WxPayException expected) {
      assertEquals(expected.getReturnCode(), "FAIL");
    }
  }
}
