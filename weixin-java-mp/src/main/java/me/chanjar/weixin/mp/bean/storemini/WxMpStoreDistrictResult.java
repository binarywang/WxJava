package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 省市区信息，result 依次为省、市、区的列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreDistrictResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("status")
  private Integer status;

  @SerializedName("message")
  private String message;

  @SerializedName("data_version")
  private String dataVersion;

  @SerializedName("result")
  private List<List<District>> result;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class District implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("fullname")
    private String fullname;

    @SerializedName("pinyin")
    private List<String> pinyin;

    @SerializedName("location")
    private Location location;

    @SerializedName("cidx")
    private List<Integer> cidx;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Location implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("lat")
    private Double lat;

    @SerializedName("lng")
    private Double lng;
  }
}
