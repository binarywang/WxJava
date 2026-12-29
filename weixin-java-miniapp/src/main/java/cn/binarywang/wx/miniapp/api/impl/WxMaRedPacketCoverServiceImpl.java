package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.RedPacketCover.GET_RED_PACKET_COVER_URL;

import cn.binarywang.wx.miniapp.api.WxMaRedPacketCoverService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.redpacketcover.WxMaRedPacketCoverUrlRequest;
import cn.binarywang.wx.miniapp.bean.redpacketcover.WxMaRedPacketCoverUrlResult;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序微信红包封面服务实现。 */
@RequiredArgsConstructor
public class WxMaRedPacketCoverServiceImpl implements WxMaRedPacketCoverService {
  private final WxMaService service;

  @Override
  public WxMaRedPacketCoverUrlResult getRedPacketCoverUrl(WxMaRedPacketCoverUrlRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, GET_RED_PACKET_COVER_URL, request, WxMaRedPacketCoverUrlResult.class);
  }
}
