package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 个人升级版小程序转正任务。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaBetaUpgradeResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 转正任务ID。 */
  @SerializedName("taskid")
  private String taskId;

  /** 仅供试用小程序管理员打开的认证链接。 */
  @SerializedName("authorize_url")
  private String authorizeUrl;

  /** 任务状态，0生成任务，12创建成功。 */
  @SerializedName("status")
  private Integer status;

  @Override
  public String toString() {
    return "WxOpenMaBetaUpgradeResult(status=" + status + ")";
  }
}
