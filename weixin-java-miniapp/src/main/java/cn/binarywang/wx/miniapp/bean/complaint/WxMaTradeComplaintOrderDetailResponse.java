package cn.binarywang.wx.miniapp.bean.complaint;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

/** 交易保障投诉单的详情和处理进度。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaTradeComplaintOrderDetailResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 投诉单资料。 */
  private ComplaintOrder complaintOrder;

  /** 投诉进度。 */
  @JsonAdapter(ItemDeserializer.class)
  private List<ProgressItem> item;

  /** 退货运单。 */
  private ReturnBill returnBill;

  @Data
  public static class ComplaintOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private String complaintOrderId;

    @SerializedName(value = "openid", alternate = "openId")
    private String openid;

    private Long createTime;
    private String phoneNumber;
    private Integer type;
    private Integer status;
    private CustomerMaterial customerMaterial;
    private String orderId;
    private String outTradeNo;
    private String productName;
    private Long payTime;
    private String totalCost;
    private Long expireTime;
    private String headImgUrl;
    private String nickName;
    private Integer appealState;
  }

  @Data
  public static class CustomerMaterial implements Serializable {
    private static final long serialVersionUID = 1L;

    private String content;

    /** 投诉图片 CDN 地址，有效期由微信控制。 */
    private List<String> mediaIdList;
  }

  @Data
  public static class ProgressItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer itemType;
    private Long time;
    private String content;
    private List<String> mediaIdList;
    private String phoneNumber;
    private Integer blameResult;
    private String nickName;
    private Integer appealItemType;
  }

  @Data
  public static class ReturnBill implements Serializable {
    private static final long serialVersionUID = 1L;

    private String returnId;
    private String waybillId;
    private String deliveryName;
    private Integer orderStatus;
  }

  static final class ItemDeserializer implements JsonDeserializer<List<ProgressItem>> {
    @Override
    public List<ProgressItem> deserialize(JsonElement value, Type type, JsonDeserializationContext context) {
      if (value.isJsonObject()) {
        return Collections.singletonList(context.deserialize(value, ProgressItem.class));
      }
      return context.deserialize(value, type);
    }
  }
}
