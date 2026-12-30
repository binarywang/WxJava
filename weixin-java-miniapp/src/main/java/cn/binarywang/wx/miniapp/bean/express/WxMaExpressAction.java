package cn.binarywang.wx.miniapp.bean.express;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

/**
 * 物流助手运单轨迹更新节点（add_express_path）.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/logistics.onPathUpdate.html">运单轨迹更新事件</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaExpressAction implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 轨迹节点 Unix 时间戳. */
  @SerializedName("ActionTime")
  @WxXmlAlias("ActionTime")
  private Long actionTime;

  /** 轨迹节点类型. */
  @SerializedName("ActionType")
  @WxXmlAlias("ActionType")
  private Integer actionType;

  /** 轨迹节点详情. */
  @SerializedName("ActionMsg")
  @WxXmlAlias("ActionMsg")
  @WxXmlCData
  private String actionMsg;

  /** 纬度（可选）. */
  @SerializedName("Lat")
  @WxXmlAlias("Lat")
  private String lat;

  /** 经度（可选）. */
  @SerializedName("Lng")
  @WxXmlAlias("Lng")
  private String lng;
}
