package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaFeedbackListResult;
import java.io.OutputStream;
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

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/operation/api_getfeedbackmedia.html">下载用户反馈图片</a>。
   *
   * @param recordId 反馈记录的 recordId
   * @param mediaId 该条反馈的原始图片标识，无需预先编码
   * @param output 调用方提供并负责关闭的输出流
   * @return 写入的图片字节数
   * @throws WxErrorException 微信接口调用失败
   */
  long getFeedbackMedia(long recordId, String mediaId, OutputStream output) throws WxErrorException;
}
