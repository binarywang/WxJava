package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 搜索地图地点。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreSearchMapRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 行政区ID。 */
  @SerializedName("districtid")
  private Integer districtId;

  /** 搜索关键字。 */
  @SerializedName("keyword")
  private String keyword;
}
