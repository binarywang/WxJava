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
}
