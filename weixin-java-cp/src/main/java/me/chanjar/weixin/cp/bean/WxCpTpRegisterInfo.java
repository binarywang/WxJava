package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;

/**
 * 查询注册状态返回结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/90582">查询注册状态</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "contactSync")
public class WxCpTpRegisterInfo extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 企业的corpid.
   */
  @SerializedName("corpid")
  private String corpId;

  /**
   * 通讯录迁移的凭证信息（仅当注册推广包开启通讯录迁移接口时返回）.
   */
  @SerializedName("contact_sync")
  private ContactSync contactSync;

  /**
   * 授权管理员的信息.
   */
  @SerializedName("auth_user_info")
  private AuthUserInfo authUserInfo;

  /**
   * 用户自定义的状态值.
   */
  @SerializedName("state")
  private String state;

  /**
   * 推广包ID.
   */
  @SerializedName("template_id")
  private String templateId;

  /**
   * 从 JSON 解析查询注册状态结果.
   *
   * @param json 响应 JSON
   * @return 查询注册状态结果
   */
  public static WxCpTpRegisterInfo fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpRegisterInfo.class);
  }

  /**
   * 通讯录迁移的凭证信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "accessToken")
  public static class ContactSync implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 通讯录api接口调用凭证，有全部通讯录读写权限.
     */
    @SerializedName("access_token")
    private String accessToken;

    /**
     * access_token凭证的有效时间（秒）.
     */
    @SerializedName("expires_in")
    private Integer expiresIn;
  }

  /**
   * 授权管理员信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class AuthUserInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 授权管理员的userid.
     */
    @SerializedName("userid")
    private String userId;
  }
}
