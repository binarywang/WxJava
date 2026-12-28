package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.brandmembercard.*;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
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

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336977">修改会员卡模板信息</a>。
   * 开启主动入会所需的权益、回调地址及协议可以已配置或本次补齐。卡类型和分配方式不可修改。
   *
   * @param cardId 会员卡模板ID
   * @param changes 品牌ID和至少一项修改内容，未指定的字段保持原值
   * @return 更新后的模板
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  MembershipTemplate updateTemplate(String cardId, MembershipTemplateConfig changes) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336972">作废会员卡模板</a>。
   * 作废后无法通过任何渠道继续投放该模板。
   *
   * @param brandId 品牌ID
   * @param cardId 会员卡模板ID
   * @return 作废后的模板信息
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  MembershipTemplate invalidateTemplate(String brandId, String cardId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336980">查询用户会员卡信息</a>。
   * 需配置商户私钥以解密敏感字段。
   *
   * @param brandId 品牌ID
   * @param cardId 模板ID
   * @param openId 模板AppID下的用户OpenID
   * @param userCardCode 用户会员卡号
   * @return 指定的会员卡，手机号和开卡表单值已解密
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  UserMembershipCard getUserCard(
    String brandId, String cardId, String openId, String userCardCode) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336984">查询用户在品牌下所有会员卡</a>。
   *
   * @param brandId 品牌ID
   * @param openId 用户OpenID
   * @param state 状态筛选，传null查询全部
   * @param offset 从0开始的偏移量
   * @param limit 每页1至20条
   * @return 本页会员卡及总数，敏感字段已逐卡解密
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  UserMembershipCardPage listUserCards(
    String brandId, String openId, String state, Integer offset, Integer limit) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336985">修改用户会员卡信息</a>。
   * SDK 在副本上加密手机号、通用开卡字段值及自定义字段的每个选项。
   *
   * @param userCardCode 用户会员卡号
   * @param changes 品牌ID、模板ID、OpenID和需更新的资料，敏感字段传明文
   * @return 已解密的最新用户会员卡信息
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  UserMembershipCard updateUserCard(String userCardCode, UserCardChanges changes) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336983">作废用户会员卡</a>。
   * 作废后用户无法重新入会，客户端删除展示卡片需用户自行操作。
   *
   * @param brandId 品牌ID
   * @param cardId 模板ID
   * @param openId 模板AppID下的用户OpenID
   * @param userCardCode 用户会员卡号
   * @param invalidReason 可选作废原因
   * @return 已解密的作废结果，包含状态和作废时间
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  UserMembershipCard invalidateUserCard(
    String brandId, String cardId, String openId, String userCardCode, String invalidReason)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336986">品牌会员入会组件预授权</a>。
   * 令牌用于小程序或H5拉起入会组件，开通结果请以查询用户会员卡为准。
   *
   * @param brandId 品牌ID
   * @param cardId 模板ID
   * @param openId 模板AppID下的用户OpenID
   * @return 入会组件预授权令牌及过期时间
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  MembershipPreAuth preAuthorize(String brandId, String cardId, String openId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336981">根据OPENID导入用户会员卡</a>。
   * 相对有效期提供早于当前时间的领取时间，不能导入已过期的卡。导入后不需要再同步开卡结果。
   *
   * @param request 存量会员资料，两种卡号分配模式均须提供卡号
   * @return 导入后的已解密会员卡信息
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  UserMembershipCard importUserCard(ImportUserCardRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336979">同步会员开通结果</a>。
   * 入会组件和商家名片开卡通知须同步开通结果。商家分配模式下，无论成功或失败均须提供卡号。
   *
   * @param userCardCode 系统分配的卡号或商家指定的卡号
   * @param confirmState 开通结果，支持CREATE_CARD_SUCCESS、CREATE_CARD_FAIL和CREATE_CARD_ALREADY_EXISTS
   * @param details 品牌ID、模板ID、OpenID及可选会员资料，敏感字段填明文
   * @return 确认后的已解密会员卡信息
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  UserMembershipCard confirmUserCard(
    String userCardCode, String confirmState, UserCardChanges details) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015283692">会员卡事件通知</a>。
   * 验签并解密用户开卡或删卡通知。请核对商家业务数据并按通知ID幂等处理。
   * 组件主动入会时，商家需通过 {@link #confirmUserCard} 同步开卡结果。
   *
   * @param notifyData 原始通知正文，不可重新序列化
   * @param header 通知请求签名头
   * @return 原始通知和解密后的会员卡资料，商家分配卡号时开卡通知不含卡号
   * @throws WxPayException 验签、解密失败或通知内容不符合预期
   */
  MemberCardNotifyResult parseCardNotification(String notifyData, SignatureHeader header)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015878622">用户积分兑券事件通知</a>。
   * 按兑券记录ID幂等处理，核对用户和券批次后及时同步积分兑券结果。
   *
   * @param notifyData 原始通知正文
   * @param header 通知请求签名头
   * @return 原始通知和解密后的兑券记录、消耗积分与商品券批次
   * @throws WxPayException 验签、解密失败或通知内容不符合预期
   */
  PointsExchangeNotifyResult parsePointsExchangeNotification(
    String notifyData, SignatureHeader header) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016096820">用户积分同步事件通知</a>。
   * 微信支付查询会员积分余额时触发。请及时应答并同步本地积分余额，通知失败后微信支付不会重试。
   *
   * @param notifyData 原始通知正文
   * @param header 通知请求签名头
   * @return 原始通知和解密后的会员卡身份信息
   * @throws WxPayException 验签、解密失败或通知内容不符合预期
   */
  PointsSyncNotifyResult parsePointsSyncNotification(
    String notifyData, SignatureHeader header) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015897268">同步积分兑券结果</a>。
   * 收到 {@link #parsePointsExchangeNotification} 解析的事件后调用。若返回 POINT_EXCHANGE_COUPON_FAIL，商家须回滚已扣积分。
   *
   * @param event 已验签解密的兑券事件，重试须复用记录ID
   * @param result 允许传 POINT_EXCHANGE_COUPON_ALLOW，拒绝传 POINT_EXCHANGE_COUPON_REJECT
   * @param rejectReason 拒绝时必填，最多32个字符，允许时传 null
   * @return 微信支付返回的最终兑券状态和商品券信息
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  PointsExchangeResult confirmPointsExchange(
    PointsExchangeEvent event, String result, String rejectReason) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015897280">同步积分余额</a>。
   * 商家主动同步或在收到 {@link #parsePointsSyncNotification} 解析的查询通知后调用，重试复用原请求单号。
   *
   * @param card 会员身份，可直接使用积分同步通知的解密结果
   * @param outRequestNo 商家唯一请求单号，最多128位英文字母、数字、连字符或下划线
   * @param pointBalance 当前积分余额
   * @return 同步后的积分余额、会员身份和商家请求单号
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  PointsBalanceResult syncPointsBalance(
    MemberCardIdentity card, String outRequestNo, long pointBalance) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015336987">创建用户动态信息</a>。
   * 用于非微信支付渠道。微信支付下单时使用 {@link MemberCardActivity#buildAttach}。
   *
   * @param card 已开卡的会员身份
   * @param outRequestNo 商家唯一请求单号，最多64位英文字母、数字、连字符或下划线
   * @param templateId 已获权限的动态模板ID
   * @param parameters 按模板顺序传入变量和子模板ID
   * @return 已创建的用户动态和请求单号
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  MemberCardFeedResult createUserFeed(
    MemberCardIdentity card, String outRequestNo, int templateId, String... parameters)
    throws WxPayException;
}
