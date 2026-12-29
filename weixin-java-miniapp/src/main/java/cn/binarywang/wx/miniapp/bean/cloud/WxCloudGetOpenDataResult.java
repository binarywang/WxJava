package cn.binarywang.wx.miniapp.bean.cloud;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 获取 cloudID 对应的开放数据响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cloudbase/others/api_getopendata.html">获取cloudID对应的数据</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCloudGetOpenDataResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 开放数据列表。 */
  @SerializedName("data_list")
  private List<OpenDataItem> dataList;

  /** 单条开放数据。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class OpenDataItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** cloudID。 */
    @SerializedName("cloud_id")
    private String cloudId;

    /** 数据详情 JSON 字符串。 */
    @SerializedName("json")
    private String json;
  }
}
