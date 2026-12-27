package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.json.WxBooleanTypeAdapter;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 上下游分组下的企业。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainCorpListResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("group_corps")
  private List<Corp> groupCorps;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Corp implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("groupid")
    private Long groupId;

    @SerializedName("corpid")
    private String corpId;

    @SerializedName("corp_name")
    private String corpName;

    @SerializedName("custom_id")
    private String customId;

    @SerializedName("invite_userid")
    private String inviteUserId;

    @SerializedName("pending_corpid")
    private String pendingCorpId;

    @SerializedName("is_joined")
    @JsonAdapter(WxBooleanTypeAdapter.class)
    private Boolean joined;
  }
}
