package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import java.lang.reflect.Type;
import java.util.ArrayList;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/** 门店分页列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStorePageResult extends WxMpStoreMiniResult {
  private static final long serialVersionUID = 1L;

  @SerializedName("business_list")
  @JsonAdapter(BusinessListAdapter.class)
  private List<WxMpStoreDetail> businessList;

  @SerializedName("total_count")
  private Integer totalCount;

  static class BusinessListAdapter implements JsonDeserializer<List<WxMpStoreDetail>> {
    @Override
    public List<WxMpStoreDetail> deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
      List<WxMpStoreDetail> result = new ArrayList<>();
      WxMpStoreDetail.Adapter adapter = new WxMpStoreDetail.Adapter();
      for (JsonElement item : json.getAsJsonArray()) {
        result.add(adapter.deserialize(item, WxMpStoreDetail.class, context));
      }
      return result;
    }
  }
}
