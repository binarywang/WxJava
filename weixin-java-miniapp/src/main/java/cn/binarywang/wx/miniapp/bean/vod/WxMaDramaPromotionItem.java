package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 短剧合作推广计划状态。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaDramaPromotionItem implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 短剧提审方小程序 AppID。 */
  @SerializedName("src_appid")
  private String srcAppid;

  /** 剧目 ID，按官方协议以字符串表示。 */
  @SerializedName("drama_id")
  private String dramaId;

  /** 推广状态。0 为未加入，1 为审核中，2 为通过，3 为拒绝，4 为退出中，5 为已下架。 */
  private Integer status;
}
