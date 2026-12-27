package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 新增或更新门店的审核信息。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreChangeResult extends WxMpStoreMiniResult {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private Data data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Data implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("audit_id")
    private Long auditId;

    /** 更新时1表示需要审核。 */
    @SerializedName("has_audit_id")
    private Integer hasAuditId;
  }
}
