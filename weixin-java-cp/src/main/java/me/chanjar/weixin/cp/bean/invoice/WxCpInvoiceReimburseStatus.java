package me.chanjar.weixin.cp.bean.invoice;

/** 企业微信电子发票的报销状态。 */
public enum WxCpInvoiceReimburseStatus {
  /** 初始或已解锁，允许提交报销。 */
  INVOICE_REIMBURSE_INIT,
  /** 锁定，防止重复提交报销。 */
  INVOICE_REIMBURSE_LOCK,
  /** 已核销，发票从用户卡包移除，操作不可逆。 */
  INVOICE_REIMBURSE_CLOSURE
}
