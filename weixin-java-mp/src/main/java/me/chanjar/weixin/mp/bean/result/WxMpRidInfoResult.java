package me.chanjar.weixin.mp.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;

/**
 * 查询 rid 信息返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/apimanage/api_getridinfo.html">查询rid信息</a>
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
public class WxMpRidInfoResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 返回码
   */
  @SerializedName("errcode")
  private Integer errcode;

  /**
   * 错误信息
   */
  @SerializedName("errmsg")
  private String errmsg;

  /**
   * 该 rid 对应的请求详情
   */
  @SerializedName("request")
  private RequestInfo request;

  public static WxMpRidInfoResult fromJson(String json) {
    return WxMpGsonBuilder.create().fromJson(json, WxMpRidInfoResult.class);
  }

  /**
   * rid 对应的请求详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class RequestInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 发起请求的时间戳
     */
    @SerializedName("invoke_time")
    private Long invokeTime;

    /**
     * 请求毫秒级耗时
     */
    @SerializedName("cost_in_ms")
    private Long costInMs;

    /**
     * 请求的 URL 参数（可能包含凭据信息，请勿直接打印日志）
     */
    @SerializedName("request_url")
    private String requestUrl;

    /**
     * post 请求的请求参数（可能包含业务敏感数据，请勿直接打印日志）
     */
    @SerializedName("request_body")
    private String requestBody;

    /**
     * 接口请求返回参数
     */
    @SerializedName("response_body")
    private String responseBody;

    /**
     * 接口请求的客户端 ip
     */
    @SerializedName("client_ip")
    private String clientIp;
  }
}
