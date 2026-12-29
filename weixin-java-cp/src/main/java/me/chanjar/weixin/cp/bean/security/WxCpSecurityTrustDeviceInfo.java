package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 可信设备信息。
 * <p>
 * 包含设备编码、MAC地址、序列号、主板UUID、硬盘UUID等敏感硬件标识，请勿直接打印日志。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityTrustDeviceInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 设备编码。 */
  @SerializedName("device_code")
  private String deviceCode;

  /** 设备的类型：Windows 或 Mac。 */
  @SerializedName("system")
  private String system;

  /** 设备MAC地址列表。 */
  @SerializedName("mac_addr")
  private List<String> macAddr;

  /** 主板UUID。 */
  @SerializedName("motherboard_uuid")
  private String motherboardUuid;

  /** 硬盘UUID列表。 */
  @SerializedName("harddisk_uuid")
  private List<String> harddiskUuid;

  /** Windows域。 */
  @SerializedName("domain")
  private String domain;

  /** 计算机名。 */
  @SerializedName("pc_name")
  private String pcName;

  /** Mac序列号。 */
  @SerializedName("seq_no")
  private String seqNo;

  /** 设备最后登录时间戳。 */
  @SerializedName("last_login_time")
  private Long lastLoginTime;

  /** 设备最后登录成员userid。 */
  @SerializedName("last_login_userid")
  private String lastLoginUserId;

  /** 设备归属/确认时间戳。 */
  @SerializedName("confirm_timestamp")
  private Long confirmTimestamp;

  /** 设备归属/确认成员userid。 */
  @SerializedName("confirm_userid")
  private String confirmUserId;

  /** 通过申报的管理员userid。 */
  @SerializedName("approved_userid")
  private String approvedUserId;

  /** 设备来源：0-未知，1-成员确认，2-管理员导入，3-成员自主申报。 */
  @SerializedName("source")
  private Integer source;

  /**
   * 设备状态：1-已导入未登录，2-待邀请，3-待管理员确认为企业设备，
   * 4-待管理员确认为个人设备，5-已确认为可信企业设备，6-已确认为可信个人设备。
   */
  @SerializedName("status")
  private Integer status;
}
