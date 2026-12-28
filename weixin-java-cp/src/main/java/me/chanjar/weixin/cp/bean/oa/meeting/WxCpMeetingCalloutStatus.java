package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议外呼状态列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingCalloutStatus extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("phone_numbers")
  private List<Call> phoneNumbers;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("has_more")
  private Boolean hasMore;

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

    /** 当场会议成员临时ID。 */
    @SerializedName("tmp_openid")
    private String tmpOpenId;
  }
}
