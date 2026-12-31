package me.chanjar.weixin.open.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;

/**
 * 文档地址：https://developers.weixin.qq.com/doc/oplatform/openApi/openplatform-management/api_getopenaccount.html
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"openAppid"})
public class WxOpenGetResult extends WxOpenResult implements Serializable {

  private static final long serialVersionUID = -1196242565823312696L;

  @SerializedName("open_appid")
  private String openAppid;

  public static WxOpenGetResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, WxOpenGetResult.class);
  }

}
