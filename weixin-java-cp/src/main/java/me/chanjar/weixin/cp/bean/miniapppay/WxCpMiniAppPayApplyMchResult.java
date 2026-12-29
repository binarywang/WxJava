package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 提交创建对外收款账户申请单返回结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayApplyMchResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 返回的具体错误信息。 */
  @SerializedName("error_description")
  private String errorDescription;
}
