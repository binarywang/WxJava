package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 上下游对接规则。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainRule implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 上游可联系的部门或成员，至少指定一种。 */
  @SerializedName("owner_corp_range")
  private OwnerRange ownerCorpRange;

  /** 下游适用的分组或企业，至少指定一种。 */
  @SerializedName("member_corp_range")
  private MemberRange memberCorpRange;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class OwnerRange implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("departmentids")
    private List<String> departmentIds;

    @SerializedName("userids")
    private List<String> userIds;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class MemberRange implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("groupids")
    private List<String> groupIds;

    @SerializedName("corpids")
    private List<String> corpIds;
  }
}
