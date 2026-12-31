package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 创建成员响应结果（含因部门不存在而自动创建的部门列表）.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/90331">创建成员</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpUserCreateResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 因填写不存在的部门，新增的部门列表.
   */
  @SerializedName("created_department_list")
  private CreatedDepartmentList createdDepartmentList;

  /**
   * 从 JSON 字符串解析.
   *
   * @param json 响应 JSON
   * @return 创建成员响应结果
   */
  public static WxCpUserCreateResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpUserCreateResult.class);
  }

  /**
   * 自动创建的部门列表包装对象.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class CreatedDepartmentList implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 新增的部门信息列表.
     */
    @SerializedName("department_info")
    private List<DepartmentInfo> departmentInfo;
  }

  /**
   * 自动创建的部门信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class DepartmentInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 新增的部门名称.
     */
    @SerializedName("name")
    private String name;

    /**
     * 新增的部门 id.
     */
    @SerializedName("id")
    private Long id;
  }
}
