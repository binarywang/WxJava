package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

/**
 * 编辑文档内容请求（/cgi-bin/wedoc/document/batch_update）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/97626">编辑文档内容</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocDocumentBatchUpdateRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 文档的 docid（必填）.
   */
  @SerializedName("docid")
  private String docId;

  /**
   * 文档版本，可通过获取文档数据接口获得（选填）.
   */
  @SerializedName("version")
  private Long version;

  /**
   * 批量更新请求列表，最多支持 30 个操作（必填）.
   */
  @SerializedName("requests")
  private List<UpdateRequest> requests;

  /**
   * 校验批量更新参数合法性.
   */
  public void validate() {
    if (StringUtils.isBlank(docId)) {
      throw new IllegalArgumentException("docId 不能为空");
    }
    if (requests == null || requests.isEmpty() || requests.size() > 30) {
      throw new IllegalArgumentException("requests 数量必须在 1 到 30 之间");
    }
    for (int i = 0; i < requests.size(); i++) {
      UpdateRequest req = requests.get(i);
      if (req == null) {
        throw new IllegalArgumentException("requests[" + i + "] 不能为空");
      }
      req.validate(i);
    }
  }

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 单个更新操作（每次仅可设置以下 8 种操作中的一种）.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class UpdateRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("replace_text")
    private ReplaceText replaceText;

    @SerializedName("insert_text")
    private InsertText insertText;

    @SerializedName("delete_content")
    private DeleteContent deleteContent;

    @SerializedName("insert_image")
    private InsertImage insertImage;

    @SerializedName("insert_page_break")
    private InsertPageBreak insertPageBreak;

    @SerializedName("insert_table")
    private InsertTable insertTable;

    @SerializedName("insert_paragraph")
    private InsertParagraph insertParagraph;

    @SerializedName("update_text_property")
    private UpdateTextProperty updateTextProperty;

    private void validate(int idx) {
      int count = 0;
      if (replaceText != null) {
        count++;
      }
      if (insertText != null) {
        count++;
      }
      if (deleteContent != null) {
        count++;
      }
      if (insertImage != null) {
        count++;
      }
      if (insertPageBreak != null) {
        count++;
      }
      if (insertTable != null) {
        count++;
      }
      if (insertParagraph != null) {
        count++;
      }
      if (updateTextProperty != null) {
        count++;
      }
      if (count != 1) {
        throw new IllegalArgumentException("requests[" + idx + "] 必须且只能设置一种更新操作");
      }
      if (replaceText != null) {
        if (replaceText.getText() == null) {
          throw new IllegalArgumentException("replace_text.text 不能为空");
        }
        validateRanges(replaceText.getRanges(), "replace_text.ranges");
      } else if (insertText != null) {
        if (insertText.getText() == null) {
          throw new IllegalArgumentException("insert_text.text 不能为空");
        }
        validateLocation(insertText.getLocation(), "insert_text.location");
      } else if (deleteContent != null) {
        validateRange(deleteContent.getRange(), "delete_content.range");
      } else if (insertImage != null) {
        if (StringUtils.isBlank(insertImage.getImageId())) {
          throw new IllegalArgumentException("insert_image.image_id 不能为空");
        }
        validateLocation(insertImage.getLocation(), "insert_image.location");
      } else if (insertPageBreak != null) {
        validateLocation(insertPageBreak.getLocation(), "insert_page_break.location");
      } else if (insertTable != null) {
        Integer rows = insertTable.getRows();
        Integer cols = insertTable.getCols();
        if (rows == null || rows < 1 || rows > 100 || cols == null || cols < 1 || cols > 60 || rows * cols > 1000) {
          throw new IllegalArgumentException("insert_table 行列数不合法（rows<=100, cols<=60, rows*cols<=1000）");
        }
        validateLocation(insertTable.getLocation(), "insert_table.location");
      } else if (insertParagraph != null) {
        validateLocation(insertParagraph.getLocation(), "insert_paragraph.location");
      } else if (updateTextProperty != null) {
        if (updateTextProperty.getTextProperty() == null) {
          throw new IllegalArgumentException("update_text_property.text_property 不能为空");
        }
        validateRanges(updateTextProperty.getRanges(), "update_text_property.ranges");
      }
    }

    private static void validateLocation(Location location, String field) {
      if (location == null || location.getIndex() == null || location.getIndex() < 0) {
        throw new IllegalArgumentException(field + ".index 不能为空且不能小于 0");
      }
    }

    private static void validateRange(Range range, String field) {
      if (range == null || range.getStartIndex() == null || range.getStartIndex() < 0
        || range.getLength() == null || range.getLength() < 0) {
        throw new IllegalArgumentException(field + " 的 start_index 与 length 不能为空且不能小于 0");
      }
    }

    private static void validateRanges(List<Range> ranges, String field) {
      if (ranges == null || ranges.isEmpty() || ranges.size() > 10) {
        throw new IllegalArgumentException(field + " 数量必须在 1 到 10 之间");
      }
      for (int i = 0; i < ranges.size(); i++) {
        validateRange(ranges.get(i), field + "[" + i + "]");
      }
    }
  }

  /**
   * 替换指定位置文本内容.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ReplaceText implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("text")
    private String text;

    @SerializedName("ranges")
    private List<Range> ranges;
  }

  /**
   * 在指定位置插入文本内容.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class InsertText implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("text")
    private String text;

    @SerializedName("location")
    private Location location;
  }

  /**
   * 删除指定位置内容.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class DeleteContent implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("range")
    private Range range;
  }

  /**
   * 在指定位置插入图片.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class InsertImage implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 图片 URL（通过上传图片接口获取或有效图片 URL）.
     */
    @SerializedName("image_id")
    private String imageId;

    @SerializedName("location")
    private Location location;

    @SerializedName("width")
    private Integer width;

    @SerializedName("height")
    private Integer height;
  }

  /**
   * 在指定位置插入分页符.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class InsertPageBreak implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("location")
    private Location location;
  }

  /**
   * 在指定位置插入表格.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class InsertTable implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("rows")
    private Integer rows;

    @SerializedName("cols")
    private Integer cols;

    @SerializedName("location")
    private Location location;
  }

  /**
   * 在指定位置插入段落.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class InsertParagraph implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("location")
    private Location location;
  }

  /**
   * 更新指定范围文本属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class UpdateTextProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("text_property")
    private TextProperty textProperty;

    @SerializedName("ranges")
    private List<Range> ranges;
  }

  /**
   * 文本样式属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class TextProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("bold")
    private Boolean bold;

    @SerializedName("color")
    private String color;

    @SerializedName("background_color")
    private String backgroundColor;
  }

  /**
   * 文档位置.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Location implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("index")
    private Integer index;
  }

  /**
   * 文档范围.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Range implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("start_index")
    private Integer startIndex;

    @SerializedName("length")
    private Integer length;
  }
}
