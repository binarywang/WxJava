package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/**
 * 批量确认或驳回可信设备申请返回结果。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityTrustDeviceBatchResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 操作成功的设备code列表。 */
  @SerializedName("success_list")
  private List<String> successList;

  /** 操作失败的设备code列表。 */
  @SerializedName("fail_list")
  private List<String> failList;
}
