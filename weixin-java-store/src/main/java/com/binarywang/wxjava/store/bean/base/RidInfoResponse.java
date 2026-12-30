package com.binarywang.wxjava.store.bean.base;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 查询 rid 信息响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_getridinfo.html">查询rid信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class RidInfoResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 该 rid 对应的请求详情
   */
  @JsonProperty("request")
  private RequestDetail request;

  /**
   * rid 请求详情
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class RequestDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 发起请求的时间戳（秒）
     */
    @JsonProperty("invoke_time")
    private Long invokeTime;

    /**
     * 请求毫秒级耗时
     */
    @JsonProperty("cost_in_ms")
    private Long costInMs;

    /**
     * 请求的 URL 参数
     */
    @JsonProperty("request_url")
    private String requestUrl;

    /**
     * post 请求的请求参数
     */
    @JsonProperty("request_body")
    private String requestBody;

    /**
     * 接口请求返回参数
     */
    @JsonProperty("response_body")
    private String responseBody;

    /**
     * 接口请求的客户端 ip
     */
    @JsonProperty("client_ip")
    private String clientIp;
  }
}
