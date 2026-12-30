package me.chanjar.weixin.cp.bean.oa.journal;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 批量获取汇报记录单号响应（/cgi-bin/oa/journal/get_record_list）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/93393">批量获取汇报记录单号</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString
@EqualsAndHashCode(callSuper = true)
public class WxCpJournalRecordListResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 汇报记录 id 列表.
   */
  @SerializedName("journaluuid_list")
  private List<String> journalUuidList;

  /**
   * 下一次拉取游标.
   */
  @SerializedName("next_cursor")
  private Long nextCursor;

  /**
   * 0 代表还有数据，1 代表已无数据.
   */
  @SerializedName("endflag")
  private Integer endFlag;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpJournalRecordListResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpJournalRecordListResult.class);
  }
}
