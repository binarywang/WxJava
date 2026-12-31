package com.binarywang.wxjava.store.bean.delivery;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 物流信息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"waybillId", "snInfo"})
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryInfo implements Serializable {

  private static final long serialVersionUID = -6205626967305385248L;
  /** 快递单号 */
  @JsonProperty("waybill_id")
  private String waybillId;

  /** 快递公司id，通过【获取快递公司列表】接口获得，非主流快递公司可以填OTHER */
  @JsonProperty("delivery_id")
  private String deliveryId;

  /** 发货方式，1:自寄快递发货，3:虚拟商品无需物流发货（只有deliver_method=1的订单可以使用虚拟发货） */
  @JsonProperty("deliver_type")
  private Integer deliverType;

  /** 包裹中商品信息 */
  @JsonProperty("product_infos")
  private List<FreightProductInfo> productInfos;

  /** 课程相关信息 */
  @JsonProperty("course_info")
  private CourseInfo courseInfo;

  /** 商品SN码信息（部分订单如当面激活/无人机/国补订单需传入） */
  @JsonProperty("sn_info")
  private SnInfo snInfo;

  /**
   * 课程相关信息。
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class CourseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 课程开始时间，时间戳 */
    @JsonProperty("start_time")
    private Long startTime;

    /** 课程结束时间，时间戳 */
    @JsonProperty("end_time")
    private Long endTime;

    /** 课程地址 */
    @JsonProperty("course_path")
    private CoursePath coursePath;
  }

  /**
   * 课程地址。
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class CoursePath implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 课程地址类型，0：小程序地址 */
    @JsonProperty("type")
    private Integer type;

    /** 小程序 appid */
    @JsonProperty("wxa_appid")
    private String wxaAppid;

    /** 小程序地址 */
    @JsonProperty("wxa_path")
    private String wxaPath;
  }

  /**
   * 商品SN码信息。
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"snCode", "imei1", "imei2"})
  @NoArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class SnInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 商品SN码 */
    @JsonProperty("sn_code")
    private String snCode;

    /** IMEI码1 */
    @JsonProperty("imei1")
    private String imei1;

    /** IMEI码2 */
    @JsonProperty("imei2")
    private String imei2;
  }
}
