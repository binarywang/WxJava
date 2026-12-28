package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpOaMailService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailAliases;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailCommonSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailContent;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailMeetingSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailPage;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailScheduleSendRequest;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_APP_GET_EMAIL_ALIAS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_APP_GET_MAIL_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_APP_READ_MAIL;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_APP_UPDATE_EMAIL_ALIAS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.EXMAIL_APP_COMPOSE_SEND;

/**
 * 企业微信邮件接口实现类.
 *
 * @author Hugo
 */
@Slf4j
@RequiredArgsConstructor
public class WxCpOMailServiceImpl implements WxCpOaMailService {
  private final WxCpService cpService;

  /**
   * 发送普通邮件
   * 应用可以通过该接口发送普通邮件，支持附件能力。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/exmail/app/compose_send?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 发送普通邮件请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  @Override
  public WxCpBaseResp mailCommonSend(@NonNull WxCpMailCommonSendRequest request) throws WxErrorException {
    return this.mailSend(request.toJson());
  }

  /**
   * 发送日程邮件
   * 应用可以通过该接口发送日程邮件。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/exmail/app/compose_send?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 发送日程邮件请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  @Override
  public WxCpBaseResp mailScheduleSend(@NonNull WxCpMailScheduleSendRequest request) throws WxErrorException {
    return this.mailSend(request.toJson());
  }

  /**
   * 发送会议邮件
   * 应用可以通过该接口发送会议邮件。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/exmail/app/compose_send?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 发送会议邮件请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  @Override
  public WxCpBaseResp mailMeetingSend(@NonNull WxCpMailMeetingSendRequest request) throws WxErrorException {

    return this.mailSend(request.toJson());
  }

  private WxCpBaseResp mailSend(String request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(EXMAIL_APP_COMPOSE_SEND);
    String responseContent = this.cpService.post(apiUrl, request);
    return WxCpBaseResp.fromJson(responseContent);
  }

  private String url(String path) {
    return cpService.getWxCpConfigStorage().getApiUrl(path);
  }

  private <T> T post(String path, JsonObject body, Class<T> type) throws WxErrorException {
    return WxCpGsonBuilder.create().fromJson(cpService.post(url(path), body.toString()), type);
  }

  @Override
  public WxCpMailPage listAppMails(
    long beginTime, long endTime, String cursor, Integer limit) throws WxErrorException {
    if (beginTime < 0 || endTime < beginTime || endTime > 0xffffffffL) {
      throw new IllegalArgumentException("邮件起止时间须为有序的无符号32位时间戳");
    }
    if (limit != null && (limit < 1 || limit > 1000)) {
      throw new IllegalArgumentException("每页邮件数须为1到1000");
    }
    JsonObject body = new JsonObject();
    body.addProperty("begin_time", beginTime);
    body.addProperty("end_time", endTime);
    if (StringUtils.isNotEmpty(cursor)) {
      body.addProperty("cursor", cursor);
    }
    if (limit != null) {
      body.addProperty("limit", limit);
    }
    return post(EXMAIL_APP_GET_MAIL_LIST, body, WxCpMailPage.class);
  }

  private JsonObject required(String name, String value) {
    if (StringUtils.isBlank(value)) {
      throw new IllegalArgumentException(name + " 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty(name, value);
    return body;
  }

  @Override
  public WxCpMailContent readAppMail(String mailId) throws WxErrorException {
    return post(EXMAIL_APP_READ_MAIL, required("mail_id", mailId), WxCpMailContent.class);
  }

  @Override
  public WxCpBaseResp updateAppEmailAlias(String newEmail) throws WxErrorException {
    return post(EXMAIL_APP_UPDATE_EMAIL_ALIAS, required("new_email", newEmail), WxCpBaseResp.class);
  }

  @Override
  public WxCpMailAliases getAppEmailAlias() throws WxErrorException {
    String response = cpService.post(url(EXMAIL_APP_GET_EMAIL_ALIAS), "");
    return WxCpGsonBuilder.create().fromJson(response, WxCpMailAliases.class);
  }
}
