package com.github.binarywang.wxpay.bean.brandcard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 当前生效的交易连接名片规则。 */
@Getter
@Setter
@Accessors(chain = true)
public class BrandCardLinkPage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("total_num")
  private Long totalNum;

  @SerializedName("active_link_list")
  private List<ActiveLink> activeLinkList;

  @SerializedName("page_index")
  private Integer pageIndex;

  @SerializedName("page_size")
  private Integer pageSize;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ActiveLink implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("payment_scene")
    private String paymentScene;

    @SerializedName("appid_list")
    private List<String> appidList;

    @SerializedName("card_link_mchid")
    private String cardLinkMchid;

    @SerializedName("service_id")
    private String serviceId;
  }
}
