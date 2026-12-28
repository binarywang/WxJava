package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 已接通电话对应的临时成员ID。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingPhoneMembers extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 同一座机可能对应多条记录。 */
  @SerializedName("tmp_openid_list")
  private List<Member> tmpOpenIdList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Member implements Serializable {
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

    /** 当场会议的临时成员ID。 */
    @SerializedName("tmp_openid")
    private String tmpOpenId;
  }
}
