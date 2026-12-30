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
 * 微盘获取文件权限信息响应（/cgi-bin/wedrive/get_file_permission）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97891">获取文件权限信息</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWeDriveFilePermissionResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("share_range")
  private ShareRange shareRange;

  @SerializedName("secure_setting")
  private SecureSetting secureSetting;

  @SerializedName("inherit_father_auth")
  private InheritFatherAuth inheritFatherAuth;

  @SerializedName("member_list")
  private List<MemberAuth> memberList;

  @SerializedName("file_member_list")
  private List<MemberAuth> fileMemberList;

  @SerializedName("co_auth_list")
  private List<MemberAuth> coAuthList;

  @SerializedName("watermark")
  private Watermark watermark;

  public static WxCpWeDriveFilePermissionResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpWeDriveFilePermissionResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 文件分享范围设置.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ShareRange implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("enable_corp_internal")
    private Boolean enableCorpInternal;

    @SerializedName("corp_internal_auth")
    private Integer corpInternalAuth;

    @SerializedName("enable_corp_external")
    private Boolean enableCorpExternal;

    @SerializedName("corp_external_auth")
    private Integer corpExternalAuth;

    @SerializedName("corp_internal_approve_only_by_admin")
    private Boolean corpInternalApproveOnlyByAdmin;

    @SerializedName("corp_external_approve_only_by_admin")
    private Boolean corpExternalApproveOnlyByAdmin;
  }

  /**
   * 文件安全配置.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class SecureSetting implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("enable_readonly_copy")
    private Boolean enableReadonlyCopy;

    @SerializedName("modify_only_by_admin")
    private Boolean modifyOnlyByAdmin;

    @SerializedName("enable_readonly_comment")
    private Boolean enableReadonlyComment;

    @SerializedName("ban_share_external")
    private Boolean banShareExternal;
  }

  /**
   * 从父路径继承的权限信息.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class InheritFatherAuth implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("auth_list")
    private List<MemberAuth> authList;

    @SerializedName("inherit")
    private Boolean inherit;
  }

  /**
   * 成员/部门权限条目.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class MemberAuth implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 成员类型：1 个人，2 部门.
     */
    @SerializedName("type")
    private Integer type;

    @SerializedName("userid")
    private String userid;

    @SerializedName("departmentid")
    private Long departmentId;

    @SerializedName("auth")
    private Integer auth;
  }

  /**
   * 水印设置.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Watermark implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("text")
    private String text;

    @SerializedName("margin_type")
    private Integer marginType;

    @SerializedName("show_visitor_name")
    private Boolean showVisitorName;

    @SerializedName("force_by_admin")
    private Boolean forceByAdmin;

    @SerializedName("show_text")
    private Boolean showText;

    @SerializedName("force_by_space_admin")
    private Boolean forceBySpaceAdmin;
  }
}
