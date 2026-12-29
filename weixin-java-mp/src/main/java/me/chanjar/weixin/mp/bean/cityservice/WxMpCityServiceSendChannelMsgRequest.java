package me.chanjar.weixin.mp.bean.cityservice;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;

/**
 * 微信就医助手渠道消息推送请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/medicalassistant/api_cityservice_sendchannelmsg.html">消息推送接口</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class WxMpCityServiceSendChannelMsgRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 消息子状态（必填，如：1501001-预约挂号成功通知）
   */
  @SerializedName("status")
  private Integer status;

  /**
   * 用户 openid（必填，公众号/小程序，敏感信息）
   */
  @SerializedName("open_id")
  private String openId;

  /**
   * 业务方生成的唯一订单 ID（必填）
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 消息唯一标识，需保证同用户同 order_id 下唯一（必填）
   */
  @SerializedName("msg_id")
  private String msgId;

  /**
   * 公众号 appid（需开通就医助手）；未传时尝试从配置自动填充
   */
  @SerializedName("app_id")
  private String appId;

  /**
   * 业务 ID，固定值 150（必填）
   */
  @SerializedName("business_id")
  @Builder.Default
  private Integer businessId = 150;

  /**
   * 业务字段，不同 status 对应不同结构（选填）
   */
  @SerializedName("business_info")
  private BusinessInfo businessInfo;

  @Override
  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }

  /**
   * 就医助手渠道消息业务字段.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class BusinessInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户在该医院就诊卡号（必填，敏感信息）
     */
    @SerializedName("pat_hospital_id")
    private String patHospitalId;

    /**
     * 用户姓名（必填，敏感信息）
     */
    @SerializedName("pat_name")
    private String patName;

    /**
     * 医生姓名，若暂无具体分配医生可填医生级别（选填）
     */
    @SerializedName("doc_name")
    private String docName;

    /**
     * 科室名称，含楼栋楼层（必填）
     */
    @SerializedName("department_name")
    private String departmentName;

    /**
     * 科室位置（选填）
     */
    @SerializedName("department_location")
    private String departmentLocation;

    /**
     * 预约时间（必填，如：2023-06-07 10:30-11:00）
     */
    @SerializedName("appointment_time")
    private String appointmentTime;

    /**
     * 就医须知（选填）
     */
    @SerializedName("memo")
    private String memo;

    /**
     * 医院跳转页面信息（选填）
     */
    @SerializedName("redirect_page")
    private RedirectPage redirectPage;

    /**
     * 医院适老化页面的跳转信息（选填）
     */
    @SerializedName("elder_redirect_page")
    private RedirectPage elderRedirectPage;
  }

  /**
   * 医院跳转页面信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class RedirectPage implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 页面路径类型：web-网页，mini_program-小程序（存在跳转页面对象时必填）
     */
    @SerializedName("page_type")
    private String pageType;

    /**
     * 网页网址，page_type 为 web 时必填（需为业务域名）
     */
    @SerializedName("url")
    private String url;

    /**
     * 小程序 appid，page_type 为 mini_program 时必填
     */
    @SerializedName("app_id")
    private String appId;

    /**
     * 小程序路径，page_type 为 mini_program 时必填
     */
    @SerializedName("fullpath")
    private String fullpath;
  }
}
