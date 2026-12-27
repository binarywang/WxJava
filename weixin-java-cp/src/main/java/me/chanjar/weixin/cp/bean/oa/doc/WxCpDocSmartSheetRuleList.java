package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 智能表格全员或额外权限规则。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetRuleList extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("rule_list")
  private List<Rule> ruleList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Rule implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("rule_id")
    private Long ruleId;

    /** 1全员权限，2成员额外权限。 */
    @SerializedName("type")
    private Integer type;

    @SerializedName("name")
    private String name;

    @SerializedName("priv_list")
    private List<WxCpDocSmartSheetPrivilege> privList;
  }
}
