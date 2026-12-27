package me.chanjar.weixin.mp.bean.marketcode;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 按申请单号及偏移量、原始码或普通码地址三选一查询激活状态。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpMarketCodeQuery implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("application_id")
  private Long applicationId;

  @SerializedName("code_index")
  private Long codeIndex;

  @SerializedName("code")
  private String code;

  @SerializedName("code_url")
  private String codeUrl;
}
