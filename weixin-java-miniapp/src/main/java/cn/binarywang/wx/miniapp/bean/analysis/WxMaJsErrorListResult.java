package cn.binarywang.wx.miniapp.bean.analysis;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** JavaScript 错误列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaJsErrorListResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("success")
  private Boolean success;

  @SerializedName("openid")
  private String openId;

  @SerializedName("data")
  private List<ErrorSummary> data;

  @SerializedName("totalCount")
  private Long totalCount;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ErrorSummary implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("errorMsgMd5")
    private String errorMsgMd5;

    @SerializedName("errorMsg")
    private String errorMsg;

    @SerializedName("uv")
    private Long uv;

    @SerializedName("pv")
    private Long pv;

    @SerializedName("errorStackMd5")
    private String errorStackMd5;

    @SerializedName("errorStack")
    private String errorStack;

    @SerializedName("pvPercent")
    private String pvPercent;

    @SerializedName("uvPercent")
    private String uvPercent;
  }
}
