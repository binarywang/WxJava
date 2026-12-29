package cn.binarywang.wx.miniapp.bean.b2b.storeassistant;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * B2b 门店助手全量授权门店查询响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/store_assistant/api_getretailopenidlist.html">全量授权门店查询</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaB2bGetRetailOpenidListResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** openid 列表。 */
  @SerializedName("openid_list")
  private List<String> openidList;

  /** 分页上下文。 */
  @SerializedName("page_context")
  private String pageContext;
}
