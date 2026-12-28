package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 已报名成员的报名ID。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingEnrollmentIds extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 全部未报名时此字段可能缺省。 */
  @SerializedName("enroll_id_list")
  private List<Entry> enrollIdList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("tmp_openid")
    private String tmpOpenId;

    @SerializedName("enroll_id")
    private String enrollId;
  }
}
