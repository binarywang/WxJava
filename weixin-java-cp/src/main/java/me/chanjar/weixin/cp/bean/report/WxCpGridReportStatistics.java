package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 巡查上报分类统计。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridReportStatistics extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("dashboard_list")
  private List<Category> dashboardList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("category_id")
    private String categoryId;

    @SerializedName("category_name")
    private String categoryName;

    /** 1为一级、2为二级。 */
    @SerializedName("category_level")
    private Integer categoryLevel;

    @SerializedName("total_case")
    private Long totalCase;

    @SerializedName("total_solved")
    private Long totalSolved;

    /** 0为其他、1为有效分类。 */
    @SerializedName("category_type")
    private Integer categoryType;
  }
}
