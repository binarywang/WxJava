package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressDeliveryUserBindingResult;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressGetContactResult;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressPreviewTemplateResult;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressAccount;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressDelivery;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPath;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPrinter;
import cn.binarywang.wx.miniapp.bean.express.request.*;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressInfoResult;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressOrderInfoResult;
import java.io.OutputStream;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.List;

/**
 * 小程序物流助手
 *
 * @author <a href="https://github.com/mr-xiaoyu">xiaoyu</a>
 * @since 2019-11-26
 */
public interface WxMaExpressService {

  /**
   * 获取支持的快递公司列表
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.getAllDelivery.html">查看文档</a>
   *
   * @return 快递公司列表
   * @throws WxErrorException 获取失败时返回
   */
  List<WxMaExpressDelivery> getAllDelivery() throws WxErrorException;

  /**
   * 获取所有绑定的物流账号
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.getAllAccount.html">查看文档</a>
   *
   * @return 物流账号list
   * @throws WxErrorException 获取失败时返回
   */
  List<WxMaExpressAccount> getAllAccount() throws WxErrorException;

  /**
   * 绑定、解绑物流账号
   *
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.bindAccount.html">查看文档</a>
   *
   * @param wxMaExpressBindAccountRequest 物流账号对象
   * @throws WxErrorException 请求失败时返回
   */
  WxMaExpressInfoResult bindAccount(WxMaExpressBindAccountRequest wxMaExpressBindAccountRequest) throws WxErrorException;

  /**
   * 获取电子面单余额。仅在使用加盟类快递公司时，才可以调用。
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.getQuota.html">查看文档</a>
   *
   * @param wxMaExpressBindAccountRequest 物流账号对象
   * @return 电子面单余额
   * @throws WxErrorException 获取失败时返回
   */
  Integer getQuota(WxMaExpressBindAccountRequest wxMaExpressBindAccountRequest) throws WxErrorException;

  /**
   * 配置面单打印员，可以设置多个，若需要使用微信打单 PC 软件，才需要调用。
   *
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.updatePrinter.html">查看文档</a>
   *
   * @param wxMaExpressPrinterUpdateRequest 面单打印员对象
   * @throws WxErrorException 请求失败时返回
   */
  void updatePrinter(WxMaExpressPrinterUpdateRequest wxMaExpressPrinterUpdateRequest) throws WxErrorException;

  /**
   * 获取打印员。若需要使用微信打单 PC 软件，才需要调用
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.getPrinter.html">查看文档</a>
   *
   * @return 打印员
   * @throws WxErrorException 获取失败时返回
   */
  WxMaExpressPrinter getPrinter() throws WxErrorException;

  /**
   * 生成运单
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.addOrder.html">查看文档</a>
   *
   * @param wxMaExpressAddOrderRequest 生成运单请求对象
   * @return 生成运单结果
   * @throws WxErrorException 请求失败时返回
   */
  WxMaExpressOrderInfoResult addOrder(WxMaExpressAddOrderRequest wxMaExpressAddOrderRequest) throws WxErrorException;

  /**
   * 批量获取运单数据
   *
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.batchGetOrder.html">查看文档</a>
   *
   * @param requests 获取运单请求对象集合，最多不能超过1000个
   * @return 运单信息集合
   * @throws WxErrorException 获取失败时返回
   */
  List<WxMaExpressOrderInfoResult> batchGetOrder(List<WxMaExpressGetOrderRequest> requests) throws WxErrorException;

  /**
   * 取消运单
   *
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.cancelOrder.html">查看文档</a>
   *
   * @param wxMaExpressGetOrderRequest 运单信息请求对象
   * @throws WxErrorException 取消失败时返回
   */
  void cancelOrder(WxMaExpressGetOrderRequest wxMaExpressGetOrderRequest) throws WxErrorException;

  /**
   * 获取运单数据
   *
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.getOrder.html">查看文档</a>
   *
   * @param wxMaExpressGetOrderRequest 运单信息请求对象
   * @return 运单信息
   * @throws WxErrorException 获取失败时返回
   */
  WxMaExpressOrderInfoResult getOrder(WxMaExpressGetOrderRequest wxMaExpressGetOrderRequest) throws WxErrorException;

  /**
   * 查询运单轨迹
   *
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.getPath.html">查看文档</a>
   *
   * @param wxMaExpressGetOrderRequest 运单信息请求对象
   * @return 运单轨迹对象
   * @throws WxErrorException 查询失败时返回
   */
  WxMaExpressPath getPath(WxMaExpressGetOrderRequest wxMaExpressGetOrderRequest) throws WxErrorException;

  /**
   * 模拟快递公司更新订单状态, 该接口只能用户测试
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/by-business/logistics.testUpdateOrder.html">查看文档</a>
   *
   * @param wxMaExpressTestUpdateOrderRequest 模拟快递公司更新订单状态请求对象
   * @throws WxErrorException 模拟更新订单状态失败时返回
   */
  void testUpdateOrder(WxMaExpressTestUpdateOrderRequest wxMaExpressTestUpdateOrderRequest) throws WxErrorException;

  /**
   * 物流服务商回传商户审核结果。
   *
   * @param request 商户账号及审核结论
   * @return 微信处理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-provider/api_updatebusiness.html">微信官方文档</a>
   */
  default WxMaBaseResponse updateBusiness(WxMaExpressUpdateBusinessRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 updateBusiness");
  }

  /**
   * 物流服务商更新运单轨迹。
   *
   * @param request 运单及当前轨迹节点
   * @return 微信处理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-provider/api_updatepath.html">微信官方文档</a>
   */
  default WxMaBaseResponse updatePath(WxMaExpressUpdatePathRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 updatePath");
  }

  /**
   * 物流服务商预览电子面单。
   *
   * @param request 面单模板、面单数据及下单信息
   * @return 渲染后的 Base64 面单
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-provider/api_previewtemplate.html">微信官方文档</a>
   */
  default WxMaExpressPreviewTemplateResult previewTemplate(WxMaExpressPreviewTemplateRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 previewTemplate");
  }

  /**
   * 物流服务商获取面单联系人信息。
   *
   * @param request 下单事件 Token 和运单号
   * @return 收发件人及运单号
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-provider/api_getcontact.html">微信官方文档</a>
   */
  default WxMaExpressGetContactResult getContact(WxMaExpressGetContactRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getContact");
  }

  /**
   * 物流服务商取消散单。
   *
   * @param request 下单事件 Token 和取消原因
   * @return 微信处理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-provider/api_scatterdeliverycancel.html">微信官方文档</a>
   */
  default WxMaBaseResponse scatterCancelOrder(WxMaExpressScatterCancelOrderRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 scatterCancelOrder");
  }

  /**
   * 物流服务商更新散单费用。支付分订单应先更新订单状态再更新费用。
   *
   * @param request 运单和按分计的应付及费用明细
   * @return 微信处理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-provider/api_scatterupdateorderfee.html">微信官方文档</a>
   */
  default WxMaBaseResponse scatterUpdateOrderFee(WxMaExpressScatterUpdateFeeRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 scatterUpdateOrderFee");
  }

  /**
   * 物流服务商发起散单退款。
   *
   * @param request 下单事件 Token 和以分计的退款金额
   * @return 微信处理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-provider/api_scatterdeliveryrefund.html">微信官方文档</a>
   */
  default WxMaBaseResponse scatterRefundOrder(WxMaExpressScatterRefundOrderRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 scatterRefundOrder");
  }

  /**
   * 物流服务商更新散单状态。
   *
   * @param request 下单事件 Token、轨迹节点与快递员资料
   * @return 微信处理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-provider/api_scatterupdateorderstatus.html">微信官方文档</a>
   */
  default WxMaBaseResponse scatterUpdateOrderStatus(WxMaExpressScatterUpdateStatusRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 scatterUpdateOrderStatus");
  }

  /**
   * 物流服务商查询手机号是否绑定微信物流服务。
   *
   * @param request 待查询的手机号
   * @return 绑定状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/msgpush/api_deliveryuserquery.html">微信官方文档</a>
   */
  default WxMaExpressDeliveryUserBindingResult deliveryUserQuery(WxMaExpressDeliveryUserQueryRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 deliveryUserQuery");
  }

  /**
   * 物流服务商推送已绑定运单的物流轨迹。
   *
   * @param request 寄件人、收件人、运单及轨迹节点
   * @return 绑定状态与推送结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/msgpush/api_deliverypathnotify.html">微信官方文档</a>
   */
  default WxMaExpressDeliveryUserBindingResult deliveryPathNotify(WxMaExpressDeliveryPathNotifyRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 deliveryPathNotify");
  }

  /**
   * 运力公司上报用户投诉处理结果。SDK 在查询串和请求体中自动填写接口调用凭证。
   *
   * @param request 下单事件 Token、运单 ID、处理结果和说明
   * @return 微信处理结果
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 当前服务实现未提供此能力
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-provider/api_scatterupdatecomplainresult.html">微信官方文档</a>
   */
  default WxMaBaseResponse scatterUpdateComplaintResult(WxMaExpressScatterComplaintRequest request)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 scatterUpdateComplaintResult");
  }

  /**
   * 运力公司下载散单对账单。成功时原样写入文件内容，接口错误时不写入错误 JSON。
   * 调用方负责关闭输出流。传输中断时应丢弃已写入的部分文件。
   *
   * @param date 账单日期，格式为 yyyyMMdd
   * @param type 账单类别，ALL 为全部，SUCCESS 为成功支付，REFUND 为退款
   * @param output 账单输出流
   * @return 已写入的字节数
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 当前服务实现未提供此能力
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-provider/api_scatter_get_bill.html">微信官方文档</a>
   */
  default long scatterGetBill(String date, String type, OutputStream output) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 scatterGetBill");
  }
}
