package cn.binarywang.wx.miniapp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 用户反馈列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFeedbackListResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("list")
  private List<Feedback> list;

  /** 反馈总条数。 */
  @SerializedName("total_num")
  private Long totalNum;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Feedback implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("record_id")
    private Long recordId;

    @SerializedName("create_time")
    private Long createTime;

    @SerializedName("content")
    private String content;

    /** 手机或邮箱。 */
    @SerializedName("phone")
    private String phone;

    @SerializedName("openid")
    private String openId;

    @SerializedName("nickname")
    private String nickname;

    @SerializedName("head_url")
    private String headUrl;

    @SerializedName("type")
    private Integer type;

    /** 用于下载反馈图片的媒体标识。 */
    @SerializedName("mediaIds")
    private List<String> mediaIds;

    @SerializedName("systemInfo")
    private String systemInfo;
  }
}
