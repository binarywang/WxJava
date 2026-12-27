package cn.binarywang.wx.miniapp.bean.vod;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 剧目播放授权变更的响应。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaVodDramaAuthorizationResultResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 各剧目的操作结果。 */
  private List<DramaResult> result;

  /** 单个剧目的操作结果。 */
  @Data
  public static class DramaResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 剧目 ID。 */
    @SerializedName("drama_id")
    private Long dramaId;

    /** 操作错误码。 */
    private Integer errcode;

    /** 操作错误信息。 */
    private String errmsg;
  }
}
