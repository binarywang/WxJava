package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import java.lang.reflect.Type;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 门店详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreDetail implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("poi_id")
  private String poiId;

  @SerializedName("business_name")
  private String businessName;

  @SerializedName("telephone")
  private String telephone;

  @SerializedName("categories")
  private List<String> categories;

  @SerializedName("city")
  private String city;

  @SerializedName("province")
  private String province;

  @SerializedName("district")
  private String district;

  @SerializedName("address")
  private String address;

  @SerializedName("longitude")
  private Double longitude;

  @SerializedName("latitude")
  private Double latitude;

  @SerializedName("photo_list")
  private List<Photo> photoList;

  @SerializedName("open_time")
  private String openTime;

  /** 1通过，2审核中，3失败。 */
  @SerializedName("status")
  private Integer status;

  @SerializedName("qualification_name")
  private String qualificationName;

  @SerializedName("qualification_num")
  private String qualificationNum;

  @SerializedName("qualification_list")
  private List<String> qualificationList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Photo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("photo_url")
    private String photoUrl;
  }

  // 参数表直接列出门店字段，返回示例将其放在 base_info 中。
  static class Adapter implements JsonDeserializer<WxMpStoreDetail> {
    @Override
    public WxMpStoreDetail deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
      JsonObject object = json.getAsJsonObject();
      if (object.has("base_info")) {
        object = object.getAsJsonObject("base_info");
      }
      return context.deserialize(object, WxMpStoreDetail.class);
    }
  }
}
