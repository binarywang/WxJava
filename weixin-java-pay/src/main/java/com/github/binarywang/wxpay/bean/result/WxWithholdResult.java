package com.github.binarywang.wxpay.bean.result;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.w3c.dom.Document;

import java.io.Serializable;

/**
 * @author chenliang
 * created on  2021-08-02 5:39 下午
 *
 * <pre>
 *   委托扣款返回值
 * </pre>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString
@AllArgsConstructor
@NoArgsConstructor
@WxXmlAlias("xml")
public class WxWithholdResult extends BaseWxPayResult implements Serializable {

  private static final long serialVersionUID = 1L;


  /**
   * 临时字段
   */
  @WxXmlAlias("temp")
  private String temp;


  @Override
  protected void loadXml(Document d) {
    temp = readXmlString(d, "temp");
  }
}
