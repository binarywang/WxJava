package cn.binarywang.wx.miniapp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 附近地点提交结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaNearbyPoiResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private Data data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Data implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 审核单ID。 */
    @SerializedName("audit_id")
    private Long auditId;

    /** 附近地点ID。 */
    @SerializedName("poi_id")
    private Long poiId;

    /** 经营资质证件号。 */
    @SerializedName("related_credential")
    private String relatedCredential;
  }
}
