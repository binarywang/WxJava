package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 地图门店审核单。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreCreateMapResult extends WxMpStoreMiniResult {
  private static final long serialVersionUID = 1L;

  /** 地图接口原始错误信息。 */
  @SerializedName("error")
  private JsonElement error;

  @SerializedName("data")
  private Data data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Data implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("base_id")
    private Long baseId;

    @SerializedName("rich_id")
    private Long richId;
  }
}
