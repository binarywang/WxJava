package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 成员终端入会查询结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingDeviceStatus extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("result_list")
  private List<Entry> resultList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("meetingid")
    private String meetingId;

    /** 参会终端类型。 */
    @SerializedName("instance_id")
    private Integer instanceId;
  }
}
