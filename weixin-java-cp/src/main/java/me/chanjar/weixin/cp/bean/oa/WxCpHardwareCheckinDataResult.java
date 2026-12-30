package me.chanjar.weixin.cp.bean.oa;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取设备打卡数据响应（/cgi-bin/hardware/get_hardware_checkin_data）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/94126">获取设备打卡数据</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString(exclude = "checkinData")
@EqualsAndHashCode(callSuper = true)
public class WxCpHardwareCheckinDataResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 考勤设备原始打卡记录列表.
   */
  @SerializedName("checkindata")
  private List<CheckinData> checkinData;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpHardwareCheckinDataResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpHardwareCheckinDataResult.class);
  }

  /**
   * 单条设备打卡记录.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = "deviceSn")
  @EqualsAndHashCode
  public static class CheckinData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户 userid.
     */
    @SerializedName("userid")
    private String userId;

    /**
     * 打卡时间（Unix 时间戳，单位秒）.
     */
    @SerializedName("checkin_time")
    private Long checkinTime;

    /**
     * 打卡设备的 SN.
     */
    @SerializedName("device_sn")
    private String deviceSn;

    /**
     * 打卡设备名称.
     */
    @SerializedName("device_name")
    private String deviceName;
  }
}
