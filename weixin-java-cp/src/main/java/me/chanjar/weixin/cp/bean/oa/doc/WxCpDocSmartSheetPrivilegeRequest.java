package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 更新智能表格子表权限。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetPrivilegeRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 智能表格ID，必填。 */
  @SerializedName("docid")
  private String docId;

  /** 必填，1全员权限，2成员额外权限。 */
  @SerializedName("type")
  private Integer type;

  /** 更新成员额外权限时必填。 */
  @SerializedName("rule_id")
  private Long ruleId;

  /** 仅成员额外权限可修改名称。 */
  @SerializedName("name")
  private String name;

  /** 待更新的子表权限。 */
  @SerializedName("priv_list")
  private List<WxCpDocSmartSheetPrivilege> privList;
}
