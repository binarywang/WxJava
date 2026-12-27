package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 小程序异步上传任务及其执行结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaAsyncCommitResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 提交后返回的任务ID。 */
  @SerializedName("task_id")
  private String taskId;

  /** 查询时返回，0成功，1运行中，2失败。 */
  @SerializedName("status")
  private Integer status;
}
