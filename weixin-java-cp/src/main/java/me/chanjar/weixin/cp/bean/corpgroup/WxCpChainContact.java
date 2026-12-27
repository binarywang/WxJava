package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 待导入的上下游企业及其联系人。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainContact implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 企业名称。 */
  @SerializedName("corp_name")
  private String corpName;

  /** 新企业的分组路径，层级用斜杠分隔。 */
  @SerializedName("group_path")
  private String groupPath;

  /** 企业自定义标识。 */
  @SerializedName("custom_id")
  private String customId;

  @SerializedName("contact_info_list")
  private List<Contact> contactInfoList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Contact implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    /** 1成员、2负责人。 */
    @SerializedName("identity_type")
    private Integer identityType;

    /** 手机号，国际号码需包含加号和地区码。 */
    @SerializedName("mobile")
    private String mobile;

    /** 数字字符串，不含前导零，不能为11位或13位数字。 */
    @SerializedName("user_custom_id")
    private String userCustomId;
  }
}
