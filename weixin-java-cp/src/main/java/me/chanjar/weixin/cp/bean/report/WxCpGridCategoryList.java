package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 网格事件分类，兼容响应示例 category_list 和字段表 cata_list。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridCategoryList extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName(value = "category_list", alternate = {"cata_list"})
  private List<Category> categoryList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("category_id")
    private String categoryId;

    @SerializedName("category_name")
    private String categoryName;

    @SerializedName("level")
    private Integer level;

    @SerializedName("parent_category_id")
    private String parentCategoryId;
  }
}
