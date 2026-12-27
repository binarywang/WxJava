package com.github.binarywang.wxpay.bean.result;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.w3c.dom.Document;

import java.io.Serializable;

/**
 * <pre>
 * 关闭订单结果对象类
 * Created by Binary Wang on 2016-10-27.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@WxXmlAlias("xml")
public class WxPayOrderCloseResult extends BaseWxPayResult implements Serializable {
  private static final long serialVersionUID = 800873502890274834L;
  /**
   * 业务结果描述
   */
  @WxXmlAlias("result_msg")
  private String resultMsg;

  /**
   * 从XML结构中加载额外的熟悉
   *
   * @param d Document
   */
  @Override
  protected void loadXml(Document d) {
    resultMsg = readXmlString(d, "result_msg");
  }

}
