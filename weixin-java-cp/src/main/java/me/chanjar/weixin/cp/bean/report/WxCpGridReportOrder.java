package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 上报事件，流程记录按返回顺序保留。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridReportOrder implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("order_id")
  private String orderId;

  @SerializedName("desc")
  private String desc;

  /** 1一般、2重要、3紧急。 */
  @SerializedName("urge_type")
  private Integer urgeType;

  /** 事件类别名称。 */
  @SerializedName("case_name")
  private String caseName;

  @SerializedName("grid_name")
  private String gridName;

  @SerializedName("grid_id")
  private String gridId;

  @SerializedName("create_time")
  private Long createTime;

  /** 居民上报人名称。 */
  @SerializedName("reporter_name")
  private String reporterName;

  /** 居民上报人手机，请勿记录。 */
  @SerializedName("reporter_mobile")
  private String reporterMobile;

  /** 居民上报人 unionid，企业绑定微信开发者 ID 时返回。 */
  @SerializedName("unionid")
  private String unionId;

  @SerializedName("image_urls")
  private List<String> imageUrls;

  @SerializedName("video_media_ids")
  private List<String> videoMediaIds;

  @SerializedName("location")
  private Location location;

  /** 当前流程处理人。 */
  @SerializedName("processor_userids")
  private List<String> processorUserIds;

  /** 历史流程。 */
  @SerializedName("process_list")
  private List<Step> processList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Location implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    @SerializedName("address")
    private String address;

    @SerializedName("latitude")
    private Double latitude;

    @SerializedName("longitude")
    private Double longitude;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Step implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1创建、2受理、3分配、4转交、5办结、6拒绝、7办理中。 */
    @SerializedName("process_type")
    private Integer processType;

    @SerializedName("solve_userid")
    private String solveUserId;

    @SerializedName("process_desc")
    private String processDesc;

    /** 0处理中、1已处理。 */
    @SerializedName("status")
    private Integer status;

    @SerializedName("solved_time")
    private Long solvedTime;

    @SerializedName("image_urls")
    private List<String> imageUrls;

    @SerializedName("video_media_ids")
    private List<String> videoMediaIds;
  }
}
