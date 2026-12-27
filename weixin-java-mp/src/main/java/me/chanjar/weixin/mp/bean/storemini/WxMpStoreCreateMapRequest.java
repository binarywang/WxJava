package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 地图门店创建信息。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreCreateMapRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("name")
  private String name;

  @SerializedName("longitude")
  private String longitude;

  @SerializedName("latitude")
  private String latitude;

  @SerializedName("province")
  private String province;

  @SerializedName("city")
  private String city;

  @SerializedName("district")
  private String district;

  @SerializedName("address")
  private String address;

  @SerializedName("category")
  private String category;

  @SerializedName("telephone")
  private String telephone;

  /** 门店图片URL。 */
  @SerializedName("photo")
  private String photo;

  /** 营业执照URL。 */
  @SerializedName("license")
  private String license;

  @SerializedName("introduct")
  private String introduct;

  @SerializedName("districtid")
  private String districtId;

  /** 迁移已有门店时填写。 */
  @SerializedName("poi_id")
  private String poiId;
}
