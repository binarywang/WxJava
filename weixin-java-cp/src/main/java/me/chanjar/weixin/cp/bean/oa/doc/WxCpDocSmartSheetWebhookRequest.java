package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 智能表格工作表 Webhook 添加/更新记录请求（/cgi-bin/wedoc/smartsheet/webhook）.
 * 官方文档: https://developer.work.weixin.qq.com/document/path/101240, https://developer.work.weixin.qq.com/document/path/101241
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetWebhookRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 需要添加的记录的具体内容组成的列表（添加记录时必填）.
   */
  @SerializedName("add_records")
  private List<AddRecord> addRecords;

  /**
   * 需要更新的记录组成的列表（更新记录时必填）.
   */
  @SerializedName("update_records")
  private List<UpdateRecord> updateRecords;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 单条待添加记录.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AddRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 记录的具体内容，key 为字段 ID，value 对应各类字段单元格值.
     */
    @SerializedName("values")
    private Map<String, Object> values;

    /**
     * 设置指定字段 ID 的单元格值.
     *
     * @param fieldId 字段 ID
     * @param value   单元格值（String / Double / Boolean / List 等官方支持格式）
     * @return 当前 AddRecord 实例
     */
    public AddRecord putValue(String fieldId, Object value) {
      if (this.values == null) {
        this.values = new LinkedHashMap<>();
      }
      this.values.put(fieldId, value);
      return this;
    }
  }

  /**
   * 单条待更新记录.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class UpdateRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 记录 ID，必填.
     */
    @SerializedName("record_id")
    private String recordId;

    /**
     * 记录的具体内容，key 为字段 ID，value 对应各类字段单元格值.
     */
    @SerializedName("values")
    private Map<String, Object> values;

    /**
     * 设置指定字段 ID 的单元格值.
     *
     * @param fieldId 字段 ID
     * @param value   单元格值（String / Double / Boolean / List 等官方支持格式）
     * @return 当前 UpdateRecord 实例
     */
    public UpdateRecord putValue(String fieldId, Object value) {
      if (this.values == null) {
        this.values = new LinkedHashMap<>();
      }
      this.values.put(fieldId, value);
      return this;
    }
  }

  /**
   * 文本类型字段的单元格值（完整模式）.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CellTextValue implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String TYPE_TEXT = "text";
    public static final String TYPE_URL = "url";

    /**
     * 内容类型：text（文本）或 url（链接）.
     */
    @SerializedName("type")
    private String type;

    /**
     * 单元格文本内容.
     */
    @SerializedName("text")
    private String text;

    /**
     * 当 type 为 url 时，表示链接跳转 url.
     */
    @SerializedName("link")
    private String link;
  }

  /**
   * 图片类型字段的单元格值.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CellImageValue implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 图片标题.
     */
    @SerializedName("title")
    private String title;

    /**
     * 图片内容的 base64 编码.
     */
    @SerializedName("image_base64")
    private String imageBase64;
  }

  /**
   * 文件/附件类型字段的单元格值.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CellAttachmentValue implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 文件名.
     */
    @SerializedName("name")
    private String name;

    /**
     * 文件内容的 base64 编码.
     */
    @SerializedName("file_base64")
    private String fileBase64;
  }

  /**
   * 成员类型字段的单元格值（userid 模式）.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CellUserValue implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 成员 userid.
     */
    @SerializedName("user_id")
    private String userId;
  }

  /**
   * 链接类型字段的单元格值.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CellUrlValue implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 链接显示文本.
     */
    @SerializedName("text")
    private String text;

    /**
     * 链接跳转 url.
     */
    @SerializedName("link")
    private String link;
  }

  /**
   * 单选/多选字段的选项值.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Option implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 选项颜色（新增选项时填写）.
     */
    @SerializedName("style")
    private Integer style;

    /**
     * 选项内容.
     */
    @SerializedName("text")
    private String text;
  }

  /**
   * 地理位置类型字段的单元格值.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CellLocationValue implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 位置来源（目前填 1，表示腾讯地图）.
     */
    @SerializedName("source_type")
    private Long sourceType;

    /**
     * 地点 ID.
     */
    @SerializedName("id")
    private String id;

    /**
     * 纬度.
     */
    @SerializedName("latitude")
    private String latitude;

    /**
     * 经度.
     */
    @SerializedName("longitude")
    private String longitude;

    /**
     * 地点名称.
     */
    @SerializedName("title")
    private String title;
  }

  /**
   * 关联类型字段的单元格值（对象数组模式）.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CellReferenceValue implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 被关联表的记录 ID.
     */
    @SerializedName("record_id")
    private String recordId;
  }
}
