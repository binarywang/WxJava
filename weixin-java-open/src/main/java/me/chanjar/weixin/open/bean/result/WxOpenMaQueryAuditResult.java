package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * .
 *
 * @author yqx
 * created on  2018/10/3
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaQueryAuditResult extends WxOpenResult {
  private static final long serialVersionUID = 8022192589710319473L;

  /**
   * 审核编号.
   */
  @SerializedName("auditid")
  Long auditId;

  /**
   * 审核状态: 0-审核成功, 1-审核被拒绝, 2-审核中, 3-已撤回, 4-审核延后.
   */
  Integer status;

  /**
   * 审核失败原因.
   */
  String reason;
  /**
   * 当status=1，审核被拒绝时，会返回审核失败的小程序截图示例。 xxx丨yyy丨zzz是media_id可通过获取永久素材接口 拉取截图内容）.
   */
  @SerializedName(value = "screenshot", alternate = {"ScreenShot"})
  private String screenShot;
  /**
   * 审核版本
   */
  @SerializedName("user_version")
  private String userVersion;
  /**
   * 版本描述
   */
  @SerializedName("user_desc")
  private String userDesc;
  /**
   * 时间戳，提交审核的时间
   */
  @SerializedName("submit_audit_time")
  private Long submitAuditTime;
}
