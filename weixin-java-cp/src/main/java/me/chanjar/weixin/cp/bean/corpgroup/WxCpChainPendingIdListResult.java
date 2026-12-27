package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 上下游外部联系人对应的临时 ID。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainPendingIdListResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("result")
  private List<Mapping> result;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Mapping implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("external_userid")
    private String externalUserId;

    @SerializedName("pending_id")
    private String pendingId;
  }
}
