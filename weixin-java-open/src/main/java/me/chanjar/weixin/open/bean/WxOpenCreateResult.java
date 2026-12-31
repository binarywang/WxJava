package me.chanjar.weixin.open.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * <pre>
 * 创建开放平台帐号结果
 * </pre>
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString(exclude = {"openAppid"})
public class WxOpenCreateResult implements Serializable {
  private static final long serialVersionUID = -3210984567231094511L;

  @SerializedName("open_appid")
  private String openAppid;

  @SerializedName("errcode")
  private String errcode;

  @SerializedName("errmsg")
  private String errmsg;

  public static WxOpenCreateResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, WxOpenCreateResult.class);
  }

}
