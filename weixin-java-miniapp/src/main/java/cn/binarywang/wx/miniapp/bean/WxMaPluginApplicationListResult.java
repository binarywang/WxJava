package cn.binarywang.wx.miniapp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 插件使用方申请列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaPluginApplicationListResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("apply_list")
  private List<Application> applyList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Application implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("appid")
    private String appId;

    @SerializedName("status")
    private Integer status;

    @SerializedName("nickname")
    private String nickName;

    @SerializedName("headimgurl")
    private String headImgUrl;

    @SerializedName("reason")
    private String reason;

    @SerializedName("apply_url")
    private String applyUrl;

    @SerializedName("create_time")
    private String createTime;

    @SerializedName("categories")
    private List<Category> categories;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("first")
    private String first;

    @SerializedName("second")
    private String second;
  }
}
