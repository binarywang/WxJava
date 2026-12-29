package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 导入可信企业设备请求参数。
 * <p>
 * 包含设备MAC地址、序列号、主板UUID、硬盘序列号等敏感硬件标识，请勿直接打印日志。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityTrustDeviceImportRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 待导入的可信企业设备列表，每次最多100条。 */
  @SerializedName("device_list")
  private List<DeviceItem> deviceList;

  /** 单个待导入企业设备信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class DeviceItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 设备类型：Windows 或 Mac。 */
    @SerializedName("system")
    private String system;

    /** 设备MAC地址列表（Windows必填，Mac选填，最多100个）。 */
    @SerializedName("mac_addr")
    private List<String> macAddr;

    /** 主板UUID（Windows可选）。 */
    @SerializedName("motherboard_uuid")
    private String motherboardUuid;

    /** 硬盘序列号列表（Windows可选，最多100个）。 */
    @SerializedName("harddisk_uuid")
    private List<String> harddiskUuid;

    /** Windows域名（Windows可选）。 */
    @SerializedName("domain")
    private String domain;

    /** Windows计算机名（Windows可选）。 */
    @SerializedName("pc_name")
    private String pcName;

    /** Mac序列号（Mac必填）。 */
    @SerializedName("seq_no")
    private String seqNo;
  }
}
