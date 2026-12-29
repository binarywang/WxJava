package me.chanjar.weixin.mp.bean.draft;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 草稿箱-获取商品卡片DOM结构返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/draftbox/shop/api_ecsgetproductcardinfo.html">获取商品卡片的DOM结构</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class WxMpDraftProductCardInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商品 key，部分文章类型插入商品卡片需要该 key
   */
  @SerializedName("product_key")
  private String productKey;

  /**
   * 商品卡 DOM 结构，多数文章类型插入商品卡片需要 DOM 结构
   */
  @SerializedName("DOM")
  private String dom;

  public static WxMpDraftProductCardInfo fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, WxMpDraftProductCardInfo.class);
  }
}
