package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 查询文件防泄漏操作记录请求参数。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityFileOperRecordRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 开始时间（Unix时间戳，秒）。 */
  @SerializedName("start_time")
  private Long startTime;

  /** 结束时间（Unix时间戳，秒，与start_time跨度不超过14天）。 */
  @SerializedName("end_time")
  private Long endTime;

  /** 需要查询的文件操作者userid列表，单次最多100个。 */
  @SerializedName("userid_list")
  private List<String> userIdList;

  /** 操作类型与来源过滤条件。 */
  @SerializedName("operation")
  private Operation operation;

  /** 分页游标，第一次调用可不填。 */
  @SerializedName("cursor")
  private String cursor;

  /** 限制返回的条数，最多设置为1000。 */
  @SerializedName("limit")
  private Integer limit;

  /** 文件操作类型与来源。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Operation implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 操作类型（如101上传、103下载等）。 */
    @SerializedName("type")
    private Integer type;

    /** 操作来源（如401聊天、404微盘等）。 */
    @SerializedName("source")
    private Integer source;
  }
}
