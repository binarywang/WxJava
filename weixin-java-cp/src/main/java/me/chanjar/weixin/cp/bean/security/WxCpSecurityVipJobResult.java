package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 安全管理高级功能账号批量任务结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityVipJobResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("job_result")
  private Result jobResult;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("succ_userid_list")
    private List<String> successUserIdList;

    @SerializedName("fail_userid_list")
    private List<String> failedUserIdList;
  }
}
