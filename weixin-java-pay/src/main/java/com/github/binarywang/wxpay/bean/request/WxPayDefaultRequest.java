package com.github.binarywang.wxpay.bean.request;


import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import java.util.Map;

/**
 * <pre>
 *  支付请求默认对象类
 *  Created by BinaryWang on 2017/6/18.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@WxXmlAlias("xml")
public class WxPayDefaultRequest extends BaseWxPayRequest {
  @Override
  protected void checkConstraints() {
    //do nothing
  }

  @Override
  protected boolean ignoreAppid() {
    return true;
  }

  @Override
  protected void storeMap(Map<String, String> map) {
  }
}
