package me.chanjar.weixin.cp.bean.kf;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获取客服帐号列表-结果
 *
 * @author Fu  created on  2022/1/19 19:13
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "accountList")
@NoArgsConstructor
public class WxCpKfAccountListResp extends WxCpBaseResp {

  private static final long serialVersionUID = -1317201649692262217L;

  /**
   * 帐号信息列表
   */
  @SerializedName("account_list")
  private List<AccountListDTO> accountList;

  /**
   * The type Account list dto.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "avatar")
  @NoArgsConstructor
  public static class AccountListDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 客服帐号ID
     */
    @SerializedName("open_kfid")
    private String openKfid;

    /**
     * 客服名称
     */
    @SerializedName("name")
    private String name;

    /**
     * 客服头像URL
     */
    @SerializedName("avatar")
    private String avatar;

    /**
     * 当前调用接口的应用身份，是否有该客服账号的管理权限（编辑客服账号信息、分配会话和收发消息）。组件应用不返回此字段
     */
    @SerializedName("manage_privilege")
    private Boolean hasManagePrivilege;
  }

  /**
   * From json wx cp kf account list resp.
   *
   * @param json the json
   * @return the wx cp kf account list resp
   */
  public static WxCpKfAccountListResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpKfAccountListResp.class);
  }
}
