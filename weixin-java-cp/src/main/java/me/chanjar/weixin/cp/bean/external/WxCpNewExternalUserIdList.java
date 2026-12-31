package me.chanjar.weixin.cp.bean.external;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 企业客户微信unionid的升级 - 企业客户external_userid列表
 *
 * @author Mr.Pan  created on  2021/11/18
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "items")
public class WxCpNewExternalUserIdList extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("items")
  private List<NewExternalUserIdInfo> items;

  /**
   * The type New external user id info.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"externalUserId", "newExternalUserId"})
  public static class NewExternalUserIdInfo implements Serializable {
    private static final long serialVersionUID = 8846290993790709261L;

    /**
     * 外部联系人id
     */
    @SerializedName("external_userid")
    private String externalUserId;

    /**
     * 新外部联系人id
     */
    @SerializedName("new_external_userid")
    private String newExternalUserId;

  }

  /**
   * From json wx cp new external user id list.
   *
   * @param json the json
   * @return the wx cp new external user id list
   */
  public static WxCpNewExternalUserIdList fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpNewExternalUserIdList.class);
  }
}
