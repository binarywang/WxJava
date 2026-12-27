package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 提交导出任务的结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocExportTaskResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("task_id")
  private String taskId;
}
