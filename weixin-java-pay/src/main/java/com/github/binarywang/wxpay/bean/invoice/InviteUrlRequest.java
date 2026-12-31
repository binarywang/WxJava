package com.github.binarywang.wxpay.bean.invoice;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 获取服务商电子发票能力邀请链接请求。
 *
 * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4015941495">获取开通服务商电子发票能力邀请链接</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"operateUser", "taxpayerId"})
public class InviteUrlRequest implements Serializable {
  private static final long serialVersionUID = 1L;
  private String subMchid;
  /**
   * 受邀请商户税号（与 subMchid 二选一，不能同时填写）.
   */
  private String taxpayerId;
  private String operationType;
  private String fapiaoMode;
  private List<String> fapiaoAbilityTypeList;
  private String inviteChannel;
  /**
   * 操作人员（密文字段，请求时由服务实现使用平台证书或微信支付公钥加密）.
   */
  @SpecEncrypt
  private String operateUser;
  private String inviteCode;
}
