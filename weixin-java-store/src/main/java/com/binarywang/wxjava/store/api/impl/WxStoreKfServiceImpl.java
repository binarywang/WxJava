package com.binarywang.wxjava.store.api.impl;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Kf.COS_UPLOAD_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Kf.GET_MCH_TICKET_DETAIL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Kf.GET_MCH_TICKET_LIST;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Kf.GET_TICKET_CLASS_CONFIG;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Kf.OPERATE_MCH_TICKET;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Kf.SEND_MSG_URL;

import com.binarywang.wxjava.store.api.WxStoreKfService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.kf.MchTicketDetailResponse;
import com.binarywang.wxjava.store.bean.kf.MchTicketListParam;
import com.binarywang.wxjava.store.bean.kf.MchTicketListResponse;
import com.binarywang.wxjava.store.bean.kf.MchTicketOperateParam;
import com.binarywang.wxjava.store.bean.kf.TicketClassConfigResponse;
import com.binarywang.wxjava.store.bean.kf.WxStoreKfCosUploadResponse;
import com.binarywang.wxjava.store.bean.kf.WxStoreKfSendMsgParam;
import com.binarywang.wxjava.store.bean.kf.WxStoreKfSendMsgResponse;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import java.util.Collections;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.executor.CommonUploadRequestExecutor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import org.apache.commons.lang3.StringUtils;

/** 微信小店商家客服服务实现。 */
public class WxStoreKfServiceImpl implements WxStoreKfService {

  private final BaseWxStoreServiceImpl<?, ?> channelService;

  public WxStoreKfServiceImpl(BaseWxStoreServiceImpl<?, ?> channelService) {
    this.channelService = channelService;
  }

  @Override
  public String uploadMedia(String openId, String msgType, byte[] file) throws WxErrorException {
    return uploadMedia(openId, msgType, null, file);
  }

  @Override
  public String uploadMedia(String openId, String msgType, String fileName, byte[] file) throws WxErrorException {
    if (StringUtils.isBlank(openId) || StringUtils.isBlank(msgType) || file == null || file.length == 0) {
      throw new IllegalArgumentException("openId、msgType与非空file不能为空");
    }
    CommonUploadParam uploadParam = CommonUploadParam.fromBytes("file", fileName, file)
      .addFormField("open_id", openId)
      .addFormField("msg_type", msgType);
    try {
      String responseJson = channelService.executeWithoutLog(
        CommonUploadRequestExecutor.create(channelService), COS_UPLOAD_URL, uploadParam);
      WxStoreKfCosUploadResponse decoded = JsonUtils.decodeWithoutLog(responseJson, WxStoreKfCosUploadResponse.class);
      return decoded == null ? null : decoded.getCosUrl();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxStoreKfSendMsgResponse sendMessage(WxStoreKfSendMsgParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getOpenId()) || StringUtils.isBlank(param.getMsgType())) {
      throw new IllegalArgumentException("param、openId与msgType不能为空");
    }
    return channelService.postSensitive(SEND_MSG_URL, JsonUtils.encode(param), WxStoreKfSendMsgResponse.class);
  }

  @Override
  public TicketClassConfigResponse getTicketClassConfig() throws WxErrorException {
    return postTicket(GET_TICKET_CLASS_CONFIG, Collections.emptyMap(), TicketClassConfigResponse.class);
  }

  @Override
  public MchTicketListResponse getMchTicketList(MchTicketListParam param) throws WxErrorException {
    if (param == null) {
      throw new IllegalArgumentException("param不能为空");
    }
    return postTicket(GET_MCH_TICKET_LIST, param, MchTicketListResponse.class);
  }

  @Override
  public MchTicketDetailResponse getMchTicketDetail(String ticketId) throws WxErrorException {
    if (StringUtils.isBlank(ticketId)) {
      throw new IllegalArgumentException("ticketId不能为空");
    }
    return postTicket(GET_MCH_TICKET_DETAIL, Collections.singletonMap("ticket_id", ticketId), MchTicketDetailResponse.class);
  }

  @Override
  public WxStoreBaseResponse operateMchTicket(MchTicketOperateParam param) throws WxErrorException {
    if (param == null) {
      throw new IllegalArgumentException("param不能为空");
    }
    return postTicket(OPERATE_MCH_TICKET, param, WxStoreBaseResponse.class);
  }

  private <T extends WxStoreBaseResponse> T postTicket(String url, Object request, Class<T> responseType)
    throws WxErrorException {
    try {
      String json = channelService.executeWithoutLog(SimplePostRequestExecutor.create(channelService), url,
        JsonUtils.encode(request));
      T decoded = JsonUtils.decodeWithoutLog(json, responseType);
      return decoded == null ? ResponseUtils.internalError(responseType) : decoded;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
