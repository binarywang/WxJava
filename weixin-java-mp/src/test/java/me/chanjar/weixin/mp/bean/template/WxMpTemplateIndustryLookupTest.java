package me.chanjar.weixin.mp.bean.template;

import org.testng.annotations.Test;

import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertSame;

public class WxMpTemplateIndustryLookupTest {
  @Test
  public void testCodes() {
    for (WxMpTemplateIndustryEnum industry : WxMpTemplateIndustryEnum.values()) {
      assertSame(WxMpTemplateIndustryEnum.findByCode(industry.code), industry);
    }
    assertNull(WxMpTemplateIndustryEnum.findByCode(-1));
    assertNull(WxMpTemplateIndustryEnum.findByCode(Integer.MAX_VALUE));
  }

  @Test
  public void testPartialAndFirstMatch() {
    assertSame(WxMpTemplateIndustryEnum.findByClass("金融业", "基金理财"), WxMpTemplateIndustryEnum.FUND);
    assertSame(WxMpTemplateIndustryEnum.findByClass("IT科技", "电子"), WxMpTemplateIndustryEnum.E_COMMERCE);
    assertSame(WxMpTemplateIndustryEnum.findByClass("IT科技", ""), WxMpTemplateIndustryEnum.E_COMMERCE);
    assertNull(WxMpTemplateIndustryEnum.findByClass("IT科技", "银行"));
    assertNull(WxMpTemplateIndustryEnum.findByClass(null, null));
  }

  @Test(expectedExceptions = NullPointerException.class)
  public void testNullSecondaryWithKnownIndustry() {
    WxMpTemplateIndustryEnum.findByClass("金融业", null);
  }
}
