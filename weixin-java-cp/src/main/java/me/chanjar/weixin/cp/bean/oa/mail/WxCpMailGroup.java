package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 邮件群组，成员列表和发信权限分别设置。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMailGroup extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 群组邮箱。 */
  @SerializedName("groupid")
  private String groupId;

  /** 群组名称，最长200字节。 */
  @SerializedName("groupname")
  private String groupName;

  /** 成员的biz_mail。 */
  @SerializedName("email_list")
  private WxCpMailList<String> emailList;

  @SerializedName("tag_list")
  private WxCpMailList<Long> tagList;

  @SerializedName("department_list")
  private WxCpMailList<Long> departmentList;

  /** 子群组邮箱。 */
  @SerializedName("group_list")
  private WxCpMailList<String> groupList;

  /** 0企业成员、1任何人、2组内成员、3自定义成员。 */
  @SerializedName("allow_type")
  private Integer allowType;

  @SerializedName("allow_emaillist")
  private WxCpMailList<String> allowEmailList;

  @SerializedName("allow_departmentlist")
  private WxCpMailList<Long> allowDepartmentList;

  @SerializedName("allow_taglist")
  private WxCpMailList<Long> allowTagList;
}
