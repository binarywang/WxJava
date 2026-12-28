package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议批量外呼提交结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingCallout extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 已发起外呼的号码。 */
  @SerializedName("phone_numbers")
  private List<Call> phoneNumbers;

  /** 无效号码。 */
  @SerializedName("invalid_phone_numbers")
  private List<WxCpMeetingPhone> invalidPhoneNumbers;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Call implements Serializable {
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

    /** 外呼状态。 */
    @SerializedName("status")
    private String status;
  }
}
