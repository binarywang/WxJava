package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.json.WxBooleanTypeAdapter;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 上下游企业详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainCorpInfoResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("corp_name")
  private String corpName;

  /** 1未验证、2已验证、3已认证。 */
  @SerializedName("qualification_status")
  private Integer qualificationStatus;

  @SerializedName("custom_id")
  private String customId;

  @SerializedName("groupid")
  private Long groupId;

  @SerializedName("is_joined")
  @JsonAdapter(WxBooleanTypeAdapter.class)
  private Boolean joined;
}
