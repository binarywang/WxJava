package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/**
 * 查询文件防泄漏操作记录返回结果。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityFileOperRecordResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 是否还有更多数据。 */
  @SerializedName("has_more")
  private Boolean hasMore;

  /** 下一页游标（仅has_more为true时返回）。 */
  @SerializedName("next_cursor")
  private String nextCursor;

  /** 文件操作记录列表。 */
  @SerializedName("record_list")
  private List<RecordItem> recordList;

  /** 单条文件操作记录。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RecordItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 操作时间（Unix时间戳）。 */
    @SerializedName("time")
    private Long time;

    /** 操作者企业内部成员userid。 */
    @SerializedName("userid")
    private String userId;

    /** 操作者企业外部人员账号信息。 */
    @SerializedName("external_user")
    private ExternalUser externalUser;

    /** 操作类型与来源。 */
    @SerializedName("operation")
    private WxCpSecurityFileOperRecordRequest.Operation operation;

    /** 文件操作说明。 */
    @SerializedName("file_info")
    private String fileInfo;

    /** 文件MD5。 */
    @SerializedName("file_md5")
    private String fileMd5;

    /** 文件大小，单位字节。 */
    @SerializedName("file_size")
    private Long fileSize;

    /** 申请人姓名（操作类型为通过/拒绝下载申请时返回）。 */
    @SerializedName("applicant_name")
    private String applicantName;

    /** 设备类型：1-企业可信设备，2-个人可信设备（仅下载操作返回）。 */
    @SerializedName("device_type")
    private Integer deviceType;

    /** 设备编码（仅下载操作且操作者为企业内成员时返回）。 */
    @SerializedName("device_code")
    private String deviceCode;
  }

  /** 企业外部人员信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ExternalUser implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用户类型：1-微信用户，2-企业微信用户。 */
    @SerializedName("type")
    private Integer type;

    /** 用户名。 */
    @SerializedName("name")
    private String name;

    /** 企业名称（用户为企业微信用户时返回）。 */
    @SerializedName("corp_name")
    private String corpName;
  }
}
