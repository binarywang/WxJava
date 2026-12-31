package me.chanjar.weixin.cp.bean.external.contact;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 检查用户是否配置了客户联系功能使用权限响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96312">检查用户是否配置了客户联系功能使用权限</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"authorized", "unauthorized"})
public class WxCpCheckFollowUserResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 有客户联系使用权限的成员与部门.
   */
  @SerializedName("authorized")
  private Scope authorized;

  /**
   * 无客户联系使用权限的成员与部门.
   */
  @SerializedName("unauthorized")
  private Scope unauthorized;

  public static WxCpCheckFollowUserResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpCheckFollowUserResult.class);
  }

  /**
   * 权限检查结果明细.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"userid", "partyid"})
  public static class Scope implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("userid")
    private List<String> userid;

    @SerializedName("partyid")
    private List<Long> partyid;
  }
}
