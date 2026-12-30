package me.chanjar.weixin.cp.bean.oa;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 添加打卡记录请求（/cgi-bin/checkin/add_checkin_record）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99647">添加打卡记录</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString(exclude = "records")
@EqualsAndHashCode
public class WxCpCheckinRecordAddRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 打卡记录列表，一批最多 200 个（必填）.
   */
  @SerializedName("records")
  private List<RecordItem> records;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 单条打卡记录.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = {"locationDetail", "notes", "wifiMac", "lat", "lng"})
  @EqualsAndHashCode
  public static class RecordItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户 userid（必填）.
     */
    @SerializedName("userid")
    private String userId;

    /**
     * 打卡时间，Unix 时间戳（必填）.
     */
    @SerializedName("checkin_time")
    private Long checkinTime;

    /**
     * 打卡地点 title，限制 1024 字符（必填）.
     */
    @SerializedName("location_title")
    private String locationTitle;

    /**
     * 打卡地点详情，限制 1024 字符（必填）.
     */
    @SerializedName("location_detail")
    private String locationDetail;

    /**
     * 打卡备注，限制 1024 字符（选填）.
     */
    @SerializedName("notes")
    private String notes;

    /**
     * 打卡 WiFi 名称，限制 1024 字符（选填）.
     */
    @SerializedName("wifiname")
    private String wifiName;

    /**
     * 打卡 MAC 地址/BSSID，传入 wifiname 时必填（选填）.
     */
    @SerializedName("wifimac")
    private String wifiMac;

    /**
     * 打卡附件 media_id 列表，当前最多允许传 1 个（选填）.
     */
    @SerializedName("mediaids")
    private List<String> mediaIds;

    /**
     * 位置纬度（实际纬度的 1000000 倍，GCJ-02，范围 [-90000000, 90000000]）（选填）.
     */
    @SerializedName("lat")
    private Integer lat;

    /**
     * 位置经度（实际经度的 1000000 倍，GCJ-02，范围 [-180000000, 180000000]）（选填）.
     */
    @SerializedName("lng")
    private Integer lng;

    /**
     * 打卡设备类型：1-门禁，2-考勤机，3-其他（必填）.
     */
    @SerializedName("device_type")
    private Integer deviceType;

    /**
     * 打卡设备品牌，限制 40 个字符内（必填）.
     */
    @SerializedName("device_detail")
    private String deviceDetail;
  }
}
