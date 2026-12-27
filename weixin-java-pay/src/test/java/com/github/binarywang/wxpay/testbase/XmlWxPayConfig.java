package com.github.binarywang.wxpay.testbase;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import com.github.binarywang.wxpay.config.WxPayConfig;

/**
 * The type Xml wx pay config.
 */
@WxXmlAlias("xml")
public class XmlWxPayConfig extends WxPayConfig {
  private String openid;

  /**
   * Gets openid.
   *
   * @return the openid
   */
  public String getOpenid() {
    return openid;
  }

  /**
   * Sets openid.
   *
   * @param openid the openid
   */
  public void setOpenid(String openid) {
    this.openid = openid;
  }

  @Override
  public boolean isUseSandboxEnv() {
    //沙箱环境不成熟，有问题无法使用，暂时屏蔽掉
    //return true;
    return false;
  }
}
