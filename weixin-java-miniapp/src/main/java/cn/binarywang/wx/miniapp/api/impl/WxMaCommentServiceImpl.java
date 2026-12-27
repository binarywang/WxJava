package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaCommentService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.comment.*;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

import java.util.List;
import java.util.StringJoiner;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Comment.*;

@RequiredArgsConstructor
public class WxMaCommentServiceImpl implements WxMaCommentService {
  private final WxMaService service;

  @Override
  public WxMaCommentListResponse getCommentList(WxMaCommentListRequest request) throws WxErrorException {
    StringJoiner query = new StringJoiner("&");
    addParameter(query, "startTime", request.getStartTime());
    addParameter(query, "endTime", request.getEndTime());
    addParameter(query, "filterType", request.getFilterType());
    addParameter(query, "offset", request.getOffset());
    addParameter(query, "limit", request.getLimit());
    return get(GET_COMMENT_LIST_URL, query.toString(), WxMaCommentListResponse.class);
  }

  @Override
  public WxMaCommentReplyListResponse getCommentReplyList(String commentId) throws WxErrorException {
    StringJoiner query = new StringJoiner("&");
    addParameter(query, "commentId", commentId);
    return get(GET_COMMENT_REPLY_LIST_URL, query.toString(), WxMaCommentReplyListResponse.class);
  }

  @Override
  public WxMaCommentDetailResponse getCommentInfo(String commentId) throws WxErrorException {
    StringJoiner query = new StringJoiner("&");
    addParameter(query, "commentId", commentId);
    return get(GET_COMMENT_INFO_URL, query.toString(), WxMaCommentDetailResponse.class);
  }

  @Override
  public WxMaCommentOperationResponse addReply(String commentId, String content) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("commentId", commentId);
    body.addProperty("content", content);
    return post(ADD_REPLY_URL, body);
  }

  @Override
  public WxMaCommentOperationResponse deleteReply(String commentId, String replyId) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("commentId", commentId);
    body.addProperty("replyId", replyId);
    return post(DELETE_REPLY_URL, body);
  }

  @Override
  public WxMaCommentOperationResponse addCommentReply(String commentId, String replyId, String content) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("commentId", commentId);
    body.addProperty("replyId", replyId);
    body.addProperty("content", content);
    return post(ADD_COMMENT_REPLY_URL, body);
  }

  @Override
  public WxMaCommentOperationResponse deleteCommentReply(String commentId, String replyId, String commentReplyId) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("commentId", commentId);
    body.addProperty("replyId", replyId);
    body.addProperty("commentReplyId", commentReplyId);
    return post(DELETE_COMMENT_REPLY_URL, body);
  }

  @Override
  public WxMaCommentOperationResponse resetApiKfQuota(String commentId) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("commentId", commentId);
    return post(RESET_API_KF_QUOTA_URL, body);
  }

  @Override
  public WxMaCommentOperationResponse confirmCompromise(String commentId, List<String> picList, String content) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("commentId", commentId);
    body.add("picList", WxMaGsonBuilder.create().toJsonTree(picList));
    body.addProperty("content", content);
    return post(CONFIRM_COMPROMISE_URL, body);
  }

  private static void addParameter(StringJoiner query, String key, Object value) {
    if (value != null) {
      query.add(key + "=" + SensitiveRequestUtils.encodeQueryValue(value.toString()));
    }
  }

  private <T> T get(String url, String query, Class<T> resultType) throws WxErrorException {
    try {
      return parse(this.service.get(url, query), resultType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private WxMaCommentOperationResponse post(String url, JsonObject body) throws WxErrorException {
    try {
      return parse(this.service.post(url, body.toString()), WxMaCommentOperationResponse.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private <T> T parse(String body, Class<T> resultType) throws WxErrorException {
    WxError error = WxError.fromJson(body, WxType.MiniApp);
    if (error.getErrorCode() != 0) {
      throw new WxErrorException(error);
    }
    return WxMaGsonBuilder.create().fromJson(body, resultType);
  }
}
