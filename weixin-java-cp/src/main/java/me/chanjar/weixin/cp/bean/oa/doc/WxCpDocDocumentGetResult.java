package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取文档数据响应（/cgi-bin/wedoc/document/get）.
 * 官方文档: https://developer.work.weixin.qq.com/document/path/101161
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocDocumentGetResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 文档版本.
   */
  @SerializedName("version")
  private Long version;

  /**
   * 文档内容根节点.
   */
  @SerializedName("document")
  private Node document;

  public static WxCpDocDocumentGetResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDocDocumentGetResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 构成文档内容的节点.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Node implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String TYPE_DOCUMENT = "Document";
    public static final String TYPE_MAIN_STORY = "MainStory";
    public static final String TYPE_SECTION = "Section";
    public static final String TYPE_PARAGRAPH = "Paragraph";
    public static final String TYPE_TABLE = "Table";
    public static final String TYPE_TABLE_ROW = "TableRow";
    public static final String TYPE_TABLE_CELL = "TableCell";
    public static final String TYPE_TEXT = "Text";
    public static final String TYPE_DRAWING = "Drawing";

    /**
     * 起始位置.
     */
    @SerializedName("begin")
    private Long begin;

    /**
     * 结束位置.
     */
    @SerializedName("end")
    private Long end;

    /**
     * 节点属性.
     */
    @SerializedName("property")
    private Property property;

    /**
     * 节点类型：Document / MainStory / Section / Paragraph / Table / TableRow / TableCell / Text / Drawing.
     */
    @SerializedName("type")
    private String type;

    /**
     * 子节点列表.
     */
    @SerializedName("children")
    private List<Node> children;

    /**
     * 文本内容，当节点类型为 Text 时有效.
     */
    @SerializedName("text")
    private String text;
  }

  /**
   * 节点属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Property implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("section_property")
    private SectionProperty sectionProperty;

    @SerializedName("paragraph_property")
    private ParagraphProperty paragraphProperty;

    @SerializedName("run_property")
    private RunProperty runProperty;

    @SerializedName("table_property")
    private TableProperty tableProperty;

    @SerializedName("table_row_property")
    private TableRowProperty tableRowProperty;

    @SerializedName("table_cell_property")
    private TableCellProperty tableCellProperty;

    @SerializedName("drawing_property")
    private DrawingProperty drawingProperty;
  }

  /**
   * Section 属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class SectionProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("page_size")
    private PageSize pageSize;

    @SerializedName("page_margins")
    private PageMargins pageMargins;
  }

  /**
   * 页面大小.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class PageSize implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("width")
    private Double width;

    @SerializedName("height")
    private Double height;

    /**
     * 页面方向：PAGE_ORIENTATION_UNSPECIFIED / PAGE_ORIENTATION_PORTRAIT / PAGE_ORIENTATION_LANDSCAPE.
     */
    @SerializedName("orientation")
    private String orientation;
  }

  /**
   * 页边距.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class PageMargins implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("top")
    private Double top;

    @SerializedName("right")
    private Double right;

    @SerializedName("bottom")
    private Double bottom;

    @SerializedName("left")
    private Double left;
  }

  /**
   * 段落属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ParagraphProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("number_property")
    private NumberProperty numberProperty;

    @SerializedName("spacing")
    private Spacing spacing;

    @SerializedName("indent")
    private Indent indent;

    @SerializedName("alignment_type")
    private String alignmentType;

    @SerializedName("text_direction")
    private String textDirection;
  }

  /**
   * 段落编号属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class NumberProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("nesting_level")
    private Long nestingLevel;

    @SerializedName("number_id")
    private String numberId;
  }

  /**
   * 段落间距.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Spacing implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("before")
    private Double before;

    @SerializedName("after")
    private Double after;

    @SerializedName("line")
    private Double line;

    @SerializedName("line_rule")
    private String lineRule;
  }

  /**
   * 段落缩进.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Indent implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("left")
    private Double left;

    @SerializedName("left_chars")
    private Long leftChars;

    @SerializedName("right")
    private Double right;

    @SerializedName("right_chars")
    private Long rightChars;

    @SerializedName("hanging")
    private Double hanging;

    @SerializedName("hanging_chars")
    private Long hangingChars;

    @SerializedName("first_line")
    private Double firstLine;

    @SerializedName("first_line_chars")
    private Long firstLineChars;
  }

  /**
   * 文本属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RunProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("font")
    private String font;

    @SerializedName("bold")
    private Boolean bold;

    @SerializedName("italics")
    private Boolean italics;

    @SerializedName("underline")
    private Boolean underline;

    @SerializedName("strike")
    private Boolean strike;

    @SerializedName("color")
    private String color;

    @SerializedName("spacing")
    private Double spacing;

    @SerializedName("size")
    private Double size;

    @SerializedName("shading")
    private Shading shading;

    @SerializedName("vertical_align")
    private String verticalAlign;

    @SerializedName("is_placeholder")
    private Boolean isPlaceholder;
  }

  /**
   * 文字阴影.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Shading implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("foreground_color")
    private String foregroundColor;

    @SerializedName("background_color")
    private String backgroundColor;
  }

  /**
   * 表格属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class TableProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("table_width")
    private TableWidth tableWidth;

    @SerializedName("horizontal_alignment_type")
    private String horizontalAlignmentType;

    @SerializedName("table_layout")
    private String tableLayout;
  }

  /**
   * 表格宽度.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class TableWidth implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("width")
    private Double width;

    @SerializedName("type")
    private String type;
  }

  /**
   * 表格行属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class TableRowProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("is_header")
    private Boolean isHeader;
  }

  /**
   * 表格单元属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class TableCellProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("table_cell_borders")
    private Borders tableCellBorders;

    @SerializedName("vertical_alignment")
    private String verticalAlignment;
  }

  /**
   * 表格单元边界属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Borders implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("top")
    private BorderProperty top;

    @SerializedName("left")
    private BorderProperty left;

    @SerializedName("bottom")
    private BorderProperty bottom;

    @SerializedName("right")
    private BorderProperty right;
  }

  /**
   * 边界属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class BorderProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("color")
    private String color;

    @SerializedName("width")
    private Long width;
  }

  /**
   * Drawing 属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class DrawingProperty implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("inline_keyword")
    private Inline inlineKeyword;

    @SerializedName("anchor")
    private Anchor anchor;

    @SerializedName("is_placeholder")
    private Boolean isPlaceholder;
  }

  /**
   * Drawing 类型中的内联实体.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Inline implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("picture")
    private InlinePicture picture;

    @SerializedName("addon")
    private InlineAddon addon;
  }

  /**
   * 内联图片内容.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class InlinePicture implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("uri")
    private String uri;

    @SerializedName("relative_rect")
    private RelativeRect relativeRect;

    @SerializedName("shape")
    private ShapeProperties shape;
  }

  /**
   * 裁剪范围.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RelativeRect implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("left")
    private Long left;

    @SerializedName("top")
    private Long top;

    @SerializedName("right")
    private Long right;

    @SerializedName("bottom")
    private Long bottom;
  }

  /**
   * 形状属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ShapeProperties implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("transform")
    private Transform2D transform;
  }

  /**
   * 图片变换属性.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Transform2D implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("extent")
    private PositiveSize2D extent;

    @SerializedName("rotation")
    private Integer rotation;
  }

  /**
   * 边框尺寸.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class PositiveSize2D implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("cx")
    private Integer cx;

    @SerializedName("cy")
    private Integer cy;
  }

  /**
   * 内联插件信息.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class InlineAddon implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("addon_id")
    private String addonId;

    @SerializedName("addon_source")
    private String addonSource;
  }

  /**
   * Drawing 类型中的浮动实体.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Anchor implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("picture")
    private AnchorPicture picture;
  }

  /**
   * 浮动图片内容.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AnchorPicture implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("uri")
    private String uri;

    @SerializedName("relative_rect")
    private RelativeRect relativeRect;

    @SerializedName("shape")
    private ShapeProperties shape;

    @SerializedName("position_horizontal")
    private PositionHorizontal positionHorizontal;

    @SerializedName("position_vertical")
    private PositionVertical positionVertical;

    @SerializedName("wrap_none")
    private Boolean wrapNone;

    /**
     * 四周型环绕（官方示例为布尔值，字段说明为 WrapSquare 对象，保留 JsonElement 以兼容两种格式）.
     */
    @SerializedName("wrap_square")
    private JsonElement wrapSquare;

    @SerializedName("wrap_top_and_bottom")
    private Boolean wrapTopAndBottom;

    @SerializedName("behind_doc")
    private Boolean behindDoc;

    @SerializedName("allow_overlap")
    private Boolean allowOverlap;

    /**
     * 当 wrap_square 为 WrapSquare 对象时按对象解析，否则返回 null.
     *
     * @return WrapSquare 对象或 null
     */
    public WrapSquare getWrapSquareObject() {
      if (this.wrapSquare != null && this.wrapSquare.isJsonObject()) {
        return WxCpGsonBuilder.create().fromJson(this.wrapSquare, WrapSquare.class);
      }
      return null;
    }

    /**
     * 当 wrap_square 为布尔值时返回布尔值，否则返回 null.
     *
     * @return 布尔值或 null
     */
    public Boolean getWrapSquareFlag() {
      if (this.wrapSquare != null && this.wrapSquare.isJsonPrimitive()
          && this.wrapSquare.getAsJsonPrimitive().isBoolean()) {
        return this.wrapSquare.getAsBoolean();
      }
      return null;
    }
  }

  /**
   * 水平位置.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class PositionHorizontal implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("pos_offset")
    private Integer posOffset;

    @SerializedName("relative_from")
    private String relativeFrom;
  }

  /**
   * 竖直位置.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class PositionVertical implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("pos_offset")
    private Integer posOffset;

    @SerializedName("relative_from")
    private String relativeFrom;
  }

  /**
   * 四周环绕文字类型.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class WrapSquare implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("wrap_text")
    private String wrapText;
  }
}
