package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 上下游列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainListResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("chains")
  private List<Chain> chains;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Chain implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("chain_id")
    private String chainId;

    @SerializedName("chain_name")
    private String chainName;
  }
}
