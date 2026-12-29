package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.redpacketcover.WxMaRedPacketCoverUrlRequest;
import cn.binarywang.wx.miniapp.bean.redpacketcover.WxMaRedPacketCoverUrlResult;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 小程序微信红包封面接口。
 */
public interface WxMaRedPacketCoverService {

  /**
   * 获得指定用户可以领取的微信红包封面链接。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/red-packet-cover/api_getredpacketcoverurl.html">获取微信红包封面</a>
   * <br>请求方式：POST https://api.weixin.qq.com/redpacketcover/wxapp/cover_url/get_by_token?access_token=ACCESS_TOKEN
   *
   * @param request 请求参数，包含 openid 和 ctoken
   * @return 带鉴权的红包封面领取链接响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaRedPacketCoverUrlResult getRedPacketCoverUrl(WxMaRedPacketCoverUrlRequest request)
      throws WxErrorException;

  /**
   * 获得指定用户可以领取的微信红包封面链接。
   *
   * @param openid 可领取用户的 openid
   * @param ctoken 在红包封面平台获取的发放 ctoken
   * @return 带鉴权的红包封面领取链接响应
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaRedPacketCoverUrlResult getRedPacketCoverUrl(String openid, String ctoken)
      throws WxErrorException {
    return getRedPacketCoverUrl(
        new WxMaRedPacketCoverUrlRequest().setOpenid(openid).setCtoken(ctoken));
  }
}
