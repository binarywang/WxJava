package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 更新门店信息。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreUpdateRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 门店ID。 */
  @SerializedName("poi_id")
  private String poiId;

  @SerializedName("map_poi_id")
  private String mapPoiId;

  /** 门店图片列表的JSON字符串。 */
  @SerializedName("pic_list")
  private String picList;

  @SerializedName("contract_phone")
  private String contractPhone;

  @SerializedName("hour")
  private String hour;

  @SerializedName("card_id")
  private String cardId;
}
