package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 该 API 用于查询公众号或小程序是否绑定的开放平台帐号。
 * 文档地址：https://developers.weixin.qq.com/doc/oplatform/openApi/miniprogram-management/basic-info-management/api_getbindopenaccount.html
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString
public class WxOpenHaveResult extends WxOpenResult implements Serializable {
  private static final long serialVersionUID = 5102938471029384711L;

  @SerializedName("have_open")
  private Boolean haveOpen;

  public static WxOpenHaveResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, WxOpenHaveResult.class);
  }

}
