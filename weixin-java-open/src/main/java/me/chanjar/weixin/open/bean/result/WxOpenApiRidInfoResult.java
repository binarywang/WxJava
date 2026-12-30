package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 微信开放平台查询 rid 信息返回结果.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/oplatform/openApi/openapi/api_getridinfo.html">查询rid信息</a></p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenApiRidInfoResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 该 rid 对应的请求详情.
   */
  @SerializedName("request")
  private RequestInfo request;

  /**
   * rid 对应的请求详情（屏蔽敏感的 URL、请求体、响应体及客户端 IP）.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  public static class RequestInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 发起请求的时间戳.
     */
    @SerializedName("invoke_time")
    private Long invokeTime;

    /**
     * 请求毫秒级耗时.
     */
    @SerializedName("cost_in_ms")
    private Long costInMs;

    /**
     * 请求的 URL 参数（可能含 access_token 等敏感信息）.
     */
    @SerializedName("request_url")
    private String requestUrl;

    /**
     * POST 请求的请求参数（可能含业务敏感参数）.
     */
    @SerializedName("request_body")
    private String requestBody;

    /**
     * 接口请求返回参数（可能含业务敏感数据）.
     */
    @SerializedName("response_body")
    private String responseBody;

    /**
     * 接口请求的客户端 IP.
     */
    @SerializedName("client_ip")
    private String clientIp;

    @Override
    public String toString() {
      return "RequestInfo(invokeTime=" + invokeTime + ", costInMs=" + costInMs + ")";
    }
  }

  @Override
  public String toString() {
    return "WxOpenApiRidInfoResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", request=" + request + ")";
  }
}
