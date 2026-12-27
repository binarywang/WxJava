package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 可设置为小程序关注入口的公众号。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaMpLinkResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 总记录数。 */
  @SerializedName("total_num")
  private Integer totalNum;

  /** 可设置公众号。 */
  @SerializedName("biz_info_list")
  private List<Account> bizInfoList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 昵称。 */
    @SerializedName("nickname")
    private String nickname;

    /** 公众号AppID。 */
    @SerializedName("appid")
    private String appId;

    /** 头像地址。 */
    @SerializedName("headimg")
    private String headImg;
  }
}
