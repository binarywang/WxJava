package me.chanjar.weixin.mp.bean.draft;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 草稿箱-获取商品卡片DOM结构请求参数.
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
public class WxMpDraftProductCardRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商品id（必填）
   */
  @SerializedName("product_id")
  private String productId;

  /**
   * 文章类型（必填），当前支持：图片消息(newspic)、图文消息(news)
   *
   * @see me.chanjar.weixin.common.api.WxConsts.ArticleType
   */
  @SerializedName("article_type")
  private String articleType;

  /**
   * 卡片类型（必填），当前支持：大卡(0)、小卡(1)、文字链接(2)、条卡(3)
   */
  @SerializedName("card_type")
  private Integer cardType;

  @Override
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }
}
