package com.github.binarywang.wxpay.bean.businesscircle;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.io.Serializable;

/**
 * 已验签的商圈通知，调用方应根据原始通知ID幂等处理。
 *
 * @param <T> 解密后的业务内容
 */
@Getter
@RequiredArgsConstructor
public class BusinessCircleNotification<T> implements Serializable {
  private static final long serialVersionUID = 1L;

  private final BusinessCircleNotifyData rawData;
  private final T result;
}
