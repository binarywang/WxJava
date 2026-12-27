package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiListResult;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiRequest;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiResult;
import me.chanjar.weixin.common.error.WxErrorException;

/** 附近的小程序地点管理。 */
public interface WxMaNearbyPoiService {

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/nearby-poi/api_addnearbypoi.html">添加或更新附近地点</a>。
   *
   * @param request 新增时不传 poiId，更新时传对应地点 ID。请串行调用，建议间隔一秒
   * @return 提交的审核单号和附近地点 ID
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaNearbyPoiResult addNearbyPoi(WxMaNearbyPoiRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/nearby-poi/api_deletenearbypoi.html">删除附近地点</a>。
   *
   * @param poiId 附近地点 ID，不是腾讯地图地点标识
   * @return 删除结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse deleteNearbyPoi(String poiId) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/nearby-poi/api_getnearbypoilist.html">查看附近地点</a>。
   *
   * @param page 页码，从 1 开始
   * @param pageRows 每页记录数，最多 1000 条
   * @return 地点列表、最大及剩余可添加地点数
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaNearbyPoiListResult getNearbyPoiList(int page, int pageRows) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/nearby-poi/api_setshowstatus.html">设置附近地点展示状态</a>。
   *
   * @param poiId 附近地点 ID
   * @param show true 展示，false 隐藏
   * @return 状态设置结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse setNearbyPoiShowStatus(String poiId, boolean show) throws WxErrorException;
}
