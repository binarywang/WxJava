package cn.binarywang.wx.miniapp.bean.scheme;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询小程序 Scheme 的请求参数。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaQuerySchemeRequest {
  /** 加密或明文 Scheme 码。查询剩余访问次数时可省略。 */
  private String scheme;

  /** 查询类型。0 为查询 Scheme 信息（默认），1 为查询当天剩余访问次数。 */
  @SerializedName("query_type")
  private Integer queryType;
}
