package com.github.binarywang.wxpay.bean.result;

import lombok.Data;
import lombok.NoArgsConstructor;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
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
    int minimum;
    switch (billType) {
      case "ALL":
        minimum = 24;
        break;
      case "SUCCESS":
        minimum = 20;
        break;
      case "REFUND":
      case "RECHARGE_REFUND":
        minimum = 26;
        break;
      default:
        return null;
    }

    int summary = summaryIndex(responseContent, billType);
    String[] totals = summaryFields(responseContent.substring(summary), billType);
    int headerEnd = responseContent.indexOf('\n');
    if (headerEnd < 0 || headerEnd >= summary) {
      throw new IllegalArgumentException(billType + " 账单缺少明细表头");
    }
    int columns = responseContent.substring(0, headerEnd).split(",", -1).length;
    if (columns < minimum || ("ALL".equals(billType) && columns > 24 && columns < 27)) {
      throw new IllegalArgumentException(billType + " 账单明细表头字段不足");
    }

    // 每次只拆分一条明细，避免整份账单的字段数组与结果列表同时驻留。
    List<WxPayBillInfo> results = new ArrayList<>();
    int start = headerEnd + 1;
    while (start < summary) {
      int end = responseContent.indexOf('\n', start);
      if (end < 0 || end > summary) {
        end = summary;
      }
      String row = responseContent.substring(start, end).trim();
      start = end + 1;
      if (row.isEmpty()) {
        continue;
      }
      String[] fields = DETAIL_SEPARATOR.split(row, -1);
      if (!row.startsWith("`") || fields.length != columns) {
        throw new IllegalArgumentException(billType + " 账单明细第 " + (results.size() + 1) + " 条字段不完整");
      }
      fields[0] = fields[0].substring(1);
      for (int i = 0; i < fields.length; i++) {
        fields[i] = fields[i].trim();
      }
      results.add(parseDetail(fields, billType));
    }

    WxPayBillResult billResult = new WxPayBillResult();
    billResult.setBillInfoList(results);
    billResult.setTotalRecord(totals[1].trim());
    billResult.setTotalFee(totals[2].trim());
    billResult.setTotalRefundFee(totals[3].trim());
    billResult.setTotalCouponFee(totals[4].trim());
    billResult.setTotalPoundageFee(totals[5].trim());
    billResult.setTotalAmount(get(totals, 6));
    billResult.setTotalAppliedRefundFee(get(totals, 7));

    return billResult;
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

  private static WxPayBillInfo parseDetail(String[] fields, String type) {
    WxPayBillInfo result = new WxPayBillInfo();
    result.setTradeTime(fields[0]);
    result.setAppId(fields[1]);
    result.setMchId(fields[2]);
    result.setSubMchId(fields[3]);
    result.setDeviceInfo(fields[4]);
    result.setTransactionId(fields[5]);
    result.setOutTradeNo(fields[6]);
    result.setOpenId(fields[7]);
    result.setTradeType(fields[8]);
    result.setTradeState(fields[9]);
    result.setBankType(fields[10]);
    result.setFeeType(fields[11]);
    result.setTotalFee(fields[12]);
    result.setCouponFee(fields[13]);

    int offset = 14;
    if ("REFUND".equals(type) || "RECHARGE_REFUND".equals(type)) {
      result.setRefundTime(fields[offset++]);
      result.setRefundSuccessTime(fields[offset++]);
    }
    if (!"SUCCESS".equals(type)) {
      result.setRefundId(fields[offset++]);
      result.setOutRefundNo(fields[offset++]);
      result.setSettlementRefundFee(fields[offset++]);
      result.setCouponRefundFee(fields[offset++]);
      result.setRefundChannel(fields[offset++]);
      result.setRefundState(fields[offset++]);
    }
    result.setBody(fields[offset++]);
    result.setAttach(fields[offset++]);
    result.setPoundage(fields[offset++]);
    result.setPoundageRate(fields[offset++]);

    if ("SUCCESS".equals(type)) {
      result.setTotalAmount(fields[offset]);
      result.setFeeRemark(fields[offset + 1]);
    } else if ("ALL".equals(type) && fields.length > offset) {
      result.setTotalAmount(fields[offset]);
      result.setAppliedRefundAmount(fields[offset + 1]);
      result.setFeeRemark(fields[offset + 2]);
    } else if ("RECHARGE_REFUND".equals(type)) {
      result.setTotalAmount(get(fields, offset));
      result.setAppliedRefundAmount(get(fields, offset + 1));
    }
    return result;
  }

  private static String get(String[] array, int idx) {
    return idx < array.length ? array[idx].trim() : null;
  }
}
