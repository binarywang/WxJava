package me.chanjar.weixin.cp.bean.living;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;

/**
 * 修改预约直播请求.
 *
 * @author Wang_Wong  created on  2021-12-23
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "description")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxCpLivingModifyRequest implements Serializable {
  private static final long serialVersionUID = -4960239393895754138L;

  @SerializedName("livingid")
  private String livingId;

  @SerializedName("theme")
  private String theme;

  @SerializedName("living_start")
  private Long livingStart;

  @SerializedName("living_duration")
  private Long livingDuration;

  @SerializedName("remind_time")
  private Long remindTime;

  @SerializedName("description")
  private String description;

  @SerializedName("type")
  private Integer type;

  /**
   * From json wx cp living modify request.
   *
   * @param json the json
   * @return the wx cp living modify request
   */
  public static WxCpLivingModifyRequest fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpLivingModifyRequest.class);
  }

  /**
   * To json string.
   *
   * @return the string
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

}
