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
 * 第三方应用获取硬件授权结果响应.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96097">获取硬件授权结果</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "deviceList")
public class WxCpDeviceAuthInfoResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 授权读取数据的设备列表.
   */
  @SerializedName("device_list")
  private DeviceList deviceList;

  public static WxCpDeviceAuthInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDeviceAuthInfoResult.class);
  }

  /**
   * 设备列表包装.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "items")
  public static class DeviceList implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("item")
    private List<DeviceItem> items;
  }

  /**
   * 授权硬件设备信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"deviceSn", "remarkName"})
  public static class DeviceItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName(value = "device_sn", alternate = {"SN", "sn"})
    private String deviceSn;

    @SerializedName("remark_name")
    private String remarkName;

    @SerializedName("default_name")
    private String defaultName;

    @SerializedName("model_name")
    private String modelName;

    @SerializedName("device_type")
    private Integer deviceType;

    @SerializedName("device_ability")
    private Integer deviceAbility;
  }
}
