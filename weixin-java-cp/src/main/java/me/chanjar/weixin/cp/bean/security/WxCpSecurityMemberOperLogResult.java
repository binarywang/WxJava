package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/**
 * 获取成员操作记录返回结果。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityMemberOperLogResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 是否还有下一页。 */
  @SerializedName("has_more")
  private Boolean hasMore;

  /** 下一页分页游标。 */
  @SerializedName("next_cursor")
  private String nextCursor;

  /** 成员操作记录列表。 */
  @SerializedName("record_list")
  private List<RecordItem> recordList;

  /** 单条成员操作记录。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RecordItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 操作时间（Unix时间戳）。 */
    @SerializedName("time")
    private Long time;

    /** 操作者userid。 */
    @SerializedName("userid")
    private String userId;

    /** 操作类型。 */
    @SerializedName("oper_type")
    private Integer operType;

    /** 相关数据详情。 */
    @SerializedName("detail_info")
    private String detailInfo;

    /** 操作者IP。 */
    @SerializedName("ip")
    private String ip;
  }
}
