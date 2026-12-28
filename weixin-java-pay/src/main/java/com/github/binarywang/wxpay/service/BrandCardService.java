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

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016475176">发布商家名片配置</a>。
   * 预览确认后提交审核，审核通过后按发布方式生效，最终状态请调用 queryConfig 查询。
   *
   * @param application 品牌ID必填，业务申请编号和微信支付申请单号二选一
   * @param publishType 即时发布IMMEDIATE_PUBLISH或定时发布SCHEDULED_PUBLISH
   * @param scheduledPublishTime 定时发布必填RFC3339时间，需在当前时间1小时后且90天内，即时发布传null
   * @return 发布申请及计划时间
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  BrandCardPublication publishConfig(
    BrandCardApplication application, String publishType, String scheduledPublishTime)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016475172">撤销商家名片配置申请</a>。
   * 仅可撤销未发布的申请，撤销后重新配置须更换业务申请编号。
   *
   * @param application 品牌ID必填，业务申请编号和微信支付申请单号二选一
   * @return 被撤销的申请单和状态
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  BrandCardConfigStatus cancelConfig(BrandCardApplication application) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016475174">查询商家名片配置申请状态</a>。
   *
   * @param application 品牌ID必填，业务申请编号和微信支付申请单号二选一
   * @return 审核状态、驳回原因、计划和实际发布时间
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  BrandCardConfigStatus queryConfig(BrandCardApplication application) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016641998">获取商家名片预览二维码</a>。
   * 提交配置后、正式提交发布前，预览链接失效时使用。
   *
   * @param application 品牌ID必填，业务申请编号和微信支付申请单号二选一
   * @return 重新获取的二维码链接和过期时间
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  BrandCardPreview getPreviewUrl(BrandCardApplication application) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016333302">添加交易连接名片规则申请</a>。
   * 提交后须跟踪申请状态，部分场景需商户号超管确认。
   *
   * @param businessCode 品牌下唯一的业务申请编号
   * @param link 交易连接规则，收银类小程序须同时提供AppID和商户号
   * @return 受理的申请编号和交易场景
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  BrandCardLinkApplication applyLink(String businessCode, BrandCardLink link) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016366804">解除已生效交易连接名片场景</a>。
   * 仅用于已生效的连接关系。交易链路存在缓存，解除后可能延迟生效。
   *
   * @param link 已生效的规则，须与原配置的场景及账号一致
   * @return 解除的名片连接规则
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  BrandCardLink unbindLink(BrandCardLink link) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016366797">撤销交易连接名片配置申请</a>。
   * 仅撤销已发起但未生效的申请，撤销后重新申请须使用新业务编号。
   *
   * @param brandId 品牌ID
   * @param businessCode 添加申请的业务申请编号
   * @return 仅包含品牌ID和业务申请编号的撤销结果
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  BrandCardLinkApplication cancelLink(String brandId, String businessCode) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016366785">查询已生效交易连接名片规则</a>。
   * 申请曾生效的规则可能已解除，请通过本接口确认当前配置。
   *
   * @param brandId 品牌ID
   * @param paymentScene 可选交易场景，省略时查询所有场景
   * @param pageIndex 页码，从1开始，可为空
   * @param pageSize 每页数量，默认20，最大50，可为空
   * @return 当前生效的规则及分页信息
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  BrandCardLinkPage listActiveLinks(
    String brandId, String paymentScene, Integer pageIndex, Integer pageSize) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016366816">按业务申请编号查询交易连接名片申请状态</a>。
   * IN_EFFECT 表示申请曾生效，实时配置请通过 listActiveLinks 查询。
   *
   * @param brandId 品牌ID
   * @param businessCode 提交添加规则申请时使用的业务编号
   * @return 申请状态、场景和驳回原因
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  BrandCardLinkApplication queryLinkApplication(String brandId, String businessCode) throws WxPayException;
}
