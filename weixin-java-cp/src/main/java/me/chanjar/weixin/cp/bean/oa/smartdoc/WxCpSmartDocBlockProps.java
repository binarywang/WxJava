package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 智能文档内容块属性，按块类型选择对应字段。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocBlockProps implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("text_props")
  private Text textProps;

  @SerializedName("image_props")
  private Image imageProps;

  @SerializedName("file_props")
  private File fileProps;

  @SerializedName("link_props")
  private Link linkProps;

  @SerializedName("table_props")
  private Table tableProps;

  @SerializedName("view_props")
  private SheetView viewProps;

  @SerializedName("column_props")
  private Column columnProps;

  @SerializedName("highlight_props")
  private Highlight highlightProps;

  @SerializedName("code_props")
  private Code codeProps;

  @SerializedName("todo_props")
  private Todo todoProps;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Text implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("align")
    private Integer align;

    @SerializedName("text_align")
    private Integer textAlign;

    @SerializedName("block_color")
    private String blockColor;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Image implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("url")
    private String url;

    @SerializedName("width")
    private Double width;

    @SerializedName("height")
    private Double height;

    @SerializedName("stroke")
    private Boolean stroke;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class File implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("file_id")
    private String fileId;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Link implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("link_url")
    private String linkUrl;

    @SerializedName("link_name")
    private String linkName;

    @SerializedName("link_description")
    private String linkDescription;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Table implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("cell_positions")
    private List<Merge> cellPositions;

    @SerializedName("enable_row_header")
    private Boolean enableRowHeader;

    @SerializedName("enable_column_header")
    private Boolean enableColumnHeader;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Merge implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("start_cell")
    private Cell startCell;

    @SerializedName("end_cell")
    private Cell endCell;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Cell implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("row")
    private Integer row;

    @SerializedName("column")
    private Integer column;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class SheetView implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("doc_id")
    private String docId;

    @SerializedName("table_id")
    private String tableId;

    @SerializedName("view_id")
    private String viewId;

    @SerializedName("table_block_id")
    private String tableBlockId;

    @SerializedName("enable_table_title")
    private Boolean enableTableTitle;

    @SerializedName("enable_add_row")
    private Boolean enableAddRow;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Column implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 范围为2至4。 */
    @SerializedName("column_num")
    private Integer columnNum;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Highlight implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("background_image_url")
    private String backgroundImageUrl;

    @SerializedName("extend_background")
    private Boolean extendBackground;

    @SerializedName("block_color")
    private String blockColor;

    @SerializedName("border_color")
    private String borderColor;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Code implements Serializable {
    private static final long serialVersionUID = 1L;

    /** CodeLanguage原始值。 */
    @SerializedName("code_language")
    private JsonElement codeLanguage;

    @SerializedName("code_wrap")
    private Boolean codeWrap;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Todo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("checked")
    private Boolean checked;
  }
}
