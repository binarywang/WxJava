package com.github.binarywang.wxpay.bean.result;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import org.w3c.dom.Document;

/** APP 预签约结果。实际签约状态以签约通知或查询为准。 */
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
@WxXmlAlias("xml")
public class WxAppEntrustResult extends BaseWxPayResult {
  private static final long serialVersionUID = 1L;

  /** 预签约 ID，有效期两小时。首次调起微信另有更短的时限。 */
  @WxXmlAlias("pre_entrustweb_id")
  private String preEntrustWebId;

  /** 返回时使用 WXLaunchMiniProgram 调起签约。 */
  @WxXmlAlias("miniprogram_username")
  private String miniProgramUsername;

  /** 原样传给移动端，保留完整的查询参数。 */
  @WxXmlAlias("miniprogram_path")
  private String miniProgramPath;

  @Override
  protected void loadXml(Document document) {
    preEntrustWebId = readXmlString(document, "pre_entrustweb_id");
    miniProgramUsername = readXmlString(document, "miniprogram_username");
    miniProgramPath = readXmlString(document, "miniprogram_path");
  }
}
