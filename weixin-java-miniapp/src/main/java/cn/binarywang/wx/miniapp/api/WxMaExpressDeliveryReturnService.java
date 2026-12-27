package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressAddReturnIdRequest;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressDeliveryReturnAddRequest;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressReturnInfoResult;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信小程序物流退货组件接口。
 * 用于处理退货单相关操作，包括新增、查询和取消退货单。
 * 文档：https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/express/express.html
 *
 */
public interface WxMaExpressDeliveryReturnService {

    /** 新增退货单接口地址 */
    String ADD_DELIVERY_RETURN_URL = "https://api.weixin.qq.com/cgi-bin/express/delivery/return/add";
    /** 获取退货单接口地址 */
    String GET_DELIVERY_RETURN_URL = "https://api.weixin.qq.com/cgi-bin/express/delivery/return/get";
    /** 取消退货单接口地址 */
    String UNBIND_DELIVERY_RETURN_URL = "https://api.weixin.qq.com/cgi-bin/express/delivery/return/unbind";

    /**
     * 新增退货单。
     * 用于创建新的退货单，返回退货单信息。
     *
     * @param wxMaExpressDeliveryReturnAddRequest 退货单新增请求对象
     * @return                                    退货单信息结果
     * @throws WxErrorException                   新增失败时抛出
     */
    WxMaExpressReturnInfoResult addDeliveryReturn(WxMaExpressDeliveryReturnAddRequest wxMaExpressDeliveryReturnAddRequest) throws WxErrorException;

    /**
     * 获取退货单信息。
     * 根据退货单ID查询退货单的详细信息。
     *
     * @param returnId          退货单ID
     * @return                  退货单信息结果
     * @throws WxErrorException 获取失败时抛出
     */
    WxMaExpressReturnInfoResult getDeliveryReturn(String returnId) throws WxErrorException;

    /**
     * 取消退货单。
     * 取消指定的退货单，取消后的退货单将无法继续使用。
     *
     * @param returnId          退货单ID
     * @return                  操作结果
     * @throws WxErrorException 取消失败时抛出
     */
    WxMaExpressReturnInfoResult unbindDeliveryReturn(String returnId) throws WxErrorException;

  /**
   * 创建无忧退货 ID，并由微信发送退货提醒。
   *
   * @param request 退货订单、收发货地址及可选的投保支付单号
   * @return 退货 ID 和微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/express-return/api_addreturnid.html">微信官方文档</a>
   */
  default WxMaExpressReturnInfoResult addReturnId(WxMaExpressAddReturnIdRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 addReturnId");
  }

  /**
   * 查询无忧退货 ID 对应的退货和物流状态。
   *
   * @param returnId 无忧退货 ID
   * @return 退货方式、物流状态及承运信息
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/express-return/api_getreturnid.html">微信官方文档</a>
   */
  default WxMaExpressReturnInfoResult getReturnId(String returnId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getReturnId");
  }

  /**
   * 解除无忧退货 ID 的绑定。仅用户自行填写运单号时可解绑。
   *
   * @param returnId 无忧退货 ID
   * @return 微信处理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/express-return/api_unbindreturnid.html">微信官方文档</a>
   */
  default WxMaBaseResponse unbindReturnId(String returnId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 unbindReturnId");
  }
}
