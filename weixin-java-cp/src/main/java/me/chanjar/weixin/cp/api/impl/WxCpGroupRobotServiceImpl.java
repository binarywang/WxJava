package me.chanjar.weixin.cp.api.impl;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.bean.result.WxMediaUploadResult;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpGroupRobotService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.article.NewArticle;
import me.chanjar.weixin.cp.bean.message.WxCpGroupRobotMessage;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import me.chanjar.weixin.cp.constant.WxCpApiPathConsts;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpConsts.GroupRobotMsgType;

/**
 * 企业微信群机器人消息发送api 实现
 *
 * @author yr  created on  2020-08-20
 */
@RequiredArgsConstructor
public class WxCpGroupRobotServiceImpl implements WxCpGroupRobotService {
  private static final long MIN_MEDIA_BYTES_EXCLUSIVE = 5L;
  private static final long MAX_FILE_BYTES = 20L * 1024 * 1024;
  private static final long MAX_VOICE_BYTES = 2L * 1024 * 1024;

  private final WxCpService cpService;

  private String getWebhookUrl() throws WxErrorException {
    WxCpConfigStorage wxCpConfigStorage = this.cpService.getWxCpConfigStorage();
    final String webhookKey = wxCpConfigStorage.getWebhookKey();
    if (StringUtils.isEmpty(webhookKey)) {
      throw new WxErrorException("请先设置WebhookKey");
    }
    return wxCpConfigStorage.getApiUrl(WxCpApiPathConsts.WEBHOOK_SEND) + webhookKey;
  }

  @Override
  public void sendText(String content, List<String> mentionedList, List<String> mobileList) throws WxErrorException {
    this.sendText(this.getWebhookUrl(), content, mentionedList, mobileList);
  }

  @Override
  public void sendMarkdown(String content) throws WxErrorException {
    this.sendMarkdown(this.getWebhookUrl(), content);
  }

  @Override
  public void sendMarkdownV2(String content) throws WxErrorException {
    this.sendMarkdownV2(this.getWebhookUrl(), content);
  }

  @Override
  public void sendImage(String base64, String md5) throws WxErrorException {
    this.sendImage(this.getWebhookUrl(), base64, md5);
  }

  @Override
  public void sendNews(List<NewArticle> articleList) throws WxErrorException {
    this.sendNews(this.getWebhookUrl(), articleList);
  }

  @Override
  public void sendText(String webhookUrl, String content, List<String> mentionedList, List<String> mobileList) throws WxErrorException {
    this.cpService.postWithoutToken(webhookUrl, new WxCpGroupRobotMessage()
      .setMsgType(GroupRobotMsgType.TEXT)
      .setContent(content)
      .setMentionedList(mentionedList)
      .setMentionedMobileList(mobileList)
      .toJson());
  }

  @Override
  public void sendMarkdown(String webhookUrl, String content) throws WxErrorException {
    this.cpService.postWithoutToken(webhookUrl, new WxCpGroupRobotMessage()
      .setMsgType(GroupRobotMsgType.MARKDOWN)
      .setContent(content)
      .toJson());
  }

  @Override
  public void sendMarkdownV2(String webhookUrl, String content) throws WxErrorException {
    this.cpService.postWithoutToken(webhookUrl, new WxCpGroupRobotMessage()
      .setMsgType(GroupRobotMsgType.MARKDOWN_V2)
      .setContent(content)
      .toJson());
  }

  @Override
  public void sendImage(String webhookUrl, String base64, String md5) throws WxErrorException {
    this.cpService.postWithoutToken(webhookUrl, new WxCpGroupRobotMessage()
      .setMsgType(GroupRobotMsgType.IMAGE)
      .setBase64(base64)
      .setMd5(md5).toJson());
  }

  @Override
  public void sendNews(String webhookUrl, List<NewArticle> articleList) throws WxErrorException {
    this.cpService.postWithoutToken(webhookUrl, new WxCpGroupRobotMessage()
      .setMsgType(GroupRobotMsgType.NEWS)
      .setArticles(articleList).toJson());
  }

  @Override
  public void sendFile(String webhookUrl, String mediaId) throws WxErrorException {
    this.cpService.postWithoutToken(webhookUrl, new WxCpGroupRobotMessage()
      .setMsgType(GroupRobotMsgType.FILE)
      .setMediaId(mediaId).toJson());
  }


  @Override
  public void sendVoice(String webhookUrl, String mediaId) throws WxErrorException {
    this.cpService.postWithoutToken(webhookUrl, new WxCpGroupRobotMessage()
      .setMsgType(GroupRobotMsgType.VOICE)
      .setMediaId(mediaId).toJson());
  }

  @Override
  public void sendTemplateCardMessage(String webhookUrl, WxCpGroupRobotMessage wxCpGroupRobotMessage) throws WxErrorException {
    this.cpService.postWithoutToken(webhookUrl, wxCpGroupRobotMessage.toJson());
  }

  @Override
  public WxMediaUploadResult uploadMedia(String type, File file) throws WxErrorException {
    byte[] content = readAndValidateFile(type, file);
    return doUploadMedia(getConfiguredWebhookKey(), type, file.getName(), content, false);
  }

  @Override
  public WxMediaUploadResult uploadMedia(String type, String fileName, byte[] content) throws WxErrorException {
    validateUploadArgs(type, fileName, content);
    return doUploadMedia(getConfiguredWebhookKey(), type, fileName, content, false);
  }

  @Override
  public WxMediaUploadResult uploadMedia(String webhookUrlOrKey, String type, File file) throws WxErrorException {
    byte[] content = readAndValidateFile(type, file);
    return doUploadMedia(webhookUrlOrKey, type, file.getName(), content, false);
  }

  @Override
  public WxMediaUploadResult uploadMedia(String webhookUrlOrKey, String type, String fileName, byte[] content)
    throws WxErrorException {
    return doUploadMedia(webhookUrlOrKey, type, fileName, content, true);
  }

  private byte[] readAndValidateFile(String type, File file) {
    validateUploadType(type);
    if (file == null || !file.isFile()) {
      throw new IllegalArgumentException("待上传文件不存在或不是常规文件");
    }
    String fileName = file.getName();
    validateMediaFileName(type, fileName);
    validateMediaSize(type, file.length());
    byte[] content;
    try {
      content = Files.readAllBytes(file.toPath());
    } catch (IOException e) {
      throw SensitiveRequestUtils.sanitize(new WxRuntimeException("读取待上传文件失败"));
    }
    validateMediaSize(type, content.length);
    return content;
  }

  private void validateUploadArgs(String type, String fileName, byte[] content) {
    validateUploadType(type);
    validateMediaFileName(type, fileName);
    if (content == null) {
      throw new IllegalArgumentException("待上传文件内容不能为空");
    }
    validateMediaSize(type, content.length);
  }

  private String getConfiguredWebhookKey() throws WxErrorException {
    String webhookKey = this.cpService.getWxCpConfigStorage().getWebhookKey();
    if (StringUtils.isBlank(webhookKey)) {
      throw new WxErrorException("请先设置WebhookKey");
    }
    return webhookKey;
  }

  private WxMediaUploadResult doUploadMedia(String webhookUrlOrKey, String type, String fileName, byte[] content,
                                            boolean validate) throws WxErrorException {
    if (validate) {
      validateUploadArgs(type, fileName, content);
    }
    String uploadUrl = buildUploadMediaUrl(webhookUrlOrKey, type);
    try {
      String response = this.cpService.uploadWithoutToken(uploadUrl,
        CommonUploadParam.fromBytes("media", fileName, content));
      WxError error = WxError.fromJson(response, WxType.CP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxMediaUploadResult.fromJson(response);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void validateUploadType(String type) {
    if (!GroupRobotMsgType.FILE.equals(type) && !GroupRobotMsgType.VOICE.equals(type)) {
      throw new IllegalArgumentException("群机器人上传文件类型仅支持file或voice");
    }
  }

  private void validateMediaFileName(String type, String fileName) {
    if (StringUtils.isBlank(fileName) || fileName.contains("/") || fileName.contains("\\")) {
      throw new IllegalArgumentException("文件名不能为空且不能包含路径分隔符");
    }
    if (GroupRobotMsgType.VOICE.equals(type)) {
      int dotIndex = fileName.lastIndexOf('.');
      if (dotIndex <= 0 || !"amr".equals(fileName.substring(dotIndex + 1).toLowerCase(Locale.ROOT))) {
        throw new IllegalArgumentException("语音文件仅支持AMR格式");
      }
    }
  }

  private void validateMediaSize(String type, long length) {
    if (length <= MIN_MEDIA_BYTES_EXCLUSIVE) {
      throw new IllegalArgumentException("上传文件大小必须大于5字节");
    }
    long maxBytes = GroupRobotMsgType.VOICE.equals(type) ? MAX_VOICE_BYTES : MAX_FILE_BYTES;
    if (length > maxBytes) {
      throw new IllegalArgumentException("上传文件大小超出限制");
    }
  }

  private String buildUploadMediaUrl(String webhookUrlOrKey, String type) {
    if (StringUtils.isBlank(webhookUrlOrKey)) {
      throw new IllegalArgumentException("webhook key不能为空");
    }
    String trimmed = webhookUrlOrKey.trim();
    if (!trimmed.contains("://") && !trimmed.contains("?")) {
      String baseUrl = this.cpService.getWxCpConfigStorage().getApiUrl(WxCpApiPathConsts.WEBHOOK_UPLOAD_MEDIA);
      return baseUrl + "?key=" + SensitiveRequestUtils.encodeQueryValue(trimmed) + "&type=" + type;
    }
    String key = extractWebhookKey(trimmed);
    String basePath;
    int webhookIdx = trimmed.indexOf("/cgi-bin/webhook/");
    if (webhookIdx >= 0) {
      basePath = trimmed.substring(0, webhookIdx) + WxCpApiPathConsts.WEBHOOK_UPLOAD_MEDIA;
    } else {
      basePath = this.cpService.getWxCpConfigStorage().getApiUrl(WxCpApiPathConsts.WEBHOOK_UPLOAD_MEDIA);
    }
    return basePath + "?key=" + SensitiveRequestUtils.encodeQueryValue(key) + "&type=" + type;
  }

  private String extractWebhookKey(String url) {
    String query;
    try {
      query = URI.create(url).getRawQuery();
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("webhook地址格式不正确");
    }
    if (StringUtils.isNotBlank(query)) {
      for (String pair : query.split("&")) {
        int eq = pair.indexOf('=');
        if (eq > 0 && "key".equals(pair.substring(0, eq))) {
          String value = pair.substring(eq + 1);
          if (StringUtils.isNotBlank(value)) {
            try {
              return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
            } catch (UnsupportedEncodingException e) {
              throw new IllegalStateException("UTF-8 is not available");
            }
          }
        }
      }
    }
    throw new IllegalArgumentException("webhook地址缺少有效的key参数");
  }

}
