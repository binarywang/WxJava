package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 提交上下游联系人导入任务结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainImportResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 使用企业微信异步任务查询接口获取执行结果。 */
  @SerializedName("jobid")
  private String jobId;
}
