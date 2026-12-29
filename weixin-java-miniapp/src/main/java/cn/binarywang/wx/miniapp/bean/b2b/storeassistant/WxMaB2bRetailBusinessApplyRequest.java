package cn.binarywang.wx.miniapp.bean.b2b.storeassistant;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * B2b 门店助手申请开通流程请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/store_assistant/api_retailbusinessapply.html">开通流程</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaB2bRetailBusinessApplyRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 主营商品类型（必填）。
   * 可选项："食品", "饮料", "乳制品", "酒水", "生鲜果蔬", "调味品", "日化个护", "文具", "鞋服/配饰", "家居", "母婴/玩具", "数码3C", "其他"。
   */
  @SerializedName("goods_type_list")
  private List<String> goodsTypeList;

  /**
   * 主要线下销售渠道（必填）。
   * 可选项："杂货店", "便利店", "超市", "餐饮店", "母婴店", "烟酒店", "其他"。
   */
  @SerializedName("goods_sale_list")
  private List<String> goodsSaleList;

  /**
   * 门店覆盖数（必填）。
   * 可选项："0-5千", "5千-1万", "1万-10万", "10万-50万", "50万以上"。
   */
  @SerializedName("cover_num")
  private String coverNum;

  /**
   * 所需服务类型（必填）。
   * 可选项："门店订货", "门店促销", "门店活动执行", "门店直播", "其他"。
   */
  @SerializedName("service_list")
  private List<String> serviceList;

  /** 小程序方案概述，长度限制 21-100 字（必填）。 */
  @SerializedName("description")
  private String description;

  /** 联系人姓名，长度限制 1-7 字（必填）。 */
  @SerializedName("contact_name")
  private String contactName;

  /** 联系人手机号（必填）。 */
  @SerializedName("contact_phone")
  private String contactPhone;

  /** 联系人邮箱（必填）。 */
  @SerializedName("contact_email")
  private String contactEmail;
}
