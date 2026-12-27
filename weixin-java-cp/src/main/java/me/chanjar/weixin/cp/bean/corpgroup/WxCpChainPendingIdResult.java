package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 上下游未添加客户关联结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainPendingIdResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("pending_id")
  private String pendingId;
}
