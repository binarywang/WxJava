package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 导入报名信息的结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingEnrollmentImport extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 成功导入的数量。 */
  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("enroll_list")
  private List<Entry> enrollList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("enroll_id")
    private String enrollId;

    @SerializedName("userid")
    private String userId;

    @SerializedName("area")
    private String area;

    @SerializedName("phone_number")
    private String phoneNumber;

    @SerializedName("nick_name")
    private String nickName;

    /** 电话入会报名码。 */
    @SerializedName("enroll_code")
    private String enrollCode;
  }
}
