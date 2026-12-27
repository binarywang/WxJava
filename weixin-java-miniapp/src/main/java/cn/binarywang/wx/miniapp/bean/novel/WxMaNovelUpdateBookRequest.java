package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/** 编辑小说作品的请求。除作品 ID 外仅设置待修改字段。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelUpdateBookRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 作品名。 */
  private String title;

  /** 作品简介。 */
  private String intro;

  /** 封面图临时素材 ID。 */
  @SerializedName("cover_media_id")
  private String coverMediaId;

  /** 作者名。 */
  private String author;

  /** 一级类型 ID。 */
  @SerializedName("first_category_id")
  private Integer firstCategoryId;

  /** 二级类型 ID。 */
  @SerializedName("second_category_id")
  private Integer secondCategoryId;

  /** 三级类型 ID。 */
  @SerializedName("third_category_id")
  private Integer thirdCategoryId;

  /** 完结状态。1 为连载，2 为完结。 */
  @SerializedName("complete_status")
  private Integer completeStatus;

  /** 章节排序方式。0 为追加，1 为按 seq 递增。 */
  @SerializedName("chapter_order_method")
  private Integer chapterOrderMethod;

  /** 自定义信息，最多 128 字节。 */
  @SerializedName("custom_info")
  private String customInfo;

  /** 题材关键词，最多 3 项。 */
  @SerializedName("keyword_list")
  private List<String> keywordList;

  /** 作品正文中的精彩片段，400 至 1000 字。 */
  @SerializedName("awesome_paragraph")
  private String awesomeParagraph;

  /** 按预期顺序传入的全部章节 ID。 */
  @SerializedName("chapter_id_list")
  private List<String> chapterIdList;

  /** 为 true 时应用分卷列表，为 false 时清除分卷，省略时保留分卷。 */
  @SerializedName("need_volume")
  private Boolean needVolume;

  /** 按从前到后顺序传入分卷，范围为包含两端的章节索引。 */
  @SerializedName("volume_list")
  private List<WxMaNovelVolume> volumeList;

  /** 是否更新题材关键词。 */
  @SerializedName("update_keyword")
  private Boolean updateKeyword;
}
