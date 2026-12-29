package cn.binarywang.wx.miniapp.bean.cloud;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 云开发通用上报接口请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cloudbase/others/api_cloudbasereportapi.html">云开发上报接口</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxCloudReportRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 上报动作（必填）：sendSmsTask（发送短信）、openH5（H5 打开）。 */
  @SerializedName("report_action")
  private String reportAction;

  /** 环境 ID（传 null 时默认使用配置中的云环境 ID）。 */
  @SerializedName("env_id")
  private String envId;

  /** 活动 ID（必填）。 */
  @SerializedName("activity_id")
  private String activityId;

  /** 任务 ID（reportAction 为 sendSmsTask 时必填）。 */
  @SerializedName("task_id")
  private String taskId;

  /** 下发手机号数量（reportAction 为 sendSmsTask 时必填）。 */
  @SerializedName("phone_count")
  private String phoneCount;

  /** 渠道 ID，云开发 CMS 使用 _cms_sms_（reportAction 为 openH5 时必填）。 */
  @SerializedName("channel_id")
  private String channelId;

  /** 会话 ID（reportAction 为 openH5 时必填）。 */
  @SerializedName("session_id")
  private String sessionId;
}
