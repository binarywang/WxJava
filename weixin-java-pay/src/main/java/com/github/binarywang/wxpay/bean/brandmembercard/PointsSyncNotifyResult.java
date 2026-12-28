package com.github.binarywang.wxpay.bean.brandmembercard;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayBaseNotifyV3Result;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/** 用户积分同步事件通知的原始通知和解密结果。 */
@Getter
@Setter
public class PointsSyncNotifyResult implements WxPayBaseNotifyV3Result<MemberCardIdentity>, Serializable {
  private static final long serialVersionUID = 1L;

  private OriginNotifyResponse rawData;
  private MemberCardIdentity result;
}
