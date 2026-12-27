package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 分页获取小说作品的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelListBookRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 分页大小，1 至 100，默认 100。 */
  private Integer limit;

  /** 分页起始偏移。作品超过 10 万时使用 lastId。 */
  private Integer offset;

  /** 数字游标。首次传 0，其余传上次返回值。与 offset 同时存在时由微信优先使用游标。 */
  @SerializedName("last_id")
  private Long lastId;

  /** 为 true 时查询编辑版，为 false 或省略时查询发布版。 */
  @SerializedName("need_edited_data")
  private Boolean needEditedData;
}
