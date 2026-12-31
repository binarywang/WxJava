package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 通讯录userid排序请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/92093">通讯录userid排序</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "userIdList")
@Accessors(chain = true)
public class WxCpTpContactSortRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("auth_corpid")
  private String authCorpId;

  @SerializedName("useridlist")
  private List<String> userIdList;

  @SerializedName("sort_options")
  private List<SortOption> sortOptions;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 排序选项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class SortOption implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 排序属性。0: 根据姓名拼音排序，1: 根据别名排序.
     */
    @SerializedName("sort_field")
    private Integer sortField;

    /**
     * 排序方式。0: 升序排列，1: 降序排列.
     */
    @SerializedName("sort_type")
    private Integer sortType;
  }
}
