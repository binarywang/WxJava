package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.trade.WxMaTradeGuaranteeStatusResponse;
import cn.binarywang.wx.miniapp.bean.trade.WxMaTradePenaltyListResponse;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序交易体验分与交易保障标服务。 */
public interface WxMaTradeGuaranteeService {

  /**
   * 获取小程序交易体验分扣分记录。
   *
   * @param offset 从 0 开始的分页偏移
   * @param limit 分页大小，最大 100
   * @return 当前体验分及扣分记录
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/basic/api_getpenaltylist.html">微信官方文档</a>
   */
  WxMaTradePenaltyListResponse getPenaltyList(int offset, int limit) throws WxErrorException;

  /**
   * 获取小程序的交易保障标状态。
   *
   * @return 激活状态及未开通原因
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/basic/api_getguaranteestatus.html">微信官方文档</a>
   */
  WxMaTradeGuaranteeStatusResponse getGuaranteeStatus() throws WxErrorException;
}
