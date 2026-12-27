package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.open.bean.ma.WxOpenMaAppealMaterial;

/** 小程序申诉记录。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaAppealRecordsResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  @SerializedName("records")
  private List<AppealRecord> records;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AppealRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 申诉单ID。 */
    @SerializedName("appeal_record_id")
    private Long appealRecordId;

    /** 申诉时间，以秒计。 */
    @SerializedName("appeal_time")
    private Long appealTime;

    /** 申诉次数。 */
    @SerializedName("appeal_count")
    private Integer appealCount;

    /** 来源，0用户，1服务商。 */
    @SerializedName("appeal_from")
    private Integer appealFrom;

    /** 1处理中，2不通过，3通过，4撤销。 */
    @SerializedName("appeal_status")
    private Integer appealStatus;

    /** 审核时间，以秒计。 */
    @SerializedName("audit_time")
    private Long auditTime;

    /** 审核结果理由。 */
    @SerializedName("audit_reason")
    private String auditReason;

    /** 处罚原因描述。 */
    @SerializedName("punish_description")
    private String punishDescription;

    /** 违规及申诉材料。 */
    @SerializedName("materials")
    private List<Material> materials;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Material implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlAlias("illegal_material")
    @SerializedName("illegal_material")
    private IllegalMaterial illegalMaterial;

    @WxXmlAlias("appeal_material")
    @SerializedName("appeal_material")
    private WxOpenMaAppealMaterial appealMaterial;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class IllegalMaterial implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 违规内容。 */
    @WxXmlAlias("content")
    @SerializedName("content")
    private String content;

    /** 违规链接。 */
    @WxXmlAlias("content_url")
    @SerializedName("content_url")
    private String contentUrl;
  }

  @Override
  public String toString() {
    return "WxOpenMaAppealRecordsResult(errcode=" + errcode + ")";
  }
}
