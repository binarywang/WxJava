package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.comment.*;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.List;

/** 小程序交易保障评价、评论和回复接口。 */
public interface WxMaCommentService {

  /**
   * 查询小程序的评价列表。
   *
   * @param request 查询时间范围、筛选与分页参数
   * @return 分页评价列表
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/comment/api_getccommentlist.html">微信官方文档</a>
   */
  WxMaCommentListResponse getCommentList(WxMaCommentListRequest request) throws WxErrorException;

  /**
   * 查询指定评价的首条评论和后续回复。
   *
   * @param commentId 评价 ID
   * @return 评价的评论和回复
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/comment/api_getcommentreplylist.html">微信官方文档</a>
   */
  WxMaCommentReplyListResponse getCommentReplyList(String commentId) throws WxErrorException;

  /**
   * 查询指定评价的详情。
   *
   * @param commentId 评价 ID
   * @return 评价、差评处理进度与改评前的信息
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/comment/api_getcommentinfo.html">微信官方文档</a>
   */
  WxMaCommentDetailResponse getCommentInfo(String commentId) throws WxErrorException;

  /**
   * 创建评价下的首条评论。
   *
   * @param commentId 评价 ID
   * @param content 评论文字
   * @return 操作状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/comment/api_addreply.html">微信官方文档</a>
   */
  WxMaCommentOperationResponse addReply(String commentId, String content) throws WxErrorException;

  /**
   * 删除首条评论及其所有后续回复。
   *
   * @param commentId 评价 ID
   * @param replyId 首条评论 ID
   * @return 操作状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/comment/api_deletereply.html">微信官方文档</a>
   */
  WxMaCommentOperationResponse deleteReply(String commentId, String replyId) throws WxErrorException;

  /**
   * 回复评价中的首条评论。
   *
   * @param commentId 评价 ID
   * @param replyId 首条评论 ID
   * @param content 回复文字
   * @return 操作状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/comment/api_addcommentreply.html">微信官方文档</a>
   */
  WxMaCommentOperationResponse addCommentReply(String commentId, String replyId, String content) throws WxErrorException;

  /**
   * 删除一条后续回复。
   *
   * @param commentId 评价 ID
   * @param replyId 首条评论 ID
   * @param commentReplyId 后续回复 ID
   * @return 操作状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/comment/api_deletecommentreply.html">微信官方文档</a>
   */
  WxMaCommentOperationResponse deleteCommentReply(String commentId, String replyId, String commentReplyId) throws WxErrorException;

  /**
   * 重置指定评价的差评客服额度。
   *
   * @param commentId 评价 ID
   * @return 操作状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/comment/api_resetapikfquota.html">微信官方文档</a>
   */
  WxMaCommentOperationResponse resetApiKfQuota(String commentId) throws WxErrorException;

  /**
   * 反馈与评价用户的和解状态。
   *
   * @param commentId 评价 ID
   * @param picList 和解图片的微信素材 ID 列表
   * @param content 和解文字
   * @return 操作状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/transaction-guarantee/comment/api_confirmcompromise.html">微信官方文档</a>
   */
  WxMaCommentOperationResponse confirmCompromise(String commentId, List<String> picList, String content) throws WxErrorException;
}
