package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 门店小程序类目与资质要求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreCategoryResult extends WxMpStoreMiniResult {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private Data data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Data implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("all_category_info")
    private CategoryInfo allCategoryInfo;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CategoryInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("categories")
    private List<Category> categories;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("id")
    private Integer id;

    @SerializedName("name")
    private String name;

    @SerializedName("level")
    private Integer level;

    @SerializedName("father")
    private Integer father;

    @SerializedName("children")
    private List<Integer> children;

    /** 1表示需要相关证件。 */
    @SerializedName("sensitive_type")
    private Integer sensitiveType;

    @SerializedName("scene")
    private Integer scene;

    @SerializedName("qualify")
    private Qualification qualify;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Qualification implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("exter_list")
    private List<Requirement> exterList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Requirement implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("inner_list")
    private List<Document> innerList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Document implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;
  }
}
