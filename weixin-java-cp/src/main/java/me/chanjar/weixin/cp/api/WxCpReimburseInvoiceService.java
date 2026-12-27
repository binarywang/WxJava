package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceBatch;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceInfo;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceItem;

import java.util.List;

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
}
