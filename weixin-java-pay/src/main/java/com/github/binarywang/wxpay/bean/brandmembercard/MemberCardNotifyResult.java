package com.github.binarywang.wxpay.bean.brandmembercard;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayBaseNotifyV3Result;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/** 会员卡事件通知的原始通知和解密结果。 */
@Getter
@Setter
public class MemberCardNotifyResult implements WxPayBaseNotifyV3Result<UserMembershipCard>, Serializable {
  private static final long serialVersionUID = 1L;

  private OriginNotifyResponse rawData;
  private UserMembershipCard result;
}
