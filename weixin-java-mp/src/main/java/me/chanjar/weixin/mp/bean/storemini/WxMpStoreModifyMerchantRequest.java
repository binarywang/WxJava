package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 修改门店小程序信息。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreModifyMerchantRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 不修改时传空字符串。 */
  @SerializedName("headimg_mediaid")
  private String headImgMediaId;

  /** 不修改时传空字符串。 */
  @SerializedName("intro")
  private String intro;
}
