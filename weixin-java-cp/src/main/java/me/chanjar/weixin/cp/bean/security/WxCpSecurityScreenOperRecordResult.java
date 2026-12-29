package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/**
 * 查询截屏/录屏操作记录返回结果。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityScreenOperRecordResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 是否还有更多数据。 */
  @SerializedName("has_more")
  private Boolean hasMore;

  /** 下一页游标（仅has_more为true时返回）。 */
  @SerializedName("next_cursor")
  private String nextCursor;

  /** 截屏/录屏操作记录列表。 */
  @SerializedName("record_list")
  private List<RecordItem> recordList;

  /** 单条截屏/录屏操作记录。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RecordItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 操作时间（Unix时间戳）。 */
    @SerializedName("time")
    private Long time;

    /** 企业用户账号id。 */
    @SerializedName("userid")
    private String userId;

    /** 企业用户部门id（仅在应用可见范围内返回）。 */
    @SerializedName("department_id")
    private Long departmentId;

    /** 截屏内容类型：1-聊天，2-通讯录，3-邮件，4-文件，5-日程，6-其他。 */
    @SerializedName("screen_shot_type")
    private Integer screenShotType;

    /** 截屏内容。 */
    @SerializedName("screen_shot_content")
    private String screenShotContent;

    /** 操作系统（如 iOS、iPad、other 等）。 */
    @SerializedName("system")
    private String system;

    /** 操作类型（如 0-截屏，1-录屏）。 */
    @SerializedName("operation_type")
    private Integer operationType;

    /** 设备信息。 */
    @SerializedName("device_info")
    private DeviceInfo deviceInfo;

    /** 设备IP和地址。 */
    @SerializedName("ip")
    private String ip;
  }

  /** 设备信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class DeviceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 设备的平台类型：Windows、Mac 或 Mobile。 */
    @SerializedName("platform")
    private String platform;

    /** 设备唯一标识。 */
    @SerializedName("device_code")
    private String deviceCode;

    /** 设备型号。 */
    @SerializedName("device_model")
    private String deviceModel;

    /** Windows设备信息。 */
    @SerializedName("windows")
    private WindowsDevice windows;

    /** Mac设备信息。 */
    @SerializedName("mac")
    private MacDevice mac;

    /** 移动设备信息。 */
    @SerializedName("mobile")
    private MobileDevice mobile;
  }

  /** Windows设备信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class WindowsDevice implements Serializable {
    private static final long serialVersionUID = 1L;

    /** MAC地址列表。 */
    @SerializedName("mac_addr")
    private List<String> macAddr;

    /** 硬盘序列号列表。 */
    @SerializedName("harddisk_uuid")
    private List<String> harddiskUuid;

    /** 主板UUID。 */
    @SerializedName("motherboard_uuid")
    private String motherboardUuid;

    /** 域名。 */
    @SerializedName("domain")
    private String domain;

    /** 计算机名。 */
    @SerializedName("pc_name")
    private String pcName;
  }

  /** Mac设备信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class MacDevice implements Serializable {
    private static final long serialVersionUID = 1L;

    /** MAC地址列表。 */
    @SerializedName("mac_addr")
    private List<String> macAddr;

    /** 序列号。 */
    @SerializedName("seq_no")
    private String seqNo;
  }

  /** 移动设备信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class MobileDevice implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 设备类型：0-未知，1-安卓，2-iOS，3-iPad，4-安卓平板，5-鸿蒙，6-鸿蒙平板。 */
    @SerializedName("type")
    private Integer type;
  }
}
