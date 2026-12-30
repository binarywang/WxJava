package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 设置授权应用可见范围响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/90583">设置授权应用可见范围</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpAgentSetScopeResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 非法成员列表.
   */
  @SerializedName("invaliduser")
  private List<String> invalidUser;

  /**
   * 非法部门列表.
   */
  @SerializedName("invalidparty")
  private List<Integer> invalidParty;

  /**
   * 非法标签列表.
   */
  @SerializedName("invalidtag")
  private List<Integer> invalidTag;

  /**
   * 从 JSON 解析设置授权应用可见范围响应结果.
   *
   * @param json 响应 JSON
   * @return 设置授权应用可见范围响应结果
   */
  public static WxCpTpAgentSetScopeResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpAgentSetScopeResult.class);
  }
}
