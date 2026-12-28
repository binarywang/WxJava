package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 网络研讨会嘉宾列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWebinarGuests extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("guests")
  @JsonAdapter(WxCpMeetingListAdapter.class)
  private List<Guest> guests;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Guest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1内部，2外部，3链接嘉宾（仅查询）。 */
    @SerializedName("guest_type")
    private Integer guestType;

    /** 内部嘉宾必填。 */
    @SerializedName("userid")
    private String userId;

    /** 外部嘉宾必填国家或地区代码。 */
    @SerializedName("area")
    private String area;

    /** 外部嘉宾必填手机号。 */
    @SerializedName("phone_number")
    private String phoneNumber;

    /** 外部嘉宾必填姓名，最多16个字符。 */
    @SerializedName("guest_name")
    private String guestName;

    /** 外部嘉宾可选邮箱。 */
    @SerializedName("email")
    private String email;
  }
}
