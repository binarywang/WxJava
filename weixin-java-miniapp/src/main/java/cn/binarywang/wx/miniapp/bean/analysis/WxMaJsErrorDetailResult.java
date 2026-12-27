package cn.binarywang.wx.miniapp.bean.analysis;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** JavaScript 错误详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaJsErrorDetailResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("success")
  private Boolean success;

  @SerializedName("openid")
  private String openId;

  @SerializedName("data")
  private List<ErrorDetail> data;

  @SerializedName("totalCount")
  private Long totalCount;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ErrorDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("Count")
    private String count;

    @SerializedName("sdkVersion")
    private String sdkVersion;

    @SerializedName("ClientVersion")
    private String clientVersion;

    @SerializedName("errorStackMd5")
    private String errorStackMd5;

    @SerializedName("TimeStamp")
    private String timestamp;

    @SerializedName("appVersion")
    private String appVersion;

    @SerializedName("errorMsgMd5")
    private String errorMsgMd5;

    @SerializedName("errorMsg")
    private String errorMsg;

    @SerializedName("errorStack")
    private String errorStack;

    @SerializedName("Ds")
    private String ds;

    @SerializedName("OsName")
    private String osName;

    @SerializedName("openId")
    private String openId;

    @SerializedName("pluginversion")
    private String pluginVersion;

    @SerializedName("appId")
    private String appId;

    @SerializedName("DeviceModel")
    private String deviceModel;

    @SerializedName("source")
    private String source;

    @SerializedName("route")
    private String route;

    @SerializedName("Uin")
    private String uin;

    @SerializedName("nickname")
    private String nickname;
  }
}
