package com.binarywang.wxjava.store.api;

import com.binarywang.wxjava.store.bean.order.BlindBoxItemSetParam;
import com.binarywang.wxjava.store.bean.order.BlindBoxItemSetResponse;
import com.binarywang.wxjava.store.bean.order.DeliveryNegotiationResultResponse;
import com.binarywang.wxjava.store.bean.order.DeliveryNegotiationSubmitParam;
import com.binarywang.wxjava.store.bean.order.UserBookingListParam;
import com.binarywang.wxjava.store.bean.order.UserBookingListResponse;
import java.util.List;
import com.binarywang.wxjava.store.bean.base.AddressInfo;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.delivery.PackageAuditInfo;
import com.binarywang.wxjava.store.bean.delivery.DeliveryCompanyResponse;
import com.binarywang.wxjava.store.bean.delivery.DeliveryInfo;
import com.binarywang.wxjava.store.bean.order.ChangeOrderInfo;
import com.binarywang.wxjava.store.bean.order.DecodeSensitiveInfoResponse;
import com.binarywang.wxjava.store.bean.order.DeliveryUpdateParam;
import com.binarywang.wxjava.store.bean.order.OrderCompensationDeliveryParam;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import com.binarywang.wxjava.store.bean.order.OrderListParam;
import com.binarywang.wxjava.store.bean.order.OrderListResponse;
import com.binarywang.wxjava.store.bean.order.OrderRemarkParam;
import com.binarywang.wxjava.store.bean.order.OrderSearchParam;
import com.binarywang.wxjava.store.bean.order.PreShipmentChangeSkuResponse;
import com.binarywang.wxjava.store.bean.order.PresentSubOrderResponse;
import com.binarywang.wxjava.store.bean.order.PrivateNumberAddPhoneParam;
import com.binarywang.wxjava.store.bean.order.PrivateNumberAddPhoneResponse;
import com.binarywang.wxjava.store.bean.order.PrivateNumberGetPhoneResponse;
import com.binarywang.wxjava.store.bean.order.RealNumberApplyParam;
import com.binarywang.wxjava.store.bean.order.RealNumberViewAuditResponse;
import com.binarywang.wxjava.store.bean.order.VirtualNumberApplyAgainResponse;
import com.binarywang.wxjava.store.bean.order.VirtualNumberDelayParam;
import com.binarywang.wxjava.store.bean.order.VirtualNumberDelayResponse;
import com.binarywang.wxjava.store.bean.order.VirtualTelNumberResponse;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信小店 订单服务接口
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @link <a href="https://developers.weixin.qq.com/doc/channels/API/order/order_status_graph.html">订单接口文档</a>
 */
public interface WxStoreOrderService {

  /**
   * 获取订单
   *
   * @param orderId 订单id
   * @return 订单详情
   *
   * @throws WxErrorException 异常
   */
  OrderInfoResponse getOrder(String orderId) throws WxErrorException;

  /**
   * 获取订单详情
   *
   * @param orderId             订单id
   * @param encodeSensitiveInfo 是否编码敏感信息
   * @return 订单详情
   *
   * @throws WxErrorException 异常
   */
  OrderInfoResponse getOrder(String orderId, Boolean encodeSensitiveInfo) throws WxErrorException;

  /**
   * 获取订单列表
   *
   * @param param 搜索条件
   * @return 订单列表
   *
   * @throws WxErrorException 异常
   */
  OrderListResponse getOrders(OrderListParam param) throws WxErrorException;

  /**
   * 订单搜索
   *
   * @param param 搜索条件
   * @return 订单列表
   *
   * @throws WxErrorException 异常
   */
  OrderListResponse searchOrder(OrderSearchParam param) throws WxErrorException;

  /**
   * 更改订单价格
   *
   * @param orderId          订单id
   * @param expressFee       运费价格（以分为单位）(不填不改)
   * @param changeOrderInfos 改价列表
   * @return 结果
   *
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse updatePrice(String orderId, Integer expressFee, List<ChangeOrderInfo> changeOrderInfos)
    throws WxErrorException;

  /**
   * 更改订单备注
   *
   * @param orderId       订单id
   * @param merchantNotes 备注
   * @return BaseResponse
   *
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse updateRemark(String orderId, String merchantNotes) throws WxErrorException;

  /**
   * 更新订单地址
   *
   * @param orderId     订单id
   * @param userAddress 用户地址
   * @return BaseResponse
   *
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse updateAddress(String orderId, AddressInfo userAddress) throws WxErrorException;

  /**
   * 修改物流信息 <br /> 发货完成的订单可以修改，最多修改1次 拆包发货的订单暂不允许修改物流 虚拟商品订单暂不允许修改物流
   *
   * @param param 物流信息
   * @return BaseResponse
   *
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse updateDelivery(DeliveryUpdateParam param) throws WxErrorException;

  /**
   * 同意用户修改收货地址请求
   *
   * @param orderId 订单id
   * @return BaseResponse
   *
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse acceptAddressModify(String orderId) throws WxErrorException;

  /**
   * 拒接用户修改收货地址请求
   *
   * @param orderId 订单id
   * @return BaseResponse
   *
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse rejectAddressModify(String orderId) throws WxErrorException;

  /**
   * 关闭订单 （需要订单状态为未付款状态）
   *
   * @param orderId 订单id
   * @return BaseResponse
   */
  WxStoreBaseResponse closeOrder(String orderId);

  /**
   * 获取快递公司列表-旧
   *
   * @return 快递公司列表
   *
   * @throws WxErrorException 异常
   */
  DeliveryCompanyResponse listDeliveryCompany() throws WxErrorException;

  /**
   * 获取快递公司列表
   *
   * @param ewaybillOnly 是否仅返回支持电子面单功能的快递公司
   * @return 快递公司列表
   *
   * @throws WxErrorException 异常
   */
  DeliveryCompanyResponse listDeliveryCompany(Boolean ewaybillOnly) throws WxErrorException;

  /**
   * 订单发货
   *
   * @param orderId      订单id
   * @param deliveryList 物流信息
   * @return BaseResponse
   *
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse deliveryOrder(String orderId, List<DeliveryInfo> deliveryList) throws WxErrorException;

  /**
   * 上传生鲜质检信息<br />
   *
   * 注意事项：<br />
   *  1. 非生鲜质检的订单不能进行上传 <br />
   *  2. 图片url必须用图片上传接口获取 {@link WxStoreBasicService#uploadImg(int, String)}<br />
   *
   * @param orderId 订单id
   * @param items   商品打包信息
   * @return BaseResponse
   *
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse uploadFreshInspect(String orderId, List<PackageAuditInfo> items) throws WxErrorException;

  /**
   * 兑换虚拟号
   *
   * @param orderId 订单id
   * @return 虚拟号信息
   * @throws WxErrorException 异常
   */
  VirtualTelNumberResponse getVirtualTelNumber(String orderId) throws WxErrorException;

  /**
   * 解码订单包含的敏感数据
   *
   * @param orderId 订单id
   * @return 解码结果
   * @throws WxErrorException 异常
   */
  DecodeSensitiveInfoResponse decodeSensitiveInfo(String orderId) throws WxErrorException;

  /**
   * 礼物订单新增备注信息
   *
   * @param orderId 礼物订单ID
   * @param note    备注内容
   * @return BaseResponse
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse addPresentNote(String orderId, String note) throws WxErrorException;

  /**
   * 获取礼物单的子单列表
   *
   * @param orderId 礼物订单ID
   * @return 子单列表
   * @throws WxErrorException 异常
   */
  PresentSubOrderResponse getPresentSubOrders(String orderId) throws WxErrorException;

  /**
   * 获取待发货前更换SKU待处理请求
   *
   * @param orderId 订单ID
   * @return 换SKU信息
   * @throws WxErrorException 异常
   */
  PreShipmentChangeSkuResponse getPreShipmentChangeSku(String orderId) throws WxErrorException;

  /**
   * 同意待发货前更换SKU请求
   *
   * @param orderId 订单ID
   * @return BaseResponse
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse approvePreShipmentChangeSku(String orderId) throws WxErrorException;

  /**
   * 拒绝待发货前更换SKU请求
   *
   * @param orderId      订单ID
   * @param rejectReason 拒绝原因
   * @return BaseResponse
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse rejectPreShipmentChangeSku(String orderId, String rejectReason) throws WxErrorException;

  /**
   * 申请查看订单真实号码
   *
   * @param orderId 订单ID
   * @return BaseResponse
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse applyRealNumber(String orderId) throws WxErrorException;

  /**
   * 查看订单真实号审核状态
   *
   * @param orderId 订单ID
   * @return 审核状态
   * @throws WxErrorException 异常
   */
  RealNumberViewAuditResponse getRealNumberViewAudit(String orderId) throws WxErrorException;

  /**
   * 订单再次申请虚拟号
   *
   * @param orderId 订单ID
   * @return BaseResponse
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse applyVirtualNumberAgain(String orderId) throws WxErrorException;

  /**
   * 订单虚拟号延期
   *
   * @param orderId 订单ID
   * @return BaseResponse
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse delayVirtualNumber(String orderId) throws WxErrorException;

  /**
   * 添加待认证的手机号
   *
   * @param phone 手机号
   * @return BaseResponse
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse addPrivatePhone(String phone) throws WxErrorException;

  /**
   * 获取短信验证码
   *
   * @param phone 手机号
   * @return BaseResponse
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse sendPrivatePhoneVerifyCode(String phone) throws WxErrorException;

  /**
   * 获取小店手机号认证状态
   *
   * @return 手机号认证状态
   * @throws WxErrorException 异常
   */
  PrivateNumberGetPhoneResponse getPrivatePhone() throws WxErrorException;

  /**
   * 订单补发货
   *
   * @param param 补发货参数
   * @return BaseResponse
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse compensationDelivery(OrderCompensationDeliveryParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_submitdeliverynegotiation.html">提交发货协商申请</a>。
   *
   * @param param 待发货订单、预计发货时间和协商原因，须在最晚发货前至少四小时提交
   * @return 发货协商申请结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxStoreBaseResponse submitDeliveryNegotiation(DeliveryNegotiationSubmitParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_querydeliverynegotiation.html">获取发货协商结果</a>。
   *
   * @param orderIds 要查询的订单 ID，按 JSON 数字传入
   * @return 各订单的发货协商结果
   * @throws WxErrorException 微信接口调用失败
   */
  default DeliveryNegotiationResultResponse getDeliveryNegotiationResults(List<Long> orderIds) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_pullshopuserbookinglist.html">获取用户预约发货列表</a>。
   *
   * @param param 下单时间与预约时间范围、可选订单筛选及分页条件
   * @return 用户预约发货记录和分页参数
   * @throws WxErrorException 微信接口调用失败
   */
  default UserBookingListResponse listUserBookingDeliveries(UserBookingListParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_setblindboxitem.html">设置潮玩订单盲盒款式</a>。
   *
   * @param param 订单 ID 及各件商品的盲盒款式
   * @return 操作结果及失败的盲盒款式项
   * @throws WxErrorException 微信接口调用失败
   */
  default BlindBoxItemSetResponse setBlindBoxItems(BlindBoxItemSetParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_changemerchantnotes.html">修改订单备注</a>（支持设置备注标签颜色）.
   *
   * @param orderId 订单id
   * @param merchantNotes 备注内容
   * @param merchantNotesTagColor 备注颜色（0灰 1红 2橙 3绿 4蓝）
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxStoreBaseResponse updateRemark(String orderId, String merchantNotes, Integer merchantNotesTagColor)
    throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_changemerchantnotes.html">修改订单备注</a>.
   *
   * @param param 修改订单备注参数
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxStoreBaseResponse updateRemark(OrderRemarkParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_getpreshipmentchangeskuwaithandlelist.html">获取所有待发货前更换sku待处理请求</a>.
   *
   * @param page 分页页码（从1开始）
   * @param pageSize 每页条数
   * @return 待处理的换款订单ID列表
   * @throws WxErrorException 微信接口调用失败
   */
  default PreShipmentChangeSkuResponse getPreShipmentChangeSku(Integer page, Integer pageSize)
    throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_applyrealnumber.html">申请查看订单真实号码</a>.
   *
   * @param param 申请查看真实号参数（含订单号、申请原因类型、申请原因、图片媒体ID列表）
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxStoreBaseResponse applyRealNumber(RealNumberApplyParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_applyvirtualnumberagain.html">订单再次申请虚拟号</a>.
   *
   * @param orderId 订单ID
   * @return 虚拟号、分机号与剩余申请次数
   * @throws WxErrorException 微信接口调用失败
   */
  default VirtualNumberApplyAgainResponse applyVirtualNumberAgainDetail(String orderId) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_delayvirtualnumber.html">订单虚拟号延期</a>.
   *
   * @param param 虚拟号延期参数（订单号、当前已延期次数）
   * @return 过期时间与可延期次数
   * @throws WxErrorException 微信接口调用失败
   */
  default VirtualNumberDelayResponse delayVirtualNumber(VirtualNumberDelayParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_privatenumberaddphone.html">添加待认证的手机号</a>.
   *
   * @param param 待认证手机号、短信验证码及小店成员微信号
   * @return 实名认证链接及认证状态
   * @throws WxErrorException 微信接口调用失败
   */
  default PrivateNumberAddPhoneResponse addPrivatePhone(PrivateNumberAddPhoneParam param) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_privatenumbergetshopphone.html">获取小店手机号认证状态</a>.
   *
   * @param mobile 待查询的手机号
   * @return 手机号认证状态及失败原因
   * @throws WxErrorException 微信接口调用失败
   */
  default PrivateNumberGetPhoneResponse getPrivatePhone(String mobile) throws WxErrorException {
    throw new UnsupportedOperationException();
  }
}
