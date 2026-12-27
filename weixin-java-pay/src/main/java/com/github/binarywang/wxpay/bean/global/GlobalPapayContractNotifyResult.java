package com.github.binarywang.wxpay.bean.global;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayBaseNotifyV3Result;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/** 境外签约与解约通知的原始通知和解密结果。 */
@Getter
@Setter
public class GlobalPapayContractNotifyResult implements WxPayBaseNotifyV3Result<GlobalPapayContractEvent>, Serializable {
  private static final long serialVersionUID = 1L;

  private OriginNotifyResponse rawData;
  private GlobalPapayContractEvent result;
}
