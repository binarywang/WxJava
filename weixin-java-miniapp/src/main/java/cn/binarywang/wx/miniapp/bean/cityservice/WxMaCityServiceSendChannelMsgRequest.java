package cn.binarywang.wx.miniapp.bean.cityservice;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 微信就医助手渠道消息推送请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/medicalassistant/api_cityservice_sendchannelmsg.html">消息推送接口</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaCityServiceSendChannelMsgRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 消息子状态（如：1501001-预约挂号成功通知）。 */
  @SerializedName("status")
  private Integer status;

  /** 用户 openid（公众号/小程序）。 */
  @SerializedName("open_id")
  private String openId;

  /** 业务方生成的唯一订单 ID。 */
  @SerializedName("order_id")
  private String orderId;

  /** 消息唯一标识（需保证同用户同 order_id 下唯一）。 */
  @SerializedName("msg_id")
  private String msgId;

  /** 公众号 appid（需开通就医助手）。 */
  @SerializedName("app_id")
  private String appId;

  /** 固定值 150。 */
  @SerializedName("business_id")
  private Integer businessId = 150;

  /** 业务字段（不同 status 对应不同结构）。 */
  @SerializedName("business_info")
  private BusinessInfo businessInfo;

  /** 就医助手渠道消息业务字段。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class BusinessInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用户在该医院就诊卡号。 */
    @SerializedName("pat_hospital_id")
    private String patHospitalId;

    /** 用户姓名。 */
    @SerializedName("pat_name")
    private String patName;

    /** 医生姓名，若暂无具体分配医生可填医生级别。 */
    @SerializedName("doc_name")
    private String docName;

    /** 科室名称，含楼栋楼层（如果有）。 */
    @SerializedName("department_name")
    private String departmentName;

    /** 科室位置。 */
    @SerializedName("department_location")
    private String departmentLocation;

    /** 预约时间（如：2023-06-07 10:30-11:00）。 */
    @SerializedName("appointment_time")
    private String appointmentTime;

    /** 就医须知。 */
    @SerializedName("memo")
    private String memo;

    /** 医院跳转页面信息。 */
    @SerializedName("redirect_page")
    private RedirectPage redirectPage;

    /** 医院适老化页面的跳转信息。 */
    @SerializedName("elder_redirect_page")
    private RedirectPage elderRedirectPage;
  }

  /** 医院跳转页面信息。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class RedirectPage implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 页面路径类型：web-网页，mini_program-小程序。 */
    @SerializedName("page_type")
    private String pageType;

    /** 网页网址，page_type 为 web 时必填（需为业务域名）。 */
    @SerializedName("url")
    private String url;

    /** 小程序 appid，page_type 为 mini_program 时必填。 */
    @SerializedName("app_id")
    private String appId;

    /** 小程序路径，page_type 为 mini_program 时必填。 */
    @SerializedName("fullpath")
    private String fullpath;
  }
}
