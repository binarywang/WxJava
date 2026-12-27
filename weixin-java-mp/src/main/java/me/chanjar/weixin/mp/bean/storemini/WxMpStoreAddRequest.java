package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 门店小程序新增门店。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreAddRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 地图地点ID。 */
  @SerializedName("map_poi_id")
  private String mapPoiId;

  /** 门店图片列表的JSON字符串。 */
  @SerializedName("pic_list")
  private String picList;

  @SerializedName("contract_phone")
  private String contractPhone;

  /** 营业时间。 */
  @SerializedName("hour")
  private String hour;

  /** 经营资质证件号。 */
  @SerializedName("credential")
  private String credential;

  @SerializedName("company_name")
  private String companyName;

  @SerializedName("card_id")
  private String cardId;

  /** 非复用主体时最多5个临时素材ID。 */
  @SerializedName("qualification_list")
  private List<String> qualificationList;

  /** 迁移原门店时填写。 */
  @SerializedName("poi_id")
  private String poiId;
}
