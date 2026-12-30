package me.chanjar.weixin.cp.bean.oa.journal;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 批量获取汇报记录单号请求（/cgi-bin/oa/journal/get_record_list）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/93393">批量获取汇报记录单号</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString
@EqualsAndHashCode
public class WxCpJournalRecordListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 开始时间（Unix 时间戳，单位秒）（必填）.
   */
  @SerializedName("starttime")
  private Long startTime;

  /**
   * 结束时间（Unix 时间戳，单位秒，与 starttime 间隔不超过一个月）（必填）.
   */
  @SerializedName("endtime")
  private Long endTime;

  /**
   * 游标，首次请求传 0，非首次请求携带上一次返回的 next_cursor（必填）.
   */
  @SerializedName("cursor")
  private Long cursor;

  /**
   * 拉取条数，最多 100（必填）.
   */
  @SerializedName("limit")
  private Integer limit;

  /**
   * 过滤条件列表（选填）.
   */
  @SerializedName("filters")
  private List<FilterItem> filters;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 汇报过滤条件.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class FilterItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 过滤键：creator（提单人）、department（所在部门）、template_id（模板 ID），不多于 256 字节.
     */
    @SerializedName("key")
    private String key;

    /**
     * 过滤值，不多于 256 字节.
     */
    @SerializedName("value")
    private String value;
  }
}
