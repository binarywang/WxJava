package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaFeedbackListResult;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序用户反馈。 */
public interface WxMaFeedbackService {

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/operation/api_getfeedback.html">分页查询用户反馈</a>。
   *
   * @param page 页码，从 1 开始
   * @param num 每页记录数
   * @param type 反馈类型，1 至 8，传 null 查询全部
   * @return 反馈列表与总条数，图片下载需要同条记录的 recordId 和 mediaIds
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaFeedbackListResult getFeedback(int page, int num, Integer type) throws WxErrorException;
}
