package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Feedback.GET_FEEDBACK_URL;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaFeedbackService;
import cn.binarywang.wx.miniapp.bean.WxMaFeedbackListResult;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

@RequiredArgsConstructor
public class WxMaFeedbackServiceImpl implements WxMaFeedbackService {
  private final WxMaService service;

  @Override
  public WxMaFeedbackListResult getFeedback(int page, int num, Integer type) throws WxErrorException {
    String query = "page=" + page + "&num=" + num;
    if (type != null) {
      query += "&type=" + type;
    }
    return WxMaSensitiveRequest.get(service, GET_FEEDBACK_URL, query, WxMaFeedbackListResult.class);
  }
}
