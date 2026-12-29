package me.chanjar.weixin.cp.bean.external.acquisition;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 创建/更新获客链接请求体
 *
 * @author alien_zyl
 */
@Data
public class WxCpCustomerAcquisitionRequest {

  /**
   * 获客链接的id
   */
  @SerializedName("link_id")
  private String linkId;
  /**
   * 链接名称
   */
  @SerializedName("link_name")
  private String linkName;

  @SerializedName("range")
  private WxCpCustomerAcquisitionInfo.Range range;

  /**
   * 是否无需验证，默认为true
   */
  @SerializedName("skip_verify")
  private Boolean skipVerify;

  /** 优先分配策略，更新时覆盖原策略。 */
  @SerializedName("priority_option")
  private WxCpCustomerAcquisitionInfo.PriorityOption priorityOption;

  /** 是否标记来源，默认开启，仅营销获客应用生效。 */
  @SerializedName("mark_source")
  private Boolean markSource;

  /**
   * 按获客链接接口格式序列化，保留已有的字符串部门列表 API。
   *
   * @return 请求 JSON，部门 ID 以数字发送
   * @throws NumberFormatException 部门 ID 不是整数
   */
  public String toJson() {
    JsonObject body = WxCpGsonBuilder.create().toJsonTree(this).getAsJsonObject();
    if (range != null && range.getDepartmentList() != null) {
      JsonArray ids = new JsonArray();
      for (String id : range.getDepartmentList()) {
        ids.add(Long.valueOf(id));
      }
      body.getAsJsonObject("range").add("department_list", ids);
    }
    return body.toString();
  }
}
