package me.chanjar.weixin.cp.bean.hr;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 人事助手-更新员工花名册信息响应.
 * 官方文档：https://developer.work.weixin.qq.com/document/path/99133
 *
 * @author WxJava
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpHrUpdateStaffInfoResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 更新字段的结果.
   */
  @SerializedName("update_results")
  private List<FieldResult> updateResults;

  /**
   * 删除字段组的结果.
   */
  @SerializedName("remove_results")
  private List<GroupResult> removeResults;

  /**
   * 增加字段组的结果（兼容官方示例 insert_result 与参数说明 insert_results）.
   */
  @SerializedName(value = "insert_results", alternate = {"insert_result"})
  private List<GroupResult> insertResults;

  /**
   * 从 JSON 反序列化.
   *
   * @param json JSON 字符串
   * @return 更新员工花名册信息响应
   */
  public static WxCpHrUpdateStaffInfoResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpHrUpdateStaffInfoResp.class);
  }

  /**
   * 单字段更新结果.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  @ToString
  public static class FieldResult implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("fieldid")
    private Integer fieldId;

    @SerializedName("sub_idx")
    private Integer subIdx;

    /**
     * 结果：1-成功，2-失败，3-未找到字段id/下标，4-必填字段未填写/被清空，5-不支持更新的字段类型.
     */
    @SerializedName("result")
    private Integer result;
  }

  /**
   * 字段组操作结果.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  @ToString
  public static class GroupResult implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("group_type")
    private Integer groupType;

    @SerializedName("sub_idx")
    private Integer subIdx;

    @SerializedName("idx")
    private Integer idx;

    /**
     * 结果：1-成功，2-失败，3-未找到字段id/下标，4-必填字段未填写/被清空，5-不支持更新的字段类型.
     */
    @SerializedName("result")
    private Integer result;
  }
}
