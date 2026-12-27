package cn.binarywang.wx.miniapp.bean;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 服务市场调用参数。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaServiceMarketRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 服务ID。 */
  @SerializedName("service")
  private String service;

  /** 接口名。 */
  @SerializedName("api")
  private String api;

  /** 服务商约定的JSON对象或字符串。 */
  @SerializedName("data")
  private JsonElement data;

  /** 调用方生成的唯一请求标识。 */
  @SerializedName("client_msg_id")
  private String clientMsgId;

  /** 异步接口须传true。 */
  @SerializedName("async")
  private Boolean async;
}
