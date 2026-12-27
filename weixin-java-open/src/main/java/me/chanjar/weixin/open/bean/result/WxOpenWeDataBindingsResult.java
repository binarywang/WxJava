package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** We 分析用户绑定列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenWeDataBindingsResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  @SerializedName("info")
  private List<Binding> info;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Binding implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 服务商系统的用户标识。 */
    @SerializedName("uid")
    private String uid;

    /** 创建时间，Unix秒。 */
    @SerializedName("create_time")
    private Long createTime;

    /** 更新时间，Unix秒。 */
    @SerializedName("update_time")
    private Long updateTime;

    /** 微信昵称。 */
    @SerializedName("nickname")
    private String nickname;

    /** 头像地址。 */
    @SerializedName("head_url")
    private String headUrl;

    /** 是否绑定微信号。 */
    @SerializedName("is_bind")
    private Integer isBind;

    /** 用户权限集。 */
    @SerializedName("perm")
    private List<WxOpenWeDataPermission> perm;
  }

  @Override
  public String toString() {
    return "WxOpenWeDataBindingsResult(errcode=" + errcode + ")";
  }
}
