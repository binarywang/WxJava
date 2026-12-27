package com.binarywang.wxjava.store.api;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.kf.MchTicketDetailResponse;
import com.binarywang.wxjava.store.bean.kf.MchTicketListParam;
import com.binarywang.wxjava.store.bean.kf.MchTicketListResponse;
import com.binarywang.wxjava.store.bean.kf.MchTicketOperateParam;
import com.binarywang.wxjava.store.bean.kf.TicketClassConfigResponse;
import com.binarywang.wxjava.store.bean.kf.WxStoreKfSendMsgParam;
import com.binarywang.wxjava.store.bean.kf.WxStoreKfSendMsgResponse;
import me.chanjar.weixin.common.error.WxErrorException;

/** 微信小店商家客服服务。 */
public interface WxStoreKfService {

  /**
   * 上传多媒体资源。
   *
   * @param openId 用户 open_id
   * @param msgType 文件类型，仅支持 video、file、image
   * @param file 文件字节内容
   * @return COS 地址
   * @throws WxErrorException 微信异常
   */
  String uploadMedia(String openId, String msgType, byte[] file) throws WxErrorException;

  /**
   * 上传多媒体资源。
   *
   * @param openId 用户 open_id
   * @param msgType 文件类型，仅支持 video、file、image
   * @param fileName 文件名
   * @param file 文件字节内容
   * @return COS 地址
   * @throws WxErrorException 微信异常
   */
  String uploadMedia(String openId, String msgType, String fileName, byte[] file) throws WxErrorException;

  /**
   * 发送客服消息。
   *
   * @param param 请求参数
   * @return 发送结果
   * @throws WxErrorException 微信异常
   */
  WxStoreKfSendMsgResponse sendMessage(WxStoreKfSendMsgParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/platformkf/api_getticketclassconfig.html">查询工单分类及回复选项</a>。
   *
   * @return 工单分类及回复选项
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default TicketClassConfigResponse getTicketClassConfig() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供平台客服工单管理");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/platformkf/api_getmchticketlist.html">分页查询商家工单</a>。
   *
   * @param param 查询条件
   * @return 商家工单列表及总数
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default MchTicketListResponse getMchTicketList(MchTicketListParam param) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供平台客服工单管理");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/platformkf/api_getmchticketdetail.html">查询商家工单详情</a>。
   *
   * @param ticketId 工单 ID
   * @return 商家工单详情
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default MchTicketDetailResponse getMchTicketDetail(String ticketId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供平台客服工单管理");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/platformkf/api_operatemchticket.html">处理商家工单</a>。
   *
   * @param param 包含工单 ID 和回复选项的处理信息
   * @return 处理结果
   * @throws WxErrorException 微信接口调用失败
   * @throws UnsupportedOperationException 自定义服务尚未实现此功能
   */
  default WxStoreBaseResponse operateMchTicket(MchTicketOperateParam param) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供平台客服工单管理");
  }
}
