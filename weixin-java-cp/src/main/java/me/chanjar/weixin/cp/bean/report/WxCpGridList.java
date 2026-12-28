package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 网格层级及管理员、成员列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridList extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("grid_list")
  private List<Grid> gridList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Grid implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("grid_id")
    private String gridId;

    @SerializedName("grid_name")
    private String gridName;

    @SerializedName("grid_parent_id")
    private String gridParentId;

    @SerializedName("grid_admin")
    private List<String> gridAdmin;

    @SerializedName("grid_member")
    private List<String> gridMember;
  }
}
