package me.chanjar.weixin.channel.bean.window.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

import java.util.List;

/**
 * 获取账号收集的留资数据详情
 * @author imyzt
 * @date 2024/01/27
 * @deprecated 请迁移至 {@link com.binarywang.wxjava.store.bean.window.response.GetWindowProductListResponse}。
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Deprecated
public class GetWindowProductListResponse extends WxChannelBaseResponse {

  private static final long serialVersionUID = 1L;

  /**
   * 商品列表
   */
  private List<ProductInfo> products;

  /**
   * 本次翻页的上下文，用于顺序翻页请求
   */
  @JsonProperty("last_buffer")
  private String lastBuffer;

  /**
   * 商品总数
   */
  @JsonProperty("total_num")
  private int totalNum;

  /**
   * 商品信息类
   */
  @Data
  public static class ProductInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 橱窗商品id
     */
    @JsonProperty("product_id")
    private String productId;

    /**
     * 商品来源店铺的appid
     */
    private String appid;

    /**
     * 对于带货商品会返回，代表商品在货源小店中的商品id
     */
    @JsonProperty("out_product_id")
    private String outProductId;

    /**
     * 商品来源：0来源店铺的自营商品，1来源选品中心的带货商品
     */
    @JsonProperty("product_source")
    private Integer productSource;
  }
}
