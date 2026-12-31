package me.chanjar.weixin.cp.bean.oa;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 成员假期余额信息.
 * 官方文档：https://developer.work.weixin.qq.com/document/path/93376
 *
 * @author Wang_Wong
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpUserVacationQuota extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 7387181805254287157L;

  @SerializedName("lists")
  private List<VacationQuota> lists;

  /**
   * The type Vacation quota.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class VacationQuota implements Serializable {
    private static final long serialVersionUID = -5696099236344075582L;

    @SerializedName("id")
    private Integer id;

    @SerializedName("assignduration")
    private Integer assignDuration;

    @SerializedName("usedduration")
    private Integer usedDuration;

    @SerializedName("leftduration")
    private Integer leftDuration;

    @SerializedName("vacationname")
    private String vacationName;

    /**
     * 假期的实际发放时长，单位为秒.
     */
    @SerializedName("real_assignduration")
    private Integer realAssignDuration;

  }

  /**
   * From json wx cp user vacation quota.
   *
   * @param json the json
   * @return the wx cp user vacation quota
   */
  public static WxCpUserVacationQuota fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpUserVacationQuota.class);
  }

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

}
