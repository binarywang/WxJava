package com.binarywang.wxjava.store.bean.ewaybill;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 查询电子面单使用的物流服务响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-delivery/ewaybill/api_getserviceresult.html">查询电子面单使用的物流服务</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class EwaybillServiceResultResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 服务列表，无增值服务时为空
   */
  @JsonProperty("service_list")
  private List<ServiceItem> serviceList;

  /**
   * 物流增值服务项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ServiceItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 服务类型，如 device_activation（当面激活）
     */
    @JsonProperty("service_type")
    private String serviceType;

    /**
     * 服务中文名，如 当面激活
     */
    @JsonProperty("service_name")
    private String serviceName;

    /**
     * 服务参数 JSON，含 SN/IMEI 等核验信息
     */
    @JsonProperty("service_value")
    private String serviceValue;

    /**
     * 服务状态：0=未开始，1=已完成
     */
    @JsonProperty("service_status")
    private Integer serviceStatus;

    /**
     * 服务结果（官方返回示例字段）
     */
    @JsonProperty("service_result")
    private Integer serviceResult;

    /**
     * 附件列表
     */
    @JsonProperty("attach_list")
    private List<AttachItem> attachList;
  }

  /**
   * 附件项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class AttachItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 附件 URL
     */
    @JsonProperty("url")
    private String url;

    /**
     * 附件类型：1=激活核验图片
     */
    @JsonProperty("type")
    private Integer type;

    /**
     * 附件生成时间戳
     */
    @JsonProperty("create_time")
    private Long createTime;
  }
}
