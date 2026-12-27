package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 上下游分组列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainGroupResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("groups")
  private List<Group> groups;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Group implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("groupid")
    private Long groupId;

    @SerializedName("group_name")
    private String groupName;

    @SerializedName("parentid")
    private Long parentId;

    /** 父分组内的排序值，范围为无符号32位整数。 */
    @SerializedName("order")
    private Long order;
  }
}
