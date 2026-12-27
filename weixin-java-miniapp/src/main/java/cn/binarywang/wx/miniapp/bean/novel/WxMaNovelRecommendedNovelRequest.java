package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/** 设置读后推荐小说的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelRecommendedNovelRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 平台类型。1 为 Android 付费小说，2 为 iOS 全文免费小说。 */
  @SerializedName("recmd_type")
  private Integer recmdType;

  /** 推荐的小说作品 ID，最多 300 项。传空数组清空同类推荐。 */
  @SerializedName("book_id_list")
  private List<String> bookIdList;
}
