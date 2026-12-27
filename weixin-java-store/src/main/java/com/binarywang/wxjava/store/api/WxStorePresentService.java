package com.binarywang.wxjava.store.api;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.present.*;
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

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/cooperation_gift/api_set_present_receiver.html">指定礼物收礼者</a>。
   *
   * @param param 礼物订单、各子单与收礼者，外部应用收礼须使用该应用下的 OpenID
   * @return 操作结果，外部应用可取得跳转业务类型和参数
   * @throws WxErrorException 微信接口调用失败
   */
  PresentAppJumpResponse setPresentReceiver(PresentReceiverSetParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/cooperation_gift/api_create_present_order.html">创建并发送礼物</a>。
   *
   * @param param 活动商品、收礼者和祝福语，可携带幂等 ID 供同一次操作重试
   * @return 礼物订单 ID，以及外部应用可用的跳转信息
   * @throws WxErrorException 微信接口调用失败
   */
  PresentOrderCreateResponse createPresentOrder(PresentOrderCreateParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/cooperation_gift/api_get_present_list.html">查询礼物订单列表</a>。
   *
   * @param param 小店、分页条件和时间范围，创建时间和更新时间至少填一种
   * @return 礼物订单 ID 列表及分页上下文
   * @throws WxErrorException 微信接口调用失败
   */
  PresentOrderListResponse listPresentOrders(PresentOrderListParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/cooperation_gift/api_get_receiver_order_list.html">查询收礼者订单列表</a>。
   *
   * @param param 小店、收礼者、分页条件和时间范围，创建时间和更新时间至少填一种
   * @return 收礼者的订单 ID 列表及分页上下文
   * @throws WxErrorException 微信接口调用失败
   */
  PresentReceiverOrderListResponse listReceiverOrders(PresentReceiverOrderListParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/cooperation_gift/api_get_present.html">查询礼物订单详情</a>。
   *
   * @param presentOrderId 礼物订单 ID
   * @return 礼物订单详情以及各子单的处理状态
   * @throws WxErrorException 微信接口调用失败
   */
  PresentOrderResponse getPresentOrder(String presentOrderId) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/miniandstore/cooperation_gift/api_set_present_wishmessage.html">指定礼物单祝福语</a>。
   * 仅在指定收礼者前可以修改。
   *
   * @param presentOrderId 礼物订单 ID
   * @param wishMessage 礼物祝福语
   * @return 微信返回的操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxStoreBaseResponse setPresentWishMessage(String presentOrderId, String wishMessage) throws WxErrorException;
}
