package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.charge.WxMaChargeRecentAverageResult;
import cn.binarywang.wx.miniapp.bean.charge.WxMaChargeUsageDetailResult;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 小程序付费能力用量统计接口。
 */
public interface WxMaChargeService {

  /**
   * 查询购买资源包的用量情况。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/charge/api_getusagedetail.html">查询购买资源包的用量情况</a>
   * <br>请求方式：GET https://api.weixin.qq.com/wxa/charge/usage/get?access_token=ACCESS_TOKEN&amp;spuId=...&amp;offset=0&amp;limit=10
   *
   * @param spuId 商品 SPU ID
   * @param offset 分页偏移量，从 0 开始
   * @param limit 每页个数，最大 20
   * @return 资源包用量详情响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaChargeUsageDetailResult getUsageDetail(String spuId, int offset, int limit)
      throws WxErrorException;

  /**
   * 获取小程序某个付费能力最近三个月的平均用量数据。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/charge/api_getrecentaverageusage.html">获取小程序某个付费能力的最近用量数据</a>
   * <br>请求方式：GET https://api.weixin.qq.com/wxa/charge/usage/get_recent_average?access_token=ACCESS_TOKEN&amp;spuId=...
   *
   * @param spuId 商品 SPU ID
   * @return 最近平均用量响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaChargeRecentAverageResult getRecentAverageUsage(String spuId) throws WxErrorException;
}
