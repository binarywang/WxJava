package cn.binarywang.wx.miniapp.bean.freightinsurance;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.List;

/** 拉取充值订单信息响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceGetPayOrderListResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("total")
  private Integer total;

  @SerializedName("list")
  private List<Item> list;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_id")
    private Long orderId;

    @SerializedName("order_status")
    private Integer orderStatus;

    @SerializedName("total_price")
    private Long totalPrice;

    @SerializedName("create_time")
    private Long createTime;

    @SerializedName("pay_time")
    private Long payTime;

    /** 是否可退款，1 表示可退款，0 表示不可退款。 */
    @JsonAdapter(RefundFlagDeserializer.class)
    @SerializedName("can_refund")
    private Integer canRefund;

    @SerializedName("refund_time")
    private Long refundTime;

    @SerializedName("refund_status")
    private Integer refundStatus;

    @SerializedName("refund_amt")
    private Long refundAmt;
  }

  // 文档字段表为数字，示例为布尔值，统一为数值标记。
  private static class RefundFlagDeserializer implements JsonDeserializer<Integer> {
    @Override
    public Integer deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
      if (json.getAsJsonPrimitive().isBoolean()) {
        return json.getAsBoolean() ? 1 : 0;
      }
      return json.getAsInt();
    }
  }
}
