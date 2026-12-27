package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class DisplayInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("name")
  private String name;

  @SerializedName("image_url")
  private String imageUrl;

  @SerializedName("background_url")
  private String backgroundUrl;

  @SerializedName("detail_image_url_list")
  private List<String> detailImageUrlList;

  @SerializedName("original_price")
  private Long originalPrice;

  @SerializedName("combo_package_list")
  private List<ComboPackage> comboPackageList;
}
