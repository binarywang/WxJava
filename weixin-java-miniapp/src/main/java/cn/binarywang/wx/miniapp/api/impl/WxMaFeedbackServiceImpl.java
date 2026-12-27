package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Feedback.GET_FEEDBACK_MEDIA_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Feedback.GET_FEEDBACK_URL;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaFeedbackService;
import cn.binarywang.wx.miniapp.bean.WxMaFeedbackListResult;
import java.io.OutputStream;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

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

  @Override
  public long getFeedbackMedia(long recordId, String mediaId, OutputStream output) throws WxErrorException {
    String query = "record_id=" + recordId + "&media_id=" + SensitiveRequestUtils.encodeQueryValue(mediaId);
    try {
      return service.execute(WxMaFileDownloadExecutor.get(service.getRequestHttp(), output),
        GET_FEEDBACK_MEDIA_URL, query);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
