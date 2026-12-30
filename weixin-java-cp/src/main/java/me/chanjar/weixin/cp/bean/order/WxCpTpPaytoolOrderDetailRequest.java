package me.chanjar.weixin.cp.bean.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;

/**
 * 获取收款订单详情请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98054">获取收款订单详情</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"nonceStr", "sig"})
@Accessors(chain = true)
public class WxCpTpPaytoolOrderDetailRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("order_id")
  private String orderId;

  @SerializedName("nonce_str")
  private String nonceStr;

  @SerializedName("ts")
  private Long ts;

  @SerializedName("sig")
  private String sig;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
