package me.chanjar.weixin.cp.bean.devicedata;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 第三方应用写入或修改门禁通行规则响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96031">写入门禁通行规则</a>、
 * <a href="https://developer.work.weixin.qq.com/document/path/96221">修改门禁通行规则</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "invalidList")
public class WxCpAccessControlRuleResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 写入门禁规则成功后返回的规则 ID.
   */
  @SerializedName("rule_id")
  private String ruleId;

  /**
   * 非法的 open_userid 列表.
   */
  @SerializedName("invalid_list")
  private List<String> invalidList;

  public static WxCpAccessControlRuleResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpAccessControlRuleResult.class);
  }
}
