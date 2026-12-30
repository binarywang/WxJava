package com.binarywang.wxjava.store.bean.base;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 网络通信检测请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/apimgnt/common/api_callbackcheck.html">网络通信检测</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class CallbackCheckParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 检测动作（必填：dns-域名解析，ping-ping检测，all-全部）
   */
  @JsonProperty("action")
  private String action;

  /**
   * 检测运营商（必填：CHINANET-电信，UNICOM-联通，CAP-腾讯，DEFAULT-自动）
   */
  @JsonProperty("check_operator")
  private String checkOperator;
}
