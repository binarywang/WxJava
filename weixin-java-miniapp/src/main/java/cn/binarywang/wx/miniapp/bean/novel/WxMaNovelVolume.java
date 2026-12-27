package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 作品分卷及其覆盖的章节范围。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelVolume implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 分卷名。 */
  @SerializedName("volume_title")
  private String volumeTitle;

  /** 首章索引，从 0 开始。 */
  @SerializedName("start_index")
  private Integer startIndex;

  /** 末章索引，包含该章。 */
  @SerializedName("end_index")
  private Integer endIndex;
}
