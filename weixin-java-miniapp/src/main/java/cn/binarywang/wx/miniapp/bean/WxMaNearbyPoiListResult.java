package cn.binarywang.wx.miniapp.bean;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/** 附近地点列表及剩余名额。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaNearbyPoiListResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private Data data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Data implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("max_apply_num")
    private Integer maxApplyNum;

    @SerializedName("left_apply_num")
    private Integer leftApplyNum;

    /** 微信返回的地点列表JSON字符串。 */
    @SerializedName("data")
    private String data;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class PoiList implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("poi_list")
    private List<Poi> poiList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Poi implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("poi_id")
    private String poiId;

    @SerializedName("qualification_address")
    private String qualificationAddress;

    @SerializedName("qualification_num")
    private String qualificationNum;

    @SerializedName("audit_status")
    private Integer auditStatus;

    @SerializedName("display_status")
    private Integer displayStatus;

    @SerializedName("refuse_reason")
    private String refuseReason;
  }

  /**
   * 读取 data.data 中的 poi_list，保留原始 JSON 以便访问扩展字段。
   *
   * @return 附近地点，未返回地点时为空列表
   */
  public List<Poi> getPoiList() {
    if (data == null || data.getData() == null || data.getData().trim().isEmpty()) {
      return Collections.emptyList();
    }
    PoiList list = WxMaGsonBuilder.create().fromJson(data.getData(), PoiList.class);
    return list == null || list.getPoiList() == null ? Collections.emptyList() : list.getPoiList();
  }
}
