package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.result.WxMediaUploadResult;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.MediaUploadRequestExecutor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.mp.api.WxMpKefuService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.kefu.WxMpKefuMessage;
import me.chanjar.weixin.mp.bean.kefu.request.WxMpKfAccountRequest;
import me.chanjar.weixin.mp.bean.kefu.request.WxMpKfSessionRequest;
import me.chanjar.weixin.mp.bean.kefu.result.*;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.Date;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.Kefu.*;

/**
 * @author Binary Wang
 */
@Slf4j
@RequiredArgsConstructor
public class WxMpKefuServiceImpl implements WxMpKefuService {
  private final WxMpService wxMpService;

  @Override
  public boolean sendKefuMessage(WxMpKefuMessage message) throws WxErrorException {
    return this.sendKefuMessageWithResponse(message) != null;
  }

  @Override
  public String sendKefuMessageWithResponse(WxMpKefuMessage message) throws WxErrorException {
    if (message == null || StringUtils.isAnyBlank(message.getToUser(), message.getMsgType())) {
      throw new IllegalArgumentException("客服消息接收方 touser 和 msgtype 不能为空");
    }
    return this.wxMpService.post(MESSAGE_CUSTOM_SEND, message.toJson());
  }

  @Override
  public WxMpKfList kfList() throws WxErrorException {
    return this.kfList(null);
  }

  @Override
  public WxMpKfList kfList(String businessId) throws WxErrorException {
    String queryParam = StringUtils.isBlank(businessId) ? null
      : "business_id=" + SensitiveRequestUtils.encodeQueryValue(businessId);
    String responseContent = this.wxMpService.get(GET_KF_LIST, queryParam);
    return WxMpKfList.fromJson(responseContent);
  }

  @Override
  public WxMpKfOnlineList kfOnlineList() throws WxErrorException {
    return this.kfOnlineList(null);
  }

  @Override
  public WxMpKfOnlineList kfOnlineList(String businessId) throws WxErrorException {
    String queryParam = StringUtils.isBlank(businessId) ? null
      : "business_id=" + SensitiveRequestUtils.encodeQueryValue(businessId);
    String responseContent = this.wxMpService.get(GET_ONLINE_KF_LIST, queryParam);
    return WxMpKfOnlineList.fromJson(responseContent);
  }

  @Override
  public boolean kfAccountAdd(WxMpKfAccountRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getKfAccount())) {
      throw new IllegalArgumentException("客服账号请求及 kfAccount 不能为空");
    }
    String responseContent = this.wxMpService.post(KFACCOUNT_ADD, request.toJson());
    return responseContent != null;
  }

  @Override
  public boolean kfAccountUpdate(WxMpKfAccountRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getKfAccount())) {
      throw new IllegalArgumentException("客服账号请求及 kfAccount 不能为空");
    }
    String responseContent = this.wxMpService.post(KFACCOUNT_UPDATE, request.toJson());
    return responseContent != null;
  }

  @Override
  public boolean kfAccountInviteWorker(WxMpKfAccountRequest request) throws WxErrorException {
    if (request == null || StringUtils.isAnyBlank(request.getKfAccount(), request.getInviteWx())) {
      throw new IllegalArgumentException("客服账号与 inviteWx 不能为空");
    }
    String responseContent = this.wxMpService.post(KFACCOUNT_INVITE_WORKER, request.toJson());
    return responseContent != null;
  }

  @Override
  public boolean kfAccountUploadHeadImg(String kfAccount, File imgFile) throws WxErrorException {
    if (StringUtils.isBlank(kfAccount) || imgFile == null || !imgFile.isFile()) {
      throw new IllegalArgumentException("客服账号与有效头像图片文件不能为空");
    }
    WxMediaUploadResult responseContent = this.wxMpService
      .execute(MediaUploadRequestExecutor.create(this.wxMpService.getRequestHttp()),
        String.format(KFACCOUNT_UPLOAD_HEAD_IMG.getUrl(this.wxMpService.getWxMpConfigStorage()),
          SensitiveRequestUtils.encodeQueryValue(kfAccount)), imgFile);
    return responseContent != null;
  }

  @Override
  public boolean kfAccountDel(String kfAccount) throws WxErrorException {
    if (StringUtils.isBlank(kfAccount)) {
      throw new IllegalArgumentException("客服账号 kfAccount 不能为空");
    }
    String responseContent = this.wxMpService.get(String.format(KFACCOUNT_DEL.getUrl(this.wxMpService.getWxMpConfigStorage()),
      SensitiveRequestUtils.encodeQueryValue(kfAccount)), null);
    return responseContent != null;
  }

  @Override
  public boolean kfSessionCreate(String openid, String kfAccount) throws WxErrorException {
    if (StringUtils.isAnyBlank(openid, kfAccount)) {
      throw new IllegalArgumentException("openid 和 kfAccount 不能为空");
    }
    WxMpKfSessionRequest request = new WxMpKfSessionRequest(kfAccount, openid);
    String responseContent = this.wxMpService.post(KFSESSION_CREATE, request.toJson());
    return responseContent != null;
  }

  @Override
  public boolean kfSessionClose(String openid, String kfAccount) throws WxErrorException {
    if (StringUtils.isAnyBlank(openid, kfAccount)) {
      throw new IllegalArgumentException("openid 和 kfAccount 不能为空");
    }
    WxMpKfSessionRequest request = new WxMpKfSessionRequest(kfAccount, openid);
    String responseContent = this.wxMpService.post(KFSESSION_CLOSE, request.toJson());
    return responseContent != null;
  }

  @Override
  public WxMpKfSessionGetResult kfSessionGet(String openid) throws WxErrorException {
    if (StringUtils.isBlank(openid)) {
      throw new IllegalArgumentException("openid 不能为空");
    }
    String responseContent = this.wxMpService.get(String.format(KFSESSION_GET_SESSION
      .getUrl(this.wxMpService.getWxMpConfigStorage()), SensitiveRequestUtils.encodeQueryValue(openid)), null);
    return WxMpKfSessionGetResult.fromJson(responseContent);
  }

  @Override
  public WxMpKfSessionList kfSessionList(String kfAccount) throws WxErrorException {
    if (StringUtils.isBlank(kfAccount)) {
      throw new IllegalArgumentException("客服账号 kfAccount 不能为空");
    }
    String responseContent = this.wxMpService.get(String.format(KFSESSION_GET_SESSION_LIST
      .getUrl(this.wxMpService.getWxMpConfigStorage()), SensitiveRequestUtils.encodeQueryValue(kfAccount)), null);
    return WxMpKfSessionList.fromJson(responseContent);
  }

  @Override
  public WxMpKfSessionWaitCaseList kfSessionGetWaitCase() throws WxErrorException {
    String responseContent = this.wxMpService.get(KFSESSION_GET_WAIT_CASE, null);
    return WxMpKfSessionWaitCaseList.fromJson(responseContent);
  }

  @Override
  public WxMpKfMsgList kfMsgList(Date startTime, Date endTime, Long msgId, Integer number) throws WxErrorException {
    if (startTime == null || endTime == null || msgId == null || number == null) {
      throw new IllegalArgumentException("起始时间、结束时间、msgId 和 number 不能为空");
    }
    if (number <= 0 || number > 10000) {
      throw new WxErrorException("非法参数请求，每次最多查询10000条记录！");
    }

    if (startTime.after(endTime)) {
      throw new WxErrorException("起始时间不能晚于结束时间！");
    }

    JsonObject param = new JsonObject();
    param.addProperty("starttime", startTime.getTime() / 1000);
    param.addProperty("endtime", endTime.getTime() / 1000);
    param.addProperty("msgid", msgId);
    param.addProperty("number", number);

    String responseContent = this.wxMpService.post(MSG_RECORD_LIST, param.toString());

    return WxMpKfMsgList.fromJson(responseContent);
  }

  @Override
  public WxMpKfMsgList kfMsgList(Date startTime, Date endTime) throws WxErrorException {
    int number = 10000;
    WxMpKfMsgList result = this.kfMsgList(startTime, endTime, 1L, number);

    if (result != null && Integer.valueOf(number).equals(result.getNumber())) {
      Long msgId = result.getMsgId();
      WxMpKfMsgList followingResult = this.kfMsgList(startTime, endTime, msgId, number);
      while (followingResult != null && followingResult.getRecords() != null && !followingResult.getRecords().isEmpty()) {
        result.getRecords().addAll(followingResult.getRecords());
        result.setNumber(result.getNumber() + followingResult.getNumber());
        result.setMsgId(followingResult.getMsgId());
        followingResult = this.kfMsgList(startTime, endTime, followingResult.getMsgId(), number);
      }
    }

    return result;
  }

  @Override
  public boolean sendKfTypingState(String openid, String command) throws WxErrorException {
    return this.sendKfTypingState(openid, command, null);
  }

  @Override
  public boolean sendKfTypingState(String openid, String command, String businessId) throws WxErrorException {
    if (StringUtils.isAnyBlank(openid, command)) {
      throw new IllegalArgumentException("openid 和 command 不能为空");
    }
    JsonObject params = new JsonObject();
    params.addProperty("touser", openid);
    params.addProperty("command", command);
    if (StringUtils.isNotBlank(businessId)) {
      params.addProperty("businessid", businessId);
    }
    String responseContent = this.wxMpService.post(CUSTOM_TYPING, params.toString());
    return responseContent != null;
  }

}
