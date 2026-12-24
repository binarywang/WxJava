package com.github.binarywang.wxpay.bean.request;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 测试 {@link BaseWxPayRequest} 中的金额转换方法.
 */
public class BaseWxPayRequestTest {

  @DataProvider
  public Object[][] yuanAndFen() {
    return new Object[][]{
      {"0", 0},
      {"0.01", 1},
      {"1", 100},
      {"1.00", 100},
      {"12.34", 1234},
      {"0.004", 0},
      {"0.005", 1},
      {"0.015", 2},
      {"0.0199", 2},
      {"1.005", 101},
      {"1.994", 199},
      {"1.995", 200},
      {"-1.005", -101},
    };
  }

  @Test(dataProvider = "yuanAndFen")
  public void testYuanToFen(String yuan, int fen) {
    assertThat(BaseWxPayRequest.yuanToFen(yuan)).isEqualTo(fen);
  }

  @Test(dataProvider = "yuanAndFen")
  public void testYuan2Fen(String yuan, int fen) {
    assertThat(BaseWxPayRequest.yuan2Fen(new BigDecimal(yuan))).isEqualTo(fen);
  }

  @Test(dataProvider = "yuanAndFen")
  public void testYuan2FenMatchesYuanToFen(String yuan, int fen) {
    assertThat(BaseWxPayRequest.yuan2Fen(new BigDecimal(yuan)))
      .isEqualTo(BaseWxPayRequest.yuanToFen(yuan));
  }

  @Test
  public void testFen2Yuan() {
    assertThat(BaseWxPayRequest.fen2Yuan(new BigDecimal(1))).isEqualByComparingTo("0.01");
    assertThat(BaseWxPayRequest.fen2Yuan(new BigDecimal(12345))).isEqualByComparingTo("123.45");
  }
}
