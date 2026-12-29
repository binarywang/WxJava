package cn.binarywang.wx.miniapp.bean.b2b.storeassistant;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * B2b 门店助手模板消息下发请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/notify/api_retailnotifybusiness.html">模板消息列表及下发</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaB2bRetailNotifyBusinessRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 模板消息类型枚举值（必填）。 */
  @SerializedName("type")
  private Integer type;

  /** 门店负责人 openid 列表，每次最多发送 200 个 openid（必填）。 */
  @SerializedName("to_user_list")
  private List<String> toUserList;

  /** 消息内容，为 JSON 格式的字符串（可选）。 */
  @SerializedName("content")
  private String content;
}
