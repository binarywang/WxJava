package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 异步导出进度和 Markdown 正文。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocExportResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("task_done")
  private Boolean taskDone;

  /** 仅在任务完成后返回。 */
  @SerializedName("content")
  private String content;
}
