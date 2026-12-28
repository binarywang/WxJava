package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 会议录制共享配置。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRecordSharing implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 关闭共享时不可同时设置其他选项，原设置不会保留。 */
  @SerializedName("enable_sharing")
  private Boolean enableSharing;

  /** 0登录，1企业，2参会者，3全部，4审批，5微信特邀。 */
  @SerializedName("sharing_auth_type")
  private Integer sharingAuthType;

  /** 启用密码时必须传入密码。 */
  @SerializedName("enable_password")
  private Boolean enablePassword;

  @SerializedName("password")
  private String password;

  /** 启用有效期时必须指定到期时间。 */
  @SerializedName("enable_sharing_expire")
  private Boolean enableSharingExpire;

  /** 到期Unix毫秒。 */
  @SerializedName("sharing_expire")
  private Long sharingExpire;

  /** 是否允许下载。 */
  @SerializedName("allow_download")
  private Boolean allowDownload;
}
