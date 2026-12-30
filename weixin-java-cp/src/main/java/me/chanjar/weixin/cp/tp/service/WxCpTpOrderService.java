package me.chanjar.weixin.cp.tp.service;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.order.WxCpTpOrderDetails;
import me.chanjar.weixin.cp.bean.order.WxCpTpOrderListGetResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolCloseOrderRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolInvoiceListRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolInvoiceListResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolMarkInvoiceStatusRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOpenOrderRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOpenOrderResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderDetailRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderDetailResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderListRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderListResult;

import java.util.Date;


/**
 * 应用版本付费订单相关接口
 *
 * @author leiguoqing  created on  2022年4月24日
 */
public interface WxCpTpOrderService {

  /**
   * 获取订单详情
   * <p>
   * <a href="https://developer.work.weixin.qq.com/document/15219#%E8%8E%B7%E5%8F%96%E8%AE%A2%E5%8D%95%E8%AF%A6%E6%83%85">文档地址</a>
   * </p>
   *
   * @param orderId 订单号
   * @return the order
   * @throws WxErrorException the wx error exception
   */
  WxCpTpOrderDetails getOrder(String orderId) throws WxErrorException;


  /**
   * 获取订单列表
   * <p>
   * <a href="https://developer.work.weixin.qq.com/document/15219#%E8%8E%B7%E5%8F%96%E8%AE%A2%E5%8D%95%E5%88%97%E8%A1%A8">文档地址</a>
   * </p>
   *
   * @param startTime 起始时间
   * @param endTime   终止时间
   * @param testMode  指定拉取正式或测试模式的订单。默认正式模式。0-正式模式，1-测试模式。
   * @return the order
   * @throws WxErrorException the wx error exception
   */
  WxCpTpOrderListGetResult getOrderList(Date startTime, Date endTime, Integer testMode) throws WxErrorException;

  /**
   * 创建收款订单
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98045">创建收款订单</a>
   *
   * @param request 创建收款订单请求
   * @return 收款订单号与支付/确认链接
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpPaytoolOpenOrderResult openPaytoolOrder(WxCpTpPaytoolOpenOrderRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持创建收款订单");
  }

  /**
   * 取消收款订单
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98046">取消收款订单</a>
   *
   * @param request 取消收款订单请求
   * @return 取消结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp closePaytoolOrder(WxCpTpPaytoolCloseOrderRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持取消收款订单");
  }

  /**
   * 获取收款订单列表
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98053">获取收款订单列表</a>
   *
   * @param request 收款订单列表查询请求
   * @return 收款订单列表
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpPaytoolOrderListResult getPaytoolOrderList(WxCpTpPaytoolOrderListRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取收款订单列表");
  }

  /**
   * 获取收款订单详情
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98054">获取收款订单详情</a>
   *
   * @param request 收款订单详情查询请求
   * @return 收款订单详情
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpPaytoolOrderDetailResult getPaytoolOrderDetail(WxCpTpPaytoolOrderDetailRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取收款订单详情");
  }

  /**
   * 获取发票列表
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99436">获取发票列表</a>
   *
   * @param request 发票列表查询请求
   * @return 发票列表
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpPaytoolInvoiceListResult getPaytoolInvoiceList(WxCpTpPaytoolInvoiceListRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取发票列表");
  }

  /**
   * 标记开票状态
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99437">标记开票状态</a>
   *
   * @param request 标记开票状态请求
   * @return 标记结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp markPaytoolInvoiceStatus(WxCpTpPaytoolMarkInvoiceStatusRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持标记开票状态");
  }
}
