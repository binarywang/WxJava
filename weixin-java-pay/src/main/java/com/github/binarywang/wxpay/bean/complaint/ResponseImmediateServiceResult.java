package com.github.binarywang.wxpay.bean.complaint;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 微信消费者投诉2.0 - 回复需要即时服务的投诉单响应结果.
 *
 * <p>官方接口文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4017151596">回复需要即时服务的投诉单</a></p>
 */
@Data
@NoArgsConstructor
public class ResponseImmediateServiceResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 本次回复操作的操作流水号，对应查询投诉单协商历史接口返回的 log_id.
   */
  @SerializedName("log_id")
  private String logId;
}
