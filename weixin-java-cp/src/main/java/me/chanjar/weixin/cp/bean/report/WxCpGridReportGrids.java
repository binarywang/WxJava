package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 上报网格和负责人。 */
@Getter
@Setter
@ToString(exclude = "gridList")
@Accessors(chain = true)
public class WxCpGridReportGrids extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("grid_list")
  private List<Grid> gridList;

  @Getter
  @Setter
  @ToString(exclude = "gridAdmin")
  @Accessors(chain = true)
  public static class Grid implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("grid_id")
    private String gridId;

    @SerializedName("grid_name")
    private String gridName;

    /** 网格管理员的userid列表。 */
    @SerializedName("grid_admin")
    private List<String> gridAdmin;
  }
}
