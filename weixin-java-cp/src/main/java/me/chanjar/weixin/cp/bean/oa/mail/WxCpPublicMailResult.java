package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 公共邮箱操作结果，请勿记录或转发原始响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpPublicMailResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 创建时返回的公共邮箱ID。 */
  @SerializedName("id")
  private Long id;

  /** 可选的客户端专用密码ID。 */
  @SerializedName("auth_code_id")
  private Long authCodeId;

  /** 仅在明确申请时返回一次，请妥善保存。 */
  @SerializedName("auth_code")
  private String authCode;
}
