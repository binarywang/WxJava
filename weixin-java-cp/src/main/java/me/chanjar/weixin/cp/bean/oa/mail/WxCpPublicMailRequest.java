package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 公共邮箱及使用权限，默认不创建客户端专用密码。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpPublicMailRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 创建时必填的邮箱地址。 */
  @SerializedName("email")
  private String email;

  /** 创建时必填，最多64个字符或32个汉字。 */
  @SerializedName("name")
  private String name;

  @SerializedName("userid_list")
  private WxCpMailList<String> userIdList;

  @SerializedName("department_list")
  private WxCpMailList<Long> departmentList;

  @SerializedName("tag_list")
  private WxCpMailList<Long> tagList;

  /** 1表示明确要求创建客户端专用密码，默认0。 */
  @SerializedName("create_auth_code")
  private Integer createAuthCode;

  /** 仅创建客户端专用密码时有效。 */
  @SerializedName("auth_code_info")
  private AuthCodeInfo authCodeInfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AuthCodeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 可选备注，最多128个UTF-8字节。 */
    @SerializedName("remark")
    private String remark;
  }

  /** 仅更新时设置，最多5个有效企业邮箱，单个长度6至64字节。传空列表清空，省略保留原值。 */
  @SerializedName("alias_list")
  private WxCpMailList<String> aliasList;
}
