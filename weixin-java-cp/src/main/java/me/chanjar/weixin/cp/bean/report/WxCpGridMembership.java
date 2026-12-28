package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 成员管理和参与的网格，两个列表可包含相同的网格。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridMembership extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("manage_grids")
  private List<Grid> manageGrids;

  @SerializedName("joined_grids")
  private List<Grid> joinedGrids;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Grid implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("grid_id")
    private String gridId;

    @SerializedName("grid_name")
    private String gridName;
  }
}
