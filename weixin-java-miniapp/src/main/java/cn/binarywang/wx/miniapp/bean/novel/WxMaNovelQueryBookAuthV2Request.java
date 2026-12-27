package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/** 按游标查询账户或指定作品授权的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelQueryBookAuthV2Request implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 授权查询方向。0 或省略为授出，1 为收到。 */
  private Integer type;

  /** 分页大小，最多 100 条。 */
  private Integer count;

  /** 分页游标，首页省略或传空字符串。 */
  private String cursor;

  /** 指定授权方；bookIds 非空时优先使用 bookIds。 */
  @SerializedName("grantor_appid")
  private String grantorAppid;

  /** 指定小说 ID，最多 30 项。 */
  @SerializedName("book_ids")
  private List<String> bookIds;
}
