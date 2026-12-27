package com.binarywang.wxjava.store.api;

import com.binarywang.wxjava.store.bean.present.PresentActivityListParam;
import com.binarywang.wxjava.store.bean.present.PresentActivityListResponse;
import com.binarywang.wxjava.store.bean.present.PresentActivityResponse;
import me.chanjar.weixin.common.error.WxErrorException;

/** 微信小店合作送礼服务。 */
public interface WxStorePresentService {
  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/cooperation_gift/api_list_present_activity.html">查询小店礼物活动列表</a>。
   *
   * @param param 偏移量、分页数量及可选的小店和活动过滤条件
   * @return 礼物活动及总数
   * @throws WxErrorException 微信接口调用失败
   */
  PresentActivityListResponse listPresentActivities(PresentActivityListParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/cooperation_gift/api_get_activity.html">查询礼物活动详情</a>。
   *
   * @param shopAppId 小店 AppID
   * @param activityId 活动 ID
   * @return 活动时间、礼物商品和活动状态
   * @throws WxErrorException 微信接口调用失败
   */
  PresentActivityResponse getPresentActivity(String shopAppId, String activityId) throws WxErrorException;
}
