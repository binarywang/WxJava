package com.github.binarywang.wxpay.bean.entpay;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.w3c.dom.Document;

import java.io.Serializable;

/**
 * <pre>
 *  企业付款获取RSA加密公钥接口返回结果类
 *  Created by BinaryWang on 2017/12/20.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@WxXmlAlias("xml")
public class GetPublicKeyResult extends BaseWxPayResult  implements Serializable {
  private static final long serialVersionUID = -9150517427082709997L;

  /**
   * 商户号.
   */
  @WxXmlAlias("mch_id")
  private String mchId;

  /**
   * 密钥
   */
  @WxXmlAlias("pub_key")
  private String pubKey;

  @Override
  protected void loadXml(Document d) {
    mchId = readXmlString(d, "mch_id");
    pubKey = readXmlString(d, "pub_key");
  }
}
