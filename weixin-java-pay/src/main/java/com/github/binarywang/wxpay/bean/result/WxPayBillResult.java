package com.github.binarywang.wxpay.bean.result;

import lombok.Data;
import lombok.NoArgsConstructor;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * 微信对账单结果类.
 *
 * @author DDLeEHi
 */
@Data
@NoArgsConstructor
public class WxPayBillResult implements Serializable {
  private static final Pattern DETAIL_SEPARATOR = Pattern.compile(",`");
  private static final String TOTAL_DEAL_COUNT = "总交易单数";
  private static final long serialVersionUID = -7687458652694204070L;

  @Override
  public String toString() {
    return WxGsonBuilder.create().toJson(this);
  }

  /**
   * 对账明细列表.
   */
  private List<WxPayBillInfo> billInfoList;
  /**
   * 总交易单数.
   */
  private String totalRecord;
  /**
   * 应结订单总金额.
   */
  private String totalFee;
  /**
   * 退款总金额.
   */
  private String totalRefundFee;
  /**
   * 充值券退款总金额.
   */
  private String totalCouponFee;
  /**
   * 手续费总金额.
   */
  private String totalPoundageFee;
  /**
   * 订单总金额.
   */
  private String totalAmount;
  /**
   * 申请退款总金额.
   */
  private String totalAppliedRefundFee;

  /**
   * 根据账单类型，从原始对账单字符串里构造出WxPayBillResult对象
   *
   * @param responseContent 原始对账单字符串
   * @param billType        账单类型
   * @return WxPayBillResult对象，未知类型返回 null
   * @throws IllegalArgumentException 已知类型的账单缺少汇总信息或明细列数不完整
   */
  public static WxPayBillResult fromRawBillResultString(String responseContent, String billType) {
    switch (billType) {
      case "ALL": {
        return fromRawBillResultString(responseContent);
      }
      case "SUCCESS": {
        return fromRawBillResultStringToSuccess(responseContent);
      }
      case "REFUND": {
        return fromRawBillResultStringToRefund(responseContent);
      }
      case "RECHARGE_REFUND": {
        return fromRawBillResultStringToRechargeRefund(responseContent);
      }
      default: {
        return null;
      }
    }
  }

  private static int summaryIndex(String content, String type) {
    int index = content == null ? -1 : content.lastIndexOf(TOTAL_DEAL_COUNT);
    if (index <= 0) {
      throw new IllegalArgumentException(type + " 账单缺少明细或汇总行");
    }
    return index;
  }

  private static String[] summaryFields(String summary, String type) {
    int lineEnd = summary.indexOf('\n');
    if (lineEnd < 0) {
      throw new IllegalArgumentException(type + " 账单缺少汇总数据行");
    }
    int columns = summary.substring(0, lineEnd).split(",", -1).length;
    String values = summary.substring(lineEnd + 1).trim();
    String[] valuesByColumn = values.split(",", -1);
    if (columns < 5 || values.contains("\n") || valuesByColumn.length != columns) {
      throw new IllegalArgumentException(type + " 账单汇总字段不足");
    }
    String[] fields = new String[columns + 1];
    for (int i = 0; i < columns; i++) {
      String value = valuesByColumn[i].trim();
      if (!value.startsWith("`") || value.substring(1).trim().isEmpty()) {
        throw new IllegalArgumentException(type + " 账单汇总第 " + (i + 1) + " 列为空或格式错误");
      }
      fields[i + 1] = value.substring(1).trim();
    }
    return fields;
  }

  private static List<WxPayBillInfo> parseDetails(String content, int summary, String type, int minimum,
                                                  Function<String[], WxPayBillInfo> mapper) {
    int headerEnd = content.indexOf('\n');
    if (headerEnd < 0 || headerEnd >= summary) {
      throw new IllegalArgumentException(type + " 账单缺少明细表头");
    }
    int columns = content.substring(0, headerEnd).split(",", -1).length;
    if (columns < minimum || ("ALL".equals(type) && columns > 24 && columns < 27)) {
      throw new IllegalArgumentException(type + " 账单明细表头字段不足");
    }
    List<WxPayBillInfo> results = new ArrayList<>();
    int start = headerEnd + 1;
    while (start < summary) {
      int end = content.indexOf('\n', start);
      if (end < 0 || end > summary) {
        end = summary;
      }
      String row = content.substring(start, end).trim();
      start = end + 1;
      if (row.isEmpty()) {
        continue;
      }
      String[] fields = DETAIL_SEPARATOR.split(row, -1);
      if (!row.startsWith("`") || fields.length != columns) {
        throw new IllegalArgumentException(type + " 账单明细第 " + (results.size() + 1) + " 条字段不完整");
      }
      fields[0] = fields[0].substring(1);
      results.add(mapper.apply(fields));
    }
    return results;
  }

  /**
   * 从原始对账单字符串里构造出WxPayBillResult对象，用于构建当日所有订单信息
   */
  private static WxPayBillResult fromRawBillResultString(String responseContent) {
    String type = "ALL";
    int index = summaryIndex(responseContent, type);
    String[] totalTempStr = summaryFields(responseContent.substring(index), type);

    List<WxPayBillInfo> results = parseDetails(responseContent, index, type, 24, tempStr -> {
      // 交易时间,公众账号ID,商户号,特约商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,
      // 应结订单金额,代金券金额,微信退款单号,商户退款单号,退款金额,充值券退款金额,退款类型,退款状态,商品名称,商户数据包,手续费,费率,
      // 订单金额,申请退款金额,费率备注  （开通免充值券后的结算对账单专有的三个字段）
      WxPayBillInfo result = new WxPayBillInfo();
      result.setTradeTime(tempStr[0].trim());
      result.setAppId(tempStr[1].trim());
      result.setMchId(tempStr[2].trim());
      result.setSubMchId(tempStr[3].trim());
      result.setDeviceInfo(tempStr[4].trim());
      result.setTransactionId(tempStr[5].trim());
      result.setOutTradeNo(tempStr[6].trim());
      result.setOpenId(tempStr[7].trim());
      result.setTradeType(tempStr[8].trim());
      result.setTradeState(tempStr[9].trim());
      result.setBankType(tempStr[10].trim());
      result.setFeeType(tempStr[11].trim());
      result.setTotalFee(tempStr[12].trim());
      result.setCouponFee(tempStr[13].trim());
      result.setRefundId(tempStr[14].trim());
      result.setOutRefundNo(tempStr[15].trim());
      result.setSettlementRefundFee(tempStr[16].trim());
      result.setCouponRefundFee(tempStr[17].trim());
      result.setRefundChannel(tempStr[18].trim());
      result.setRefundState(tempStr[19].trim());
      result.setBody(tempStr[20].trim());
      result.setAttach(tempStr[21].trim());
      result.setPoundage(tempStr[22].trim());
      result.setPoundageRate(tempStr[23].trim());

      if (tempStr.length > 24) {
        // 开通免充值券后的结算对账单
        result.setTotalAmount(tempStr[24].trim());
        result.setAppliedRefundAmount(tempStr[25].trim());
        result.setFeeRemark(tempStr[26].trim());
      }

      return result;
    });

    WxPayBillResult billResult = new WxPayBillResult();
    billResult.setBillInfoList(results);

    /*
     * 总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额 `48,`5.76,`1.42,`0.00,`0.01000,`5.76,`1.42
     * 参考以上格式进行取值
     */
    billResult.setTotalRecord(totalTempStr[1].trim());
    billResult.setTotalFee(totalTempStr[2].trim());
    billResult.setTotalRefundFee(totalTempStr[3].trim());
    billResult.setTotalCouponFee(totalTempStr[4].trim());
    billResult.setTotalPoundageFee(totalTempStr[5].trim());
    billResult.setTotalAmount(get(totalTempStr, 6));
    billResult.setTotalAppliedRefundFee(get(totalTempStr, 7));

    return billResult;
  }

  /**
   * 从原始对账单字符串里构造出WxPayBillResult对象，用于构建当日成功支付的订单
   */
  private static WxPayBillResult fromRawBillResultStringToSuccess(String responseContent) {
    String type = "SUCCESS";
    int index = summaryIndex(responseContent, type);
    String[] totalTempStr = summaryFields(responseContent.substring(index), type);

    List<WxPayBillInfo> results = parseDetails(responseContent, index, type, 20, tempStr -> {
      // 交易时间,公众账号ID,商户号,特约商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,
      // 应结订单金额,代金券金额,商品名称,商户数据包,手续费,费率,订单金额,费率备注
      WxPayBillInfo result = new WxPayBillInfo();
      result.setTradeTime(tempStr[0].trim());
      result.setAppId(tempStr[1].trim());
      result.setMchId(tempStr[2].trim());
      result.setSubMchId(tempStr[3].trim());
      result.setDeviceInfo(tempStr[4].trim());
      result.setTransactionId(tempStr[5].trim());
      result.setOutTradeNo(tempStr[6].trim());
      result.setOpenId(tempStr[7].trim());
      result.setTradeType(tempStr[8].trim());
      result.setTradeState(tempStr[9].trim());
      result.setBankType(tempStr[10].trim());
      result.setFeeType(tempStr[11].trim());
      result.setTotalFee(tempStr[12].trim());
      result.setCouponFee(tempStr[13].trim());
      result.setBody(tempStr[14].trim());
      result.setAttach(tempStr[15].trim());
      result.setPoundage(tempStr[16].trim());
      result.setPoundageRate(tempStr[17].trim());
      result.setTotalAmount(tempStr[18].trim());
      result.setFeeRemark(tempStr[19].trim());
      return result;
    });

    WxPayBillResult billResult = new WxPayBillResult();
    billResult.setBillInfoList(results);

    /*
     * 总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额 `31,`3.05,`0.00,`0.00,`0.02000,`3.05,`0.00
     * 参考以上格式进行取值
     */
    billResult.setTotalRecord(totalTempStr[1].trim());
    billResult.setTotalFee(totalTempStr[2].trim());
    billResult.setTotalRefundFee(totalTempStr[3].trim());
    billResult.setTotalCouponFee(totalTempStr[4].trim());
    billResult.setTotalPoundageFee(totalTempStr[5].trim());
    billResult.setTotalAmount(get(totalTempStr, 6));
    billResult.setTotalAppliedRefundFee(get(totalTempStr, 7));
    return billResult;
  }

  /**
   * 从原始对账单字符串里构造出WxPayBillResult对象，用于构建当日退款的订单
   */
  private static WxPayBillResult fromRawBillResultStringToRefund(String responseContent) {
    String type = "REFUND";
    int index = summaryIndex(responseContent, type);
    String[] totalTempStr = summaryFields(responseContent.substring(index), type);

    List<WxPayBillInfo> results = parseDetails(responseContent, index, type, 26, tempStr -> {
      // 交易时间,公众账号ID,商户号,子商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,总金额,代金券或立减优惠金额,
      // 退款申请时间,退款成功时间,微信退款单号,商户退款单号,退款金额,代金券或立减优惠退款金额,退款类型,退款状态,商品名称,商户数据包,手续费,费率
      WxPayBillInfo result = new WxPayBillInfo();
      result.setTradeTime(tempStr[0].trim());
      result.setAppId(tempStr[1].trim());
      result.setMchId(tempStr[2].trim());
      result.setSubMchId(tempStr[3].trim());
      result.setDeviceInfo(tempStr[4].trim());
      result.setTransactionId(tempStr[5].trim());
      result.setOutTradeNo(tempStr[6].trim());
      result.setOpenId(tempStr[7].trim());
      result.setTradeType(tempStr[8].trim());
      result.setTradeState(tempStr[9].trim());
      result.setBankType(tempStr[10].trim());
      result.setFeeType(tempStr[11].trim());
      result.setTotalFee(tempStr[12].trim());
      result.setCouponFee(tempStr[13].trim());
      result.setRefundTime(tempStr[14].trim());
      result.setRefundSuccessTime(tempStr[15].trim());
      result.setRefundId(tempStr[16].trim());
      result.setOutRefundNo(tempStr[17].trim());
      result.setSettlementRefundFee(tempStr[18].trim());
      result.setCouponRefundFee(tempStr[19].trim());
      result.setRefundChannel(tempStr[20].trim());
      result.setRefundState(tempStr[21].trim());
      result.setBody(tempStr[22].trim());
      result.setAttach(tempStr[23].trim());
      result.setPoundage(tempStr[24].trim());
      result.setPoundageRate(tempStr[25].trim());
      return result;
    });

    WxPayBillResult billResult = new WxPayBillResult();
    billResult.setBillInfoList(results);

    /*
     * 总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额 `2,`0.02,`0.0,`0.0,`0
     * 参考以上格式进行取值
     */
    billResult.setTotalRecord(totalTempStr[1].trim());
    billResult.setTotalFee(totalTempStr[2].trim());
    billResult.setTotalRefundFee(totalTempStr[3].trim());
    billResult.setTotalCouponFee(totalTempStr[4].trim());
    billResult.setTotalPoundageFee(totalTempStr[5].trim());
    billResult.setTotalAmount(get(totalTempStr, 6));
    billResult.setTotalAppliedRefundFee(get(totalTempStr, 7));

    return billResult;
  }

  /**
   * 从原始对账单字符串里构造出WxPayBillResult对象，用于构建当日充值退款订单
   */
  private static WxPayBillResult fromRawBillResultStringToRechargeRefund(String responseContent) {
    String type = "RECHARGE_REFUND";
    int index = summaryIndex(responseContent, type);
    String[] totalTempStr = summaryFields(responseContent.substring(index), type);

    List<WxPayBillInfo> results = parseDetails(responseContent, index, type, 26, tempStr -> {
      // 交易时间,公众账号ID,商户号,子商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,应结订单金额,代金券金额,
      // 退款申请时间,退款成功时间,微信退款单号,商户退款单号,退款金额,充值券退款金额,退款类型,退款状态,商品名称,商户数据包,返还手续费,费率,订单金额,申请退款金额
      WxPayBillInfo result = new WxPayBillInfo();
      result.setTradeTime(tempStr[0].trim());
      result.setAppId(tempStr[1].trim());
      result.setMchId(tempStr[2].trim());
      result.setSubMchId(tempStr[3].trim());
      result.setDeviceInfo(tempStr[4].trim());
      result.setTransactionId(tempStr[5].trim());
      result.setOutTradeNo(tempStr[6].trim());
      result.setOpenId(tempStr[7].trim());
      result.setTradeType(tempStr[8].trim());
      result.setTradeState(tempStr[9].trim());
      result.setBankType(tempStr[10].trim());
      result.setFeeType(tempStr[11].trim());
      result.setTotalFee(tempStr[12].trim());
      result.setCouponFee(tempStr[13].trim());
      result.setRefundTime(tempStr[14].trim());
      result.setRefundSuccessTime(tempStr[15].trim());
      result.setRefundId(tempStr[16].trim());
      result.setOutRefundNo(tempStr[17].trim());
      result.setSettlementRefundFee(tempStr[18].trim());
      result.setCouponRefundFee(tempStr[19].trim());
      result.setRefundChannel(tempStr[20].trim());
      result.setRefundState(tempStr[21].trim());
      result.setBody(tempStr[22].trim());
      result.setAttach(tempStr[23].trim());
      result.setPoundage(tempStr[24].trim());
      result.setPoundageRate(tempStr[25].trim());
      result.setTotalAmount(get(tempStr, 26, tempStr.length));
      result.setAppliedRefundAmount(get(tempStr, 27, tempStr.length));
      return result;
    });

    WxPayBillResult billResult = new WxPayBillResult();
    billResult.setBillInfoList(results);

    /*
     * 总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额 `2,`0.02,`0.0,`0.0,`0
     * 参考以上格式进行取值
     */
    billResult.setTotalRecord(totalTempStr[1].trim());
    billResult.setTotalFee(totalTempStr[2].trim());
    billResult.setTotalRefundFee(totalTempStr[3].trim());
    billResult.setTotalCouponFee(totalTempStr[4].trim());
    billResult.setTotalPoundageFee(totalTempStr[5].trim());
    billResult.setTotalAmount(get(totalTempStr, 6));
    billResult.setTotalAppliedRefundFee(get(totalTempStr, 7));

    return billResult;
  }

  private static String get(String[] array, int idx) {
    return get(array, idx, array.length);
  }

  private static String get(String[] array, int idx, int length) {
    if (length > idx) {
      return array[idx].trim();
    }
    return null;
  }
}
