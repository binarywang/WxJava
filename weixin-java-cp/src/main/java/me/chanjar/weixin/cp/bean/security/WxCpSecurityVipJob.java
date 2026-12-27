package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 安全管理高级功能账号批量任务。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityVipJob extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("jobid")
  private String jobId;

  /** 不可见或无法识别的成员。 */
  @SerializedName("invalid_userid_list")
  private List<String> invalidUserIdList;
}
