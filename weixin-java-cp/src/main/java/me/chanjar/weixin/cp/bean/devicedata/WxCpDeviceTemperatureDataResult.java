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
 * 第三方应用获取温度检测原始数据响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96028">获取温度检测原始数据</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "temperatureData")
public class WxCpDeviceTemperatureDataResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 测温检测数据.
   */
  @SerializedName("temperature_data")
  private TemperatureData temperatureData;

  /**
   * 分页游标，非空表示可能还有满足条件的测温数据.
   */
  @SerializedName("next_cursor")
  private String nextCursor;

  public static WxCpDeviceTemperatureDataResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDeviceTemperatureDataResult.class);
  }

  /**
   * 测温数据包装.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "items")
  public static class TemperatureData implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("items")
    private List<Item> items;
  }

  /**
   * 单条测温原始记录.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"openUserId", "temperature", "deviceSn"})
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("open_userid")
    private String openUserId;

    @SerializedName("user_type")
    private Integer userType;

    @SerializedName("timestamp")
    private Long timestamp;

    @SerializedName("temperature")
    private String temperature;

    @SerializedName("status")
    private Integer status;

    @SerializedName("device_sn")
    private String deviceSn;
  }
}
