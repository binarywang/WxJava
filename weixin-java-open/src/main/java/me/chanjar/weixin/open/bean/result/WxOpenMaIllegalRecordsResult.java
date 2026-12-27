package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 小程序违规处罚记录。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaIllegalRecordsResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  @SerializedName("records")
  private List<IllegalRecord> records;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class IllegalRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 违规处罚记录ID。 */
    @SerializedName("illegal_record_id")
    private String illegalRecordId;

    /** 处罚时间，以秒计。 */
    @SerializedName("create_time")
    private Long createTime;

    /** 违规原因。 */
    @SerializedName("illegal_reason")
    private String illegalReason;

    /** 违规内容。 */
    @SerializedName("illegal_content")
    private String illegalContent;

    /** 规则链接。 */
    @SerializedName("rule_url")
    private String ruleUrl;

    /** 规则名称。 */
    @SerializedName("rule_name")
    private String ruleName;

    /** 整改指引。 */
    @SerializedName("case_url")
    private String caseUrl;
  }

  @Override
  public String toString() {
    return "WxOpenMaIllegalRecordsResult(errcode=" + errcode + ")";
  }
}
