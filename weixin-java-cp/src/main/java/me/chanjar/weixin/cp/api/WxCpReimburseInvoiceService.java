package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceBatch;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceInfo;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceItem;

import java.util.List;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceReimburseStatus;

/** 企业微信电子发票报销，仅认证企业微信账号有调用权限。 */
public interface WxCpReimburseInvoiceService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/90284">查询电子发票</a>。
   * 费用以分为单位，发票号码按字符串保留前导零。
   *
   * @param item 包含 card_id 和 encrypt_code 的发票凭证
   * @return 发票、购销方、商品和报销信息
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpInvoiceInfo getInvoiceInfo(WxCpInvoiceItem item) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/90287">批量查询电子发票</a>。
   * 企业需已认证且激活人数超过 200。
   *
   * @param items 发票凭证列表，每项包含卡券 ID 和加密 code
   * @return 发票详情列表
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpInvoiceBatch getInvoiceBatch(List<WxCpInvoiceItem> items) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/90285">更新单张电子发票报销状态</a>。
   * 发起报销时锁定，报销失败时解锁。核销后发票会从用户卡包移除，操作不可逆。
   *
   * @param item 包含卡券 ID 和加密 code 的发票凭证
   * @param status 要设置的报销状态
   * @return 更新结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpBaseResp updateInvoiceStatus(WxCpInvoiceItem item, WxCpInvoiceReimburseStatus status)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/90286">批量更新电子发票报销状态</a>。
   * 整批作为一次事务提交，任意一张更新失败时企业微信会回滚整批。
   *
   * @param openId 发票所属用户的 openid
   * @param status 要设置的报销状态，核销不可逆
   * @param items 属于同一个 openid 的发票凭证列表
   * @return 整批更新结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpBaseResp updateStatusBatch(
    String openId, WxCpInvoiceReimburseStatus status, List<WxCpInvoiceItem> items)
    throws WxErrorException;
}
