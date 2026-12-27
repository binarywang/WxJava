package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 地图搜索结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreSearchMapResult extends WxMpStoreMiniResult {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private Data data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Data implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("item")
    private List<Place> item;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Place implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("branch_name")
    private String branchName;

    @SerializedName("address")
    private String address;

    @SerializedName("longitude")
    private Double longitude;

    @SerializedName("latitude")
    private Double latitude;

    @SerializedName("telephone")
    private String telephone;

    @SerializedName("category")
    private String category;

    /** 添加门店时使用的地图地点ID。 */
    @SerializedName("sosomap_poi_uid")
    private String sosomapPoiUid;

    @SerializedName("data_supply")
    private Integer dataSupply;

    @SerializedName("pic_urls")
    private List<String> picUrls;

    @SerializedName("card_id_list")
    private List<String> cardIdList;
  }
}
