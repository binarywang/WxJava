package cn.binarywang.wx.miniapp.bean.b2b.storeassistant;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * B2b 门店助手消息效果数据查询请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/notify/api_getretailmessagelist.html">消息效果数据查询</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaB2bGetRetailMessageListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 分页起始位置，从 0 开始计数，默认 0。 */
  @SerializedName("start")
  private Integer start;

  /** 每页返回数据条数上限，最大 1000，默认 20。 */
  @SerializedName("offset")
  private Integer offset;

  /** 开始时间，格式 xxxx-yy-zz，如 2024-08-01。 */
  @SerializedName("begin_date")
  private String beginDate;

  /** 结束时间，格式 xxxx-yy-zz，如 2024-08-10。 */
  @SerializedName("end_date")
  private String endDate;
}
