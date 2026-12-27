package cn.binarywang.wx.miniapp.bean.shop.request.shipping;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/** 申请变更小程序交易类型的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaTradeTypeApplication implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 目标交易类型。1 为综合类，2 为实物电商类，3 为线下服务类，4 为在线服务类。 */
  @SerializedName("trade_type")
  private Integer tradeType;

  /** 证明材料，最多 10 项，其中视频最多 3 项。 */
  @SerializedName("material_list")
  private List<Material> materialList;

  /** 详细的申请理由。 */
  private String reason;

  /** 申请所需的单项证明材料。 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Material implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1 为图片，2 为视频。 */
    private Integer type;

    /** 新增临时素材接口返回的媒体 ID。 */
    @SerializedName("media_id")
    private String mediaId;
  }
}
