package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.brandcard.*;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 服务商商家名片配置和交易连接规则。 */
public interface BrandCardService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016468440">提交商家名片配置申请</a>。
   * 每次提交全量覆盖历史配置。商家确认预览无误后，再提交发布申请。
   *
   * @param config 本次完整配置，包含客服信息
   * @return 申请编号、预览二维码链接和过期时间
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  BrandCardPreview submitConfig(BrandCardConfig config) throws WxPayException;
}
