package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 微盘高级功能账号分配或撤销结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWeDriveVipResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 操作成功的成员，分配时包括此前已分配的成员。 */
  @SerializedName("succ_userid_list")
  private List<String> successUserIdList;

  /** 操作失败的成员。 */
  @SerializedName("fail_userid_list")
  private List<String> failedUserIdList;
}
