package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 微盘新版获取空间信息响应（/cgi-bin/wedrive/new_space_info）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97878">获取空间信息</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWeDriveNewSpaceInfoResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 空间信息.
   */
  @SerializedName("space_info")
  private SpaceInfo spaceInfo;

  public static WxCpWeDriveNewSpaceInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpWeDriveNewSpaceInfoResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 空间信息主体.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class SpaceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("spaceid")
    private String spaceId;

    @SerializedName("space_name")
    private String spaceName;

    @SerializedName("auth_list")
    private AuthList authList;

    @SerializedName("space_sub_type")
    private Integer spaceSubType;

    @SerializedName("secure_setting")
    private SecureSetting secureSetting;
  }

  /**
   * 空间成员及权限列表.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AuthList implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("auth_info")
    private List<AuthInfo> authInfo;

    @SerializedName("quit_userid")
    private List<String> quitUserId;
  }

  /**
   * 单个成员/部门权限条目.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AuthInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 1 个人，2 部门.
     */
    @SerializedName("type")
    private Integer type;

    @SerializedName("userid")
    private String userid;

    @SerializedName("departmentid")
    private String departmentId;

    /**
     * 权限标识（如 1 仅下载、7 管理员等）.
     */
    @SerializedName("auth")
    private Integer auth;
  }

  /**
   * 空间安全设置.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class SecureSetting implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("enable_watermark")
    private Boolean enableWatermark;

    @SerializedName("add_member_only_admin")
    private Boolean addMemberOnlyAdmin;

    @SerializedName("enable_share_url")
    private Boolean enableShareUrl;

    @SerializedName("share_url_no_approve")
    private Boolean shareUrlNoApprove;

    @SerializedName("share_url_no_approve_default_auth")
    private Integer shareUrlNoApproveDefaultAuth;

    @SerializedName("enable_share_external")
    private Boolean enableShareExternal;

    @SerializedName("enable_share_external_admin")
    private Boolean enableShareExternalAdmin;

    @SerializedName("enable_space_add_external_member")
    private Boolean enableSpaceAddExternalMember;

    @SerializedName("enable_space_add_external_member_admin")
    private Boolean enableSpaceAddExternalMemberAdmin;

    @SerializedName("enable_confidential_mode")
    private Boolean enableConfidentialMode;

    @SerializedName("default_file_scope")
    private Integer defaultFileScope;

    @SerializedName("create_file_only_admin")
    private Boolean createFileOnlyAdmin;
  }
}
