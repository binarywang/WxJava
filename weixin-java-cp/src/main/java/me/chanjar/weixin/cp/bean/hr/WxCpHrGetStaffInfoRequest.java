package me.chanjar.weixin.cp.bean.hr;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 人事助手-获取员工花名册信息请求.
 * 官方文档：https://developer.work.weixin.qq.com/document/path/99132
 *
 * @author WxJava
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString(exclude = {"userid", "fieldIds"})
public class WxCpHrGetStaffInfoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 需要获取花名册信息的员工的 userid.
   */
  @SerializedName("userid")
  private String userid;

  /**
   * 是否获取全部字段信息，不填时默认为否.
   */
  @SerializedName("get_all")
  private Boolean getAll;

  /**
   * 需要获取的字段信息（get_all 为 false 或不填时必填）.
   */
  @SerializedName("fieldids")
  private List<FieldIdItem> fieldIds;

  /**
   * 序列化为 JSON.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 指定字段项.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @EqualsAndHashCode
  @ToString
  public static class FieldIdItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 需要获取的字段 id.
     */
    @SerializedName("fieldid")
    private Integer fieldId;

    /**
     * 需要获取的字段下标，非可重复字段组填 0，不填默认为 0.
     */
    @SerializedName("sub_idx")
    private Integer subIdx;
  }
}
