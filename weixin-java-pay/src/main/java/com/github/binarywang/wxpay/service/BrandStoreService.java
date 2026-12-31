package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.brandstore.*;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * 品牌门店（服务商模式）。
 * <p>服务商须获得品牌授权，门店信息创建和更新可能进入审核流程。</p>
 * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4016628135">开发指引</a>
 */
public interface BrandStoreService {
  /**
   * 创建门店并获取微信支付门店ID。
   * @param request 品牌ID和门店信息，地址必填
   * @return 门店信息和审核状态
   * @throws WxPayException 微信支付接口调用失败
   */
  BrandStoreResult create(BrandStoreRequest request) throws WxPayException;

  /**
   * 查询品牌门店列表。
   *
   * @param brandId    品牌ID（必填）
   * @param storeState 门店状态（选填：OPEN / CREATING / CLOSED）
   * @param offset     分页起始位置（选填，默认从0开始）
   * @param limit      分页条数（选填，取值范围 [1, 200]）
   * @return 品牌门店列表与分页信息
   * @throws WxPayException 参数不合法或微信支付接口调用失败
   * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4016756674">查询品牌门店列表</a>
   */
  default BrandStoreListResult list(String brandId, String storeState, Integer offset, Integer limit) throws WxPayException {
    throw new UnsupportedOperationException("当前 BrandStoreService 实现暂不支持 list");
  }

  /**
   * 查询品牌门店及审核状态。
   * @param brandId 品牌ID
   * @param storeId 微信支付门店ID
   * @return 门店信息、审核状态和收款商户
   * @throws WxPayException 微信支付接口调用失败
   */
  BrandStoreResult query(String brandId, String storeId) throws WxPayException;

  /**
   * 更新门店信息，生效门店的营业状态不受审核影响。
   * @param storeId 微信支付门店ID
   * @param request 品牌ID和待更新的门店信息
   * @return 更新后的门店信息和审核状态
   * @throws WxPayException 微信支付接口调用失败
   */
  BrandStoreResult update(String storeId, BrandStoreRequest request) throws WxPayException;

  /**
   * 删除已关闭的品牌门店。
   * @param brandId 品牌ID
   * @param storeId 微信支付门店ID
   * @throws WxPayException 微信支付接口调用失败
   */
  void delete(String brandId, String storeId) throws WxPayException;

  /**
   * 暂停门店营业，暂停后门店状态变为 CLOSED。
   *
   * @param brandId 品牌ID
   * @param storeId 微信支付门店ID
   * @return 门店状态信息
   * @throws WxPayException 参数不合法或微信支付接口调用失败
   * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4016756671">暂停门店营业</a>
   */
  default BrandStoreResult close(String brandId, String storeId) throws WxPayException {
    throw new UnsupportedOperationException("当前 BrandStoreService 实现暂不支持 close");
  }

  /**
   * 恢复门店营业，恢复后门店状态变为 OPEN。
   *
   * @param brandId 品牌ID
   * @param storeId 微信支付门店ID
   * @return 门店状态信息
   * @throws WxPayException 参数不合法或微信支付接口调用失败
   * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4016756672">恢复门店营业</a>
   */
  default BrandStoreResult resume(String brandId, String storeId) throws WxPayException {
    throw new UnsupportedOperationException("当前 BrandStoreService 实现暂不支持 resume");
  }

  /**
   * 绑定品牌下已有的收款商户号。
   * @param storeId 微信支付门店ID
   * @param request 品牌ID、商户号和主体名称
   * @return 收款商户绑定状态
   * @throws WxPayException 微信支付接口调用失败
   */
  BrandStoreBindRecipientResult bindRecipient(String storeId, BrandStoreBindRecipientRequest request) throws WxPayException;

  /**
   * 解绑收款商户号。
   * @param storeId 微信支付门店ID
   * @param request 品牌ID和商户号
   * @return 解绑结果，失败时包含失败原因
   * @throws WxPayException 微信支付接口调用失败
   */
  BrandStoreUnbindRecipientResult unbindRecipient(String storeId, BrandStoreUnbindRecipientRequest request) throws WxPayException;
}
