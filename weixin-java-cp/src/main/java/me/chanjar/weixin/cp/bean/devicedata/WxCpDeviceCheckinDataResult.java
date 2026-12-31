package me.chanjar.weixin.cp.bean.devicedata;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 第三方应用获取考勤打卡原始数据响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96027">获取考勤打卡原始数据</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "checkinData")
public class WxCpDeviceCheckinDataResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 打卡数据.
   */
  @SerializedName("checkindata")
  private CheckinData checkinData;

  /**
   * 分页游标，非空表示可能还有满足条件的打卡数据.
   */
  @SerializedName("next_cursor")
  private String nextCursor;

  public static WxCpDeviceCheckinDataResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDeviceCheckinDataResult.class);
  }

  /**
   * 打卡数据包装.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "items")
  public static class CheckinData implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("items")
    private List<Item> items;
  }

  /**
   * 单条打卡原始记录.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"openUserId", "deviceSn"})
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("open_userid")
    private String openUserId;

    @SerializedName("checkin_time")
    private Long checkinTime;

    @SerializedName("device_sn")
    private String deviceSn;
  }
}
