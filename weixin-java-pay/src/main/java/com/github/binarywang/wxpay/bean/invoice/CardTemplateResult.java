package com.github.binarywang.wxpay.bean.invoice;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import java.io.Serializable;
/**
 * 电子发票卡券模板结果。
 *
 * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792562">创建电子发票卡券模板</a>
 */
@Data public class CardTemplateResult implements Serializable {
  private static final long serialVersionUID = 1L;
  @SerializedName("card_appid") private String cardAppid;
  @SerializedName("card_id") private String cardId;
  /**
   * 专用发票卡券模板 ID.
   */
  @SerializedName("special_fapiao_card_id") private String specialFapiaoCardId;
}
