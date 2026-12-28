package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 导入报名信息时的成员。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingEnrollee implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 报名成员ID。 */
  @SerializedName("userid")
  private String userId;

  /** 手机号导入时必填区号，如86。 */
  @SerializedName("area")
  private String area;

  /** 手机号。 */
  @SerializedName("phone_number")
  private String phoneNumber;

  /** 报名昵称，不影响会中展示。 */
  @SerializedName("nick_name")
  private String nickName;
}
