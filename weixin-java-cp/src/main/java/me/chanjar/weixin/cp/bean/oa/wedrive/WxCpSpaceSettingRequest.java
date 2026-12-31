package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;

/**
 * 权限管理请求.
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "userId")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxCpSpaceSettingRequest implements Serializable {
  private static final long serialVersionUID = -4960239393895754138L;

  /**
   * 保留原 6 参构造重载，确保向后兼容.
   */
  public WxCpSpaceSettingRequest(String userId, String spaceId, Boolean enableWatermark, Boolean addMemberOnlyAdmin,
                                 Boolean enableShareUrl, Boolean shareUrlNoApprove,
                                 Integer shareUrlNoApproveDefaultAuth) {
    this.userId = userId;
    this.spaceId = spaceId;
    this.enableWatermark = enableWatermark;
    this.addMemberOnlyAdmin = addMemberOnlyAdmin;
    this.enableShareUrl = enableShareUrl;
    this.shareUrlNoApprove = shareUrlNoApprove;
    this.shareUrlNoApproveDefaultAuth = shareUrlNoApproveDefaultAuth;
  }

  @SerializedName("userid")
  private String userId;

  @SerializedName("spaceid")
  private String spaceId;

  @SerializedName("enable_watermark")
  private Boolean enableWatermark;

  @SerializedName("enable_confidential_mode")
  private Boolean enableConfidentialMode;

  @SerializedName("add_member_only_admin")
  private Boolean addMemberOnlyAdmin;

  @SerializedName("enable_share_url")
  private Boolean enableShareUrl;

  @SerializedName("share_url_no_approve")
  private Boolean shareUrlNoApprove;

  @SerializedName("share_url_no_approve_default_auth")
  private Integer shareUrlNoApproveDefaultAuth;

  @SerializedName("default_file_scope")
  private Integer defaultFileScope;

  @SerializedName("ban_share_external")
  private Boolean banShareExternal;

  /**
   * From json wx cp space setting request.
   *
   * @param json the json
   * @return the wx cp space setting request
   */
  public static WxCpSpaceSettingRequest fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpSpaceSettingRequest.class);
  }

  /**
   * To json string.
   *
   * @return the string
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

}
