package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.complaint.*;
import me.chanjar.weixin.common.error.WxErrorException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * 小程序交易投诉接口
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on 2025-01-01
 */
public interface WxMaComplaintService {

  /**
   * <pre>
   * 查询投诉单列表API
   * 商户可通过调用此接口，查询指定时间段的所有用户投诉信息，以分页输出查询结果。
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @param request {@link WxMaComplaintRequest} 查询投诉单列表请求数据
   * @return {@link WxMaComplaintResult} 微信返回的投诉单列表
   * @throws WxErrorException the wx error exception
   */
  WxMaComplaintResult queryComplaints(WxMaComplaintRequest request) throws WxErrorException;

  /**
   * <pre>
   * 查询投诉单详情API
   * 商户可通过调用此接口，查询指定投诉单的用户投诉详情，包含投诉内容、投诉关联订单、投诉人联系方式等信息，方便商户处理投诉。
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @param request {@link WxMaComplaintDetailRequest} 投诉单详情请求数据
   * @return {@link WxMaComplaintDetailResult} 微信返回的投诉单详情
   * @throws WxErrorException the wx error exception
   */
  WxMaComplaintDetailResult getComplaint(WxMaComplaintDetailRequest request) throws WxErrorException;

  /**
   * <pre>
   * 查询投诉协商历史API
   * 商户可通过调用此接口，查询指定投诉的用户商户协商历史，以分页输出查询结果，方便商户根据处理历史来制定后续处理方案。
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @param request {@link WxMaNegotiationHistoryRequest} 请求数据
   * @return {@link WxMaNegotiationHistoryResult} 微信返回结果
   * @throws WxErrorException the wx error exception
   */
  WxMaNegotiationHistoryResult queryNegotiationHistorys(WxMaNegotiationHistoryRequest request) throws WxErrorException;

  /**
   * <pre>
   * 创建投诉通知回调地址API
   * 商户通过调用此接口创建投诉通知回调URL，当用户产生新投诉且投诉状态已变更时，微信会通过回调URL通知商户。
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @param request {@link WxMaComplaintNotifyUrlRequest} 请求数据
   * @return {@link WxMaComplaintNotifyUrlResult} 微信返回结果
   * @throws WxErrorException the wx error exception
   */
  WxMaComplaintNotifyUrlResult addComplaintNotifyUrl(WxMaComplaintNotifyUrlRequest request) throws WxErrorException;

  /**
   * <pre>
   * 查询投诉通知回调地址API
   * 商户通过调用此接口查询投诉通知的回调URL。
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @return {@link WxMaComplaintNotifyUrlResult} 微信返回结果
   * @throws WxErrorException the wx error exception
   */
  WxMaComplaintNotifyUrlResult getComplaintNotifyUrl() throws WxErrorException;

  /**
   * <pre>
   * 更新投诉通知回调地址API
   * 商户通过调用此接口更新投诉通知的回调URL。
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @param request {@link WxMaComplaintNotifyUrlRequest} 请求数据
   * @return {@link WxMaComplaintNotifyUrlResult} 微信返回结果
   * @throws WxErrorException the wx error exception
   */
  WxMaComplaintNotifyUrlResult updateComplaintNotifyUrl(WxMaComplaintNotifyUrlRequest request) throws WxErrorException;

  /**
   * <pre>
   * 删除投诉通知回调地址API
   * 当商户不再需要推送通知时，可通过调用此接口删除投诉通知的回调URL，取消通知回调。
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @throws WxErrorException the wx error exception
   */
  void deleteComplaintNotifyUrl() throws WxErrorException;

  /**
   * <pre>
   * 提交回复API
   * 商户可通过调用此接口，提交回复内容。其中上传图片凭证需首先调用商户上传反馈图片接口，得到图片id，再将id填入请求。
   * 回复可配置文字链，传入跳转链接文案和跳转链接字段，用户点击即可跳转对应页面
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @param request {@link WxMaResponseRequest} 请求数据
   * @throws WxErrorException the wx error exception
   */
  void submitResponse(WxMaResponseRequest request) throws WxErrorException;

  /**
   * <pre>
   * 反馈处理完成API
   * 商户可通过调用此接口，反馈投诉单已处理完成。
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @param request {@link WxMaCompleteRequest} 请求数据
   * @throws WxErrorException the wx error exception
   */
  void complete(WxMaCompleteRequest request) throws WxErrorException;

  /**
   * <pre>
   * 商户上传反馈图片API
   * 商户可通过调用此接口上传反馈图片凭证，上传成功后可在提交回复时使用。
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @param imageFile 需要上传的图片文件
   * @return String 微信返回的媒体文件标识Id
   * @throws WxErrorException the wx error exception
   * @throws IOException      IO异常
   */
  String uploadResponseImage(File imageFile) throws WxErrorException, IOException;

  /**
   * <pre>
   * 商户上传反馈图片API
   * 商户可通过调用此接口上传反馈图片凭证，上传成功后可在提交回复时使用。
   * 文档详见: https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/guarantee/complaint.html
   * </pre>
   *
   * @param inputStream 需要上传的图片文件流
   * @param fileName    需要上传的图片文件名
   * @return String 微信返回的媒体文件标识Id
   * @throws WxErrorException the wx error exception
   * @throws IOException      IO异常
   */
  String uploadResponseImage(InputStream inputStream, String fileName) throws WxErrorException, IOException;

  /**
   * 回应交易保障投诉并确认是否同意和解。
   *
   * @param request 投诉单号、和解操作及文字或图片凭证
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/complaint/api_respondcomplaint.html">微信官方文档</a>
   */
  default WxMaBaseResponse respondComplaint(WxMaTradeRespondComplaintRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 respondComplaint");
  }

  /**
   * 补充交易保障投诉的处理凭证。
   *
   * @param request 投诉单号及文字或图片凭证
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/complaint/api_supplyproof.html">微信官方文档</a>
   */
  default WxMaBaseResponse supplyComplaintProof(WxMaTradeComplaintEvidenceRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 supplyComplaintProof");
  }

  /**
   * 提交交易保障投诉的退款凭证。
   *
   * @param request 投诉单号、文字或图片凭证和可选退货信息
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/complaint/api_submitrefund.html">微信官方文档</a>
   */
  default WxMaBaseResponse supplyComplaintRefund(WxMaTradeComplaintRefundRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 supplyComplaintRefund");
  }

  /**
   * 查询交易保障投诉的详情。
   *
   * @param complaintOrderId 交易保障投诉单 ID
   * @return 投诉单、处理进度和退货信息
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/complaint/api_getorderdetail.html">微信官方文档</a>
   */
  default WxMaTradeComplaintOrderDetailResponse getComplaintOrderDetail(String complaintOrderId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getComplaintOrderDetail");
  }

  /**
   * 提交交易保障投诉申诉材料。
   *
   * @param request 投诉单号及文字或图片材料
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/complaint/api_busiappeal.html">微信官方文档</a>
   */
  default WxMaBaseResponse appealComplaint(WxMaTradeComplaintEvidenceRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 appealComplaint");
  }
}
