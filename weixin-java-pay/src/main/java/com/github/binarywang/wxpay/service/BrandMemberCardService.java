package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.brandmembercard.*;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 商家名片品牌会员卡。 */
public interface BrandMemberCardService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336970">创建会员卡模板</a>。
   * 仅支持NORMAL。主动入会默认开启，须提供会员权益、回调地址和法务协议。仅导入存量会员时可关闭。
   *
   * @param request 品牌会员卡模板，重复请求使用相同的商家请求单号
   * @return 创建的模板，包含会员卡模板ID
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  MembershipTemplate createTemplate(CreateMembershipTemplateRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336976">查询会员卡模板列表</a>。
   *
   * @param brandId 品牌ID
   * @param state 模板状态CARD_EFFECTIVE或CARD_INVALID，为空时查询全部
   * @param offset 从0开始的偏移量
   * @param limit 每页1至20条
   * @return 本页模板和总数
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  MembershipTemplatePage listTemplates(
    String brandId, String state, Integer offset, Integer limit) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336974">查询会员卡模板信息</a>。
   *
   * @param brandId 品牌ID
   * @param cardId 会员卡模板ID
   * @return 模板详情及会员中心、权益和开卡设置
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  MembershipTemplate getTemplate(String brandId, String cardId) throws WxPayException;
}
