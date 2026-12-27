package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 上下游已添加客户关联结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainExternalUserResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("external_userid_info")
  private List<ExternalUser> externalUserIdInfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ExternalUser implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("corpid")
    private String corpId;

    @SerializedName("external_userid")
    private String externalUserId;
  }
}
