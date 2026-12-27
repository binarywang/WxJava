package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 门店小程序接口调用结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreMiniResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("errcode")
  private Integer errcode;

  @SerializedName("errmsg")
  private String errmsg;
}
