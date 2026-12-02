package com.github.binarywang.wxpay.v3.util;

import me.chanjar.weixin.common.error.WxRuntimeException;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.security.Provider;

/**
 * 微信支付国密操作使用的可选 JCA Provider。
 */
public final class Sm2Provider {
  private Sm2Provider() {
  }

  /**
   * 获取国密 Provider，仅在首次使用时加载。
   *
   * @return 国密 JCA Provider
   * @throws WxRuntimeException 缺少可选的 Bouncy Castle 依赖
   */
  public static Provider get() {
    try {
      return Holder.PROVIDER;
    } catch (NoClassDefFoundError e) {
      throw new WxRuntimeException("微信支付国密功能需要显式引入 org.bouncycastle:bcprov-jdk18on", e);
    }
  }

  private static final class Holder {
    private static final Provider PROVIDER = new BouncyCastleProvider();
  }
}
