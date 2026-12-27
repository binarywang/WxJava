package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 新增或完整更新团购优惠的商品数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class LocalProductWriteParam<T> extends LocalProductFields {
  private static final long serialVersionUID = 1L;

  /** 须核验其他资质时提交，创建使用数值 ID，更新使用字符串 ID。 */
  @JsonProperty("product_qua_infos")
  private Qualification<T> productQuaInfos;
  /** 售卖单元列表；库存由库存管理接口设置。 */
  private List<LocalProductSku> skus;
}
