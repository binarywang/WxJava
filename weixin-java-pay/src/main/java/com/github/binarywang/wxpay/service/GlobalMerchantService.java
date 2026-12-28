package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalMerchantDetail;
import com.github.binarywang.wxpay.bean.global.GlobalMerchantRequest;
import com.github.binarywang.wxpay.bean.global.GlobalMerchantResult;
import com.github.binarywang.wxpay.exception.WxPayException;

import java.io.File;
import java.io.IOException;

/** 微信支付境外机构子商户管理。 */
public interface GlobalMerchantService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013025088">进件子商户</a>。
   * 联系人姓名、电话和邮箱由 SDK 加密。申请 H5 支付时需提供经营网址。
   *
   * @param idempotencyKey 机构生成的 64 位字母数字串，同一笔申请重试时复用
   * @param request 进件资料，含经营信息及对应的董事或负责人资料
   * @return 子商户号、审核结果及可选 H5 权限状态
   * @throws WxPayException 参数校验或微信支付请求失败
   */
  GlobalMerchantResult create(String idempotencyKey, GlobalMerchantRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013025092">查询子商户</a>。
   * 联系人信息保留应答原值，不自动解密。
   *
   * @param spAppId 机构应用 ID，为空时使用配置
   * @param spMchId 机构商户号，为空时使用配置
   * @param subMchId 子商户号
   * @return 子商户资料、H5 权限、入驻状态与驳回详情
   * @throws WxPayException 参数校验或微信支付请求失败
   */
  GlobalMerchantDetail query(String spAppId, String spMchId, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013025096">修改子商户</a>。
   * 入驻审核中请等待审核结束再修改。联系人字段按进件规则加密。
   *
   * @param subMchId 子商户号，仅用于请求路径
   * @param request 修改资料，驳回后重提须填写主营业务，忽略进件附加信息 attach
   * @return 子商户号及可选 H5 权限状态
   * @throws WxPayException 参数校验或微信支付请求失败
   */
  GlobalMerchantResult update(String subMchId, GlobalMerchantRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013025099">图片上传</a>。
   * 对上传的原始字节计算 SHA-256，文件名最多 128 个字符。
   *
   * @param image 需要上传的 JPG、JPEG、PNG 或 BMP 图片，最大 2 MB
   * @return 用于进件资料的 media_id
   * @throws WxPayException 参数校验或微信支付请求失败
   * @throws IOException 读写文件失败
   */
  String uploadImage(File image) throws WxPayException, IOException;
}
