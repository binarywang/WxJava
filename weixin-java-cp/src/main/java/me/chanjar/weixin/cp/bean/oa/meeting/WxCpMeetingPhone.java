package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 会议电话入会号码。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingPhone implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 国家或地区代码。 */
  @SerializedName("area")
  private Integer area;

  /** 电话号码或总机号。 */
  @SerializedName("phone")
  private String phone;

  /** 可选的分机号。 */
  @SerializedName("extension_number")
  private String extensionNumber;
}
