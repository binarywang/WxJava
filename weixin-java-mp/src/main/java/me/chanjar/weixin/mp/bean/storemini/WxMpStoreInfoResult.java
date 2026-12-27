package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 门店详情查询结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreInfoResult extends WxMpStoreMiniResult {
  private static final long serialVersionUID = 1L;

  @SerializedName("business")
  @JsonAdapter(WxMpStoreDetail.Adapter.class)
  private WxMpStoreDetail business;
}
