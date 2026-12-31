package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import lombok.*;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 新建空间请求.
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"userId", "spaceName", "authInfo"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxCpSpaceCreateRequest implements Serializable {
  private static final long serialVersionUID = -4960239393895754138L;

  /**
   * 保留原 3 参构造重载，确保向后兼容.
   */
  public WxCpSpaceCreateRequest(String userId, String spaceName, List<AuthInfo> authInfo) {
    this.userId = userId;
    this.spaceName = spaceName;
    this.authInfo = authInfo;
  }

  @SerializedName("userid")
  private String userId;

  @SerializedName("space_name")
  private String spaceName;

  @SerializedName("auth_info")
  private List<AuthInfo> authInfo;

  /**
   * 区分创建空间类型，0：普通（目前只支持0）.
   */
  @SerializedName("space_sub_type")
  private Integer spaceSubType;

  /**
   * The type Auth info.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "userId")
  public static class AuthInfo implements Serializable {
    private static final long serialVersionUID = -4960239393895754598L;

    @SerializedName("type")
    private Integer type;

    @SerializedName("departmentid")
    private Integer departmentId;

    @SerializedName("auth")
    private Integer auth;

    @SerializedName("userid")
    private String userId;

    /**
     * From json auth info.
     *
     * @param json the json
     * @return the auth info
     */
    public static AuthInfo fromJson(String json) {
      return WxCpGsonBuilder.create().fromJson(json, AuthInfo.class);
    }

    /**
     * To json string.
     *
     * @return the string
     */
    public String toJson() {
      return WxCpGsonBuilder.create().toJson(this);
    }

  }

  /**
   * From json wx cp space create request.
   *
   * @param json the json
   * @return the wx cp space create request
   */
  public static WxCpSpaceCreateRequest fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpSpaceCreateRequest.class);
  }

  /**
   * To json string.
   *
   * @return the string
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

}
