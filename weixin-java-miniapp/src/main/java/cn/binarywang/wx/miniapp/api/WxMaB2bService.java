package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.b2b.*;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序B2B 收付服务。 */
public interface WxMaB2bService {

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_retailregistermch.html">商户号进件</a>。
   *
   * @param request 商户号进件参数
   * @return 商户号进件结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bRegisterMerchantResponse registerMerchant(WxMaB2bRegisterMerchantRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_retailuploadmchfile.html">上传商户图片</a>。
   *
   * @param request 上传商户图片参数
   * @return 上传商户图片结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bUploadMerchantFileResponse uploadMerchantFile(WxMaB2bUploadMerchantFileRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_retailgetmchorder.html">查询商户号开通状态</a>。
   *
   * @param request 查询商户号开通状态参数
   * @return 查询商户号开通状态结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bGetRegistrationOrderResponse getRegistrationOrder(WxMaB2bGetRegistrationOrderRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_registeronlywqf.html">申请开通银行转账</a>。
   *
   * @param request 申请开通银行转账参数
   * @return 申请开通银行转账结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse registerBankTransfer(WxMaB2bRegisterBankTransferRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_createwqflink.html">跳转银行转账页面</a>。
   *
   * @param request 跳转银行转账页面参数
   * @return 跳转银行转账页面结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bCreateBankTransferLinkResponse createBankTransferLink(WxMaB2bCreateBankTransferLinkRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_getmchinfo.html">获取小程序下所有商户的信息</a>。
   *
   * @return 获取小程序下所有商户的信息结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bGetMerchantInfoResponse getMerchantInfo() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_setmchprofitrate.html">报名微信支付技术服务费优惠活动</a>。
   *
   * @param request 报名微信支付技术服务费优惠活动参数
   * @return 报名微信支付技术服务费优惠活动结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse setProfitRate(WxMaB2bSetProfitRateRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_updatewqfchargefee.html">报名银行转账技术服务费优惠活动</a>。
   *
   * @param request 报名银行转账技术服务费优惠活动参数
   * @return 报名银行转账技术服务费优惠活动结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bUpdateBankTransferFeeResponse updateBankTransferFee(WxMaB2bUpdateBankTransferFeeRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_getwqfchargefee.html">查询银行转账的技术服务费率</a>。
   *
   * @param request 查询银行转账的技术服务费率参数
   * @return 查询银行转账的技术服务费率结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bUpdateBankTransferFeeResponse getBankTransferFee(WxMaB2bGetBankTransferFeeRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_getappkey.html">获取密钥AppKey</a>。
   *
   * @param request 获取密钥AppKey参数
   * @return 获取密钥AppKey结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bGetAppKeyResponse getAppKey(WxMaB2bGetAppKeyRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_getorder.html">查询订单</a>。
   *
   * @param request 查询订单参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 查询订单结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bGetOrderResponse getOrder(WxMaB2bGetOrderRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_closeb2border.html">关闭订单</a>。
   *
   * @param request 关闭订单参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 关闭订单结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse closeOrder(WxMaB2bGetOrderRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_refundorder.html">退款</a>。
   *
   * @param request 退款参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 退款结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bRefundResponse refund(WxMaB2bRefundRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_getrefund.html">查询退款</a>。
   *
   * @param request 查询退款参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 查询退款结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bGetRefundResponse getRefund(WxMaB2bGetRefundRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_downloadbill.html">接口下载交易账单与资金账单</a>。
   *
   * @param request 接口下载交易账单与资金账单参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 接口下载交易账单与资金账单结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bDownloadBillResponse downloadBill(WxMaB2bDownloadBillRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_getmchbalance.html">查询账户余额</a>。
   *
   * @param request 查询账户余额参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 查询账户余额结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bGetBalanceResponse getBalance(WxMaB2bGetBalanceRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_manualwithdraw.html">发起手动提现</a>。
   *
   * @param request 发起手动提现参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 发起手动提现结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse withdraw(WxMaB2bWithdrawRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_querywithdraw.html">查询提现状态</a>。
   *
   * @param request 查询提现状态参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 查询提现状态结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bQueryWithdrawResponse queryWithdraw(WxMaB2bQueryWithdrawRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_setautowithdraw.html">微信支付自动提现接口</a>。
   *
   * @param request 微信支付自动提现接口参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 微信支付自动提现接口结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse setAutoWithdraw(WxMaB2bSetAutoWithdrawRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_addprofitsharingaccount.html">添加分账方</a>。
   *
   * @param request 添加分账方参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 添加分账方结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse addProfitSharingAccount(WxMaB2bAddProfitSharingAccountRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_delprofitsharingaccount.html">删除分账方</a>。
   *
   * @param request 删除分账方参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 删除分账方结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse deleteProfitSharingAccount(WxMaB2bDeleteProfitSharingAccountRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_queryprofitsharingaccount.html">查询分账方</a>。
   *
   * @param request 查询分账方参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 查询分账方结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bQueryProfitSharingAccountsResponse queryProfitSharingAccounts(WxMaB2bQueryProfitSharingAccountsRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_createprofitsharingorder.html">请求分账</a>。
   *
   * @param request 请求分账参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 请求分账结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse createProfitSharingOrder(WxMaB2bCreateProfitSharingOrderRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_queryprofitsharingorder.html">查询分账结果</a>。
   *
   * @param request 查询分账结果参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 查询分账结果结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bQueryProfitSharingOrderResponse queryProfitSharingOrder(WxMaB2bQueryProfitSharingOrderRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_queryprofitsharingremainamt.html">查询分账剩余金额</a>。
   *
   * @param request 查询分账剩余金额参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 查询分账剩余金额结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bQueryProfitSharingRemainingResponse queryProfitSharingRemaining(WxMaB2bQueryProfitSharingRemainingRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_finishprofitsharingorder.html">完成分账</a>。
   *
   * @param request 完成分账参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 完成分账结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse finishProfitSharingOrder(WxMaB2bFinishProfitSharingOrderRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_refundprofitsharing.html">请求分账回退</a>。
   *
   * @param request 请求分账回退参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 请求分账回退结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse refundProfitSharing(WxMaB2bRefundProfitSharingRequest request, String appKey) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/bill/api_queryrefundprofitsharingorder.html">查询分账回退结果</a>。
   *
   * @param request 查询分账回退结果参数
   * @param appKey 当前环境的商户 AppKey，用于计算支付签名
   * @return 查询分账回退结果结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bQueryProfitSharingRefundResponse queryProfitSharingRefund(WxMaB2bQueryProfitSharingRefundRequest request, String appKey) throws WxErrorException;
}
