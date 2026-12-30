package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获取应用权限详情响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99052">获取应用权限详情</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpAgentPermissions extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 应用的权限列表.
   */
  @SerializedName("app_permissions")
  private List<String> appPermissions;

  /**
   * 应用权限的扩展信息（存在二次授权且有时效时返回）.
   */
  @SerializedName("app_permissions_ext")
  private List<PermissionExt> appPermissionsExt;

  /**
   * 从 JSON 解析应用权限详情.
   *
   * @param json 响应 JSON
   * @return 应用权限详情
   */
  public static WxCpTpAgentPermissions fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpAgentPermissions.class);
  }

  /**
   * 应用权限扩展信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class PermissionExt implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 权限名称.
     */
    @SerializedName("permission_name")
    private String permissionName;

    /**
     * 秒级时间戳，权限过期时间，不会过期则为0.
     */
    @SerializedName("expire_time")
    private Long expireTime;
  }
}
