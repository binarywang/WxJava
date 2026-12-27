package cn.binarywang.wx.miniapp.bean.vod;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 短剧合作推广活动响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaDramaFinderEventResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 推广活动数组。 */
  @SerializedName("finder_event_list")
  private List<WxMaDramaFinderEvent> finderEventList;
}
