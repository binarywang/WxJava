package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class Choice implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("name")
  private String name;

  @SerializedName("price")
  private Long price;

  @SerializedName("count")
  private Integer count;

  @SerializedName("image_url")
  private String imageUrl;

  @SerializedName("mini_program_appid")
  private String miniProgramAppid;

  @SerializedName("mini_program_path")
  private String miniProgramPath;
}
