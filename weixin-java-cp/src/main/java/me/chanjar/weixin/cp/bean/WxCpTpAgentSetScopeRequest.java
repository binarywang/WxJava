package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 设置授权应用可见范围请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/90583">设置授权应用可见范围</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@Accessors(chain = true)
public class WxCpTpAgentSetScopeRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 授权方应用id.
   */
  @SerializedName("agentid")
  private Integer agentId;

  /**
   * 应用可见范围（成员），未填则清空成员列表.
   */
  @SerializedName("allow_user")
  private List<String> allowUser;

  /**
   * 应用可见范围（部门），未填则清空部门列表.
   */
  @SerializedName("allow_party")
  private List<Integer> allowParty;

  /**
   * 应用可见范围（标签），未填则清空标签列表.
   */
  @SerializedName("allow_tag")
  private List<Integer> allowTag;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
