package me.chanjar.weixin.mp.bean.nontax;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 微信非税缴费-获取缴费订单详情返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxgetorder.html">获取缴费订单详情</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class WxMpNontaxGetOrderResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 返回码
   */
  @SerializedName("errcode")
  private Integer errcode;

  /**
   * 返回码描述
   */
  @SerializedName("errmsg")
  private String errmsg;

  /**
   * appid
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 用户标识（敏感信息）
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 订单号
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 订单创建时间（时间戳，单位为秒）
   */
  @SerializedName("create_time")
  private Long createTime;

  /**
   * 订单支付成功时间（时间戳，单位为秒）
   */
  @SerializedName("pay_finish_time")
  private Long payFinishTime;

  /**
   * 描述（服务名称）
   */
  @SerializedName("desc")
  private String desc;

  /**
   * 总金额，单位为分
   */
  @SerializedName("fee")
  private Long fee;

  /**
   * 币种：1 人民币；2 美元
   */
  @SerializedName("fee_type")
  private Integer feeType;

  /**
   * 支付交易单号
   */
  @SerializedName("trans_id")
  private String transId;

  /**
   * 订单总状态：1 还没支付；3 或 4 支付成功；5 已退款；6 退款中；12 超时未支付订单自动关闭
   */
  @SerializedName("status")
  private Integer status;

  /**
   * 银行 id（由微信非税平台分配的全局唯一 id）
   */
  @SerializedName("bank_id")
  private String bankId;

  /**
   * 银行名称
   */
  @SerializedName("bank_name")
  private String bankName;

  /**
   * 银行账号（敏感信息）
   */
  @SerializedName("bank_account")
  private String bankAccount;

  /**
   * 退款完成时间（时间戳，单位为秒）
   */
  @SerializedName("refund_finish_time")
  private Long refundFinishTime;

  /**
   * 退款原因
   */
  @SerializedName("refund_reason")
  private String refundReason;

  /**
   * 退款订单号
   */
  @SerializedName("refund_order_id")
  private String refundOrderId;

  /**
   * 退款时传入的外部单号
   */
  @SerializedName("refund_out_id")
  private String refundOutId;

  /**
   * 缴费通知书编号（根据下单请求的参数返回）
   */
  @SerializedName("payment_notice_no")
  private String paymentNoticeNo;

  /**
   * 订单号（根据下单请求的参数返回）
   */
  @SerializedName("order_no")
  private String orderNo;

  /**
   * 执收单位编码
   */
  @SerializedName("department_code")
  private String departmentCode;

  /**
   * 执收单位名称
   */
  @SerializedName("department_name")
  private String departmentName;

  /**
   * 通知书类型
   */
  @SerializedName("payment_notice_type")
  private Integer paymentNoticeType;

  /**
   * 行政区划代码
   */
  @SerializedName("region_code")
  private String regionCode;

  /**
   * 缴费子项目详情
   */
  @SerializedName("items")
  private List<WxMpNontaxFeeItem> items;

  /**
   * 票据类型编码
   */
  @SerializedName("bill_type_code")
  private String billTypeCode;

  /**
   * 票据号码
   */
  @SerializedName("bill_no")
  private String billNo;

  /**
   * 应收款信息来源，1：财政；2：委办局
   */
  @SerializedName("payment_info_source")
  private Integer paymentInfoSource;

  /**
   * 部分退款信息（兼容接口返回对象数组或单对象）
   */
  @SerializedName("partial_refund_info")
  @JsonAdapter(FlexibleObjectListDeserializer.class)
  private List<PartialRefundInfo> partialRefundInfo;

  /**
   * 通知历史
   */
  @SerializedName("notify_history")
  @JsonAdapter(FlexibleObjectListDeserializer.class)
  private List<NotifyHistory> notifyHistory;

  /**
   * 场景："biz" 微信公众号、"ctiyservice" 城市服务、"miniprogram" 小程序、"offline" 线下二维码、"pc" pc机、"app" 手机app、"other" 其它
   */
  @SerializedName("scene")
  private String scene;

  public static WxMpNontaxGetOrderResult fromJson(String json) {
    return WxMpGsonBuilder.create().fromJson(json, WxMpNontaxGetOrderResult.class);
  }

  /**
   * 部分退款信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class PartialRefundInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 退款订单号
     */
    @SerializedName("refund_order_id")
    private String refundOrderId;

    /**
     * 退款原因
     */
    @SerializedName("refund_reason")
    private String refundReason;

    /**
     * 退款金额，单位为分
     */
    @SerializedName("refund_fee")
    private Long refundFee;

    /**
     * 退款完成时间（时间戳，单位为秒）
     */
    @SerializedName("refund_finish_time")
    private Long refundFinishTime;

    /**
     * 退款时传入的外部单号
     */
    @SerializedName("refund_out_id")
    private String refundOutId;

    /**
     * 退款状态；5：已退款；6：退款中
     */
    @SerializedName("refund_status")
    private Integer refundStatus;
  }

  /**
   * 通知历史.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class NotifyHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 第三方 appid
     */
    @SerializedName("appid")
    private String appid;

    /**
     * 第三方名字
     */
    @SerializedName("name")
    private String name;

    /**
     * 通知详情（第一次和最后一次通知）
     */
    @SerializedName("notify_detail")
    @JsonAdapter(FlexibleObjectListDeserializer.class)
    private List<NotifyDetail> notifyDetail;

    /**
     * 通知次数
     */
    @SerializedName("notify_cnt")
    private Integer notifyCnt;
  }

  /**
   * 通知详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class NotifyDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 通知时间（时间戳，单位为秒）
     */
    @SerializedName("notify_time")
    private Long notifyTime;

    /**
     * 微信后台通知总返回码
     */
    @SerializedName("ret")
    private Integer ret;

    /**
     * 微信后台通知总返回信息
     */
    @SerializedName("ret_errmsg")
    private String retErrmsg;

    /**
     * 耗时，单位为毫秒
     */
    @SerializedName("cost_time")
    private Long costTime;

    /**
     * 带在 url 参数上的一次请求的随机字符串
     */
    @SerializedName("wxnontaxstr")
    private String wxnontaxstr;

    /**
     * 订单状态；3 或 4：支付成功；5：已退款
     */
    @SerializedName("status")
    private Integer status;

    /**
     * 第三方接收通知的 url
     */
    @SerializedName("url")
    private String url;

    /**
     * 第三方返回码；0 成功；210 数据格式错误；232 缴款通知书已缴费；236 不允许在该银行缴费；298 解密失败；299 系统错误；300 签名错误
     */
    @SerializedName("errcode")
    private Integer errcode;

    /**
     * 第三方返回信息，如非空，为错误原因
     */
    @SerializedName("errmsg")
    private String errmsg;

    /**
     * 第三方的返回
     */
    @SerializedName("third_resp")
    private String thirdResp;

    /**
     * 第三方的返回解密出的 data
     */
    @SerializedName("third_resp_data")
    private String thirdRespData;
  }

  /**
   * 兼容 JSON 数组与单对象结构的反序列化适配器.
   */
  public static class FlexibleObjectListDeserializer implements JsonDeserializer<List<?>> {
    @Override
    public List<?> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
      throws JsonParseException {
      if (json == null || json.isJsonNull()) {
        return null;
      }
      Type elementType = Object.class;
      if (typeOfT instanceof ParameterizedType) {
        Type[] typeArgs = ((ParameterizedType) typeOfT).getActualTypeArguments();
        if (typeArgs.length > 0) {
          elementType = typeArgs[0];
        }
      }
      if (json.isJsonArray()) {
        List<Object> list = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray()) {
          list.add(context.deserialize(element, elementType));
        }
        return list;
      }
      if (json.isJsonObject()) {
        return new ArrayList<>(Collections.singletonList(context.deserialize(json, elementType)));
      }
      throw new JsonParseException("预期 JSON 数组或对象，实际类型为: " + json.getClass().getSimpleName());
    }
  }
}
