package me.chanjar.weixin.mp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeActivationRequest;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeApplication;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeInfo;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeQuery;

/** 公众号一物一码。 */
public interface WxMpMarketCodeService {
  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/onecode/api_intp_marketcode_applycode.html">申请二维码</a>。
   *
   * @param codeCount 申请数量，10000 至 20000000 之间的 10000 的整数倍
   * @param isvApplicationId 外部单号，相同单号视为同一申请
   * @return 申请单号
   * @throws IllegalArgumentException 数量不符合要求或外部单号为空
   * @throws WxErrorException 微信接口调用失败
   */
  long applyCode(int codeCount, String isvApplicationId) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/onecode/api_intp_marketcode_applycodequery.html">查询二维码申请单</a>。
   *
   * @param applicationId 申请单号，与外部单号至少提供一个
   * @param isvApplicationId 外部单号
   * @return 申请状态、码段和时间信息
   * @throws IllegalArgumentException 未提供单号
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpMarketCodeApplication queryApplication(Long applicationId, String isvApplicationId) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/onecode/api_intp_marketcode_applycodedownload.html">下载二维码包</a>。
   * 请在申请单状态为 FINISH 时使用查询返回的码段。下载后仍需按商户配置解密。
   *
   * @param applicationId 申请单号
   * @param codeStart 码段起始位置，包含
   * @param codeEnd 码段结束位置，包含
   * @return 对 buffer 做 Base64 解码后的加密文件字节
   * @throws IllegalArgumentException 码段为负数或结束位置小于起始位置
   * @throws WxErrorException 微信调用失败或返回的文件编码无效
   */
  byte[] downloadCodes(long applicationId, long codeStart, long codeEnd) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/onecode/api_intp_marketcode_codeactive.html">激活指定码段</a>。
   *
   * @param request 申请单号、起止位置、营销活动、商品和小程序信息
   * @throws WxErrorException 微信接口调用失败
   */
  default void activateCodes(WxMpMarketCodeActivationRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供二维码激活");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/onecode/api_intp_marketcode_codeactivequery.html">查询二维码激活状态</a>。
   *
   * @param query 申请单号和偏移量、普通码地址或原始码，三选一
   * @return 原始码及对应的激活信息
   * @throws IllegalArgumentException 未传入完整、唯一的查询条件
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMpMarketCodeInfo queryActivation(WxMpMarketCodeQuery query) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供二维码激活状态查询");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/onecode/api_intp_marketcode_tickettocode.html">将扫码票据换成原始码</a>。
   *
   * @param openId 用户的 OpenID
   * @param codeTicket 扫码跳转时带上的临时票据
   * @return 原始码及对应的激活信息
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMpMarketCodeInfo ticketToCode(String openId, String codeTicket) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供扫码票据换码");
  }
}
