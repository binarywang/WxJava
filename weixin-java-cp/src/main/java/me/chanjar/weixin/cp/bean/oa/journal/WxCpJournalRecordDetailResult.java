package me.chanjar.weixin.cp.bean.oa.journal;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取汇报记录详情响应（/cgi-bin/oa/journal/get_record_detail）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/93394">获取汇报记录详情</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString(exclude = "info")
@EqualsAndHashCode(callSuper = true)
public class WxCpJournalRecordDetailResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 汇报详情.
   */
  @SerializedName("info")
  private JournalInfo info;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpJournalRecordDetailResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpJournalRecordDetailResult.class);
  }

  /**
   * 汇报详情主体.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = {"applyData", "sysJournalData", "comments"})
  @EqualsAndHashCode
  public static class JournalInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("journal_uuid")
    private String journalUuid;

    @SerializedName("template_name")
    private String templateName;

    @SerializedName("template_id")
    private String templateId;

    @SerializedName("report_time")
    private Long reportTime;

    @SerializedName("submitter")
    private UserRef submitter;

    @SerializedName("receivers")
    private List<UserRef> receivers;

    @SerializedName("readed_receivers")
    private List<UserRef> readedReceivers;

    @SerializedName("apply_data")
    private ApplyData applyData;

    /**
     * “汇报”特殊模板富文本数据.
     */
    @SerializedName("sys_journal_data")
    private String sysJournalData;

    @SerializedName("comments")
    private List<CommentItem> comments;
  }

  /**
   * 成员引用.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class UserRef implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("userid")
    private String userId;
  }

  /**
   * 表单数据.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = "contents")
  @EqualsAndHashCode
  public static class ApplyData implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("contents")
    private List<ContentItem> contents;
  }

  /**
   * 表单字段项.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = "value")
  @EqualsAndHashCode
  public static class ContentItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("control")
    private String control;

    @SerializedName("id")
    private String id;

    @SerializedName("title")
    private List<TextItem> title;

    @SerializedName("value")
    private ContentValue value;
  }

  /**
   * 多语言/选项文本项.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class TextItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("text")
    private String text;

    @SerializedName("lang")
    private String lang;
  }

  /**
   * 控件值（覆盖文本、数字、金额、日期、选择、成员、部门、附件、明细、时长、位置、公式、家校、文档与微盘附件）.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = {"text", "location", "children", "files", "docs", "wedriveFiles"})
  @EqualsAndHashCode
  public static class ContentValue implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("text")
    private String text;

    @SerializedName("new_number")
    private String newNumber;

    @SerializedName("new_money")
    private String newMoney;

    @SerializedName("date")
    private DateValue date;

    @SerializedName("selector")
    private SelectorValue selector;

    @SerializedName("members")
    private List<UserRef> members;

    @SerializedName("departments")
    private List<DeptRef> departments;

    @SerializedName("tips")
    private JsonElement tips;

    @SerializedName("files")
    private List<FileRef> files;

    @SerializedName("children")
    private List<TableChild> children;

    @SerializedName("date_range")
    private DateRangeValue dateRange;

    @SerializedName("location")
    private LocationValue location;

    @SerializedName("formula")
    private FormulaValue formula;

    @SerializedName("students")
    private List<NameRef> students;

    @SerializedName("classes")
    private List<NameRef> classes;

    @SerializedName("docs")
    private List<DocRef> docs;

    @SerializedName("wedrive_files")
    private List<WeDriveFileRef> wedriveFiles;

    @SerializedName("stat_field")
    private JsonElement statField;

    @SerializedName("sum_field")
    private JsonElement sumField;

    @SerializedName("related_approval")
    private JsonElement relatedApproval;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class DateValue implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("type")
    private String type;

    @SerializedName("s_timestamp")
    private String sTimestamp;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class SelectorValue implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("type")
    private String type;

    @SerializedName("options")
    private List<SelectorOption> options;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class SelectorOption implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("key")
    private String key;

    @SerializedName("value")
    private List<TextItem> value;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class DeptRef implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("openapi_id")
    private String openApiId;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class FileRef implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("file_id")
    private String fileId;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = "list")
  @EqualsAndHashCode
  public static class TableChild implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("list")
    private List<ContentItem> list;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class DateRangeValue implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("type")
    private String type;

    @SerializedName("new_begin")
    private Long newBegin;

    @SerializedName("new_end")
    private Long newEnd;

    @SerializedName("new_duration")
    private Long newDuration;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = {"latitude", "longitude", "address"})
  @EqualsAndHashCode
  public static class LocationValue implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("latitude")
    private String latitude;

    @SerializedName("longitude")
    private String longitude;

    @SerializedName("title")
    private String title;

    @SerializedName("address")
    private String address;

    @SerializedName("time")
    private Long time;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class FormulaValue implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("value")
    private String value;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class NameRef implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = "docUrl")
  @EqualsAndHashCode
  public static class DocRef implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("docid")
    private String docId;

    @SerializedName("doc_url")
    private String docUrl;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class WeDriveFileRef implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("fileid")
    private String fileId;
  }

  /**
   * 汇报评论项.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = "content")
  @EqualsAndHashCode
  public static class CommentItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("commentid")
    private Long commentId;

    @SerializedName("tocommentid")
    private Long toCommentId;

    @SerializedName("comment_userinfo")
    private UserRef commentUserInfo;

    @SerializedName("content")
    private String content;

    @SerializedName("comment_time")
    private Long commentTime;
  }
}
