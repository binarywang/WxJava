package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpChatDataService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAsyncProgramResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAsyncProgramTaskRequest;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAsyncProgramTaskResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAuthUserListResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataCheckDebugModeResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataCorpAuthInfoResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataHideSensitiveInfoConfig;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataHideSensitiveInfoResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataLogLevelResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataSyncCallProgramRequest;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataSyncCallProgramResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataUploadMediaResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpDocDataAuthInfoResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpDocDataAuthUserListResult;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ChatData.*;

/**
 * 企业微信数据与智能专区接口实现.
 *
 * @author Binary Wang
 */
@RequiredArgsConstructor
public class WxCpChatDataServiceImpl implements WxCpChatDataService {
  private static final int MIN_MEDIA_BYTES = 6;
  private static final int MAX_MEDIA_BYTES = 60 * 1024 * 1024;
  private static final int STREAM_BUFFER_SIZE = 8192;

  private final WxCpService cpService;

  @Override
  public WxCpBaseResp setPublicKey(String publicKey, int publicKeyVer) throws WxErrorException {
    if (StringUtils.isBlank(publicKey)) {
      throw new IllegalArgumentException("publicKey 不能为空");
    }
    if (publicKeyVer <= 0) {
      throw new IllegalArgumentException("publicKeyVer 必须为正整数");
    }
    JsonObject request = new JsonObject();
    request.addProperty("public_key", publicKey);
    request.addProperty("public_key_ver", publicKeyVer);
    return post(SET_PUBLIC_KEY, request.toString(), WxCpBaseResp.class);
  }

  @Override
  public WxCpChatDataAuthUserListResult getAuthUserList(String cursor, Integer limit) throws WxErrorException {
    JsonObject request = buildAuthUserListRequest(cursor, limit);
    return post(GET_AUTH_USER_LIST, request.toString(), WxCpChatDataAuthUserListResult.class);
  }

  @Override
  public WxCpDocDataAuthUserListResult getDocDataAuthUserList(String cursor, Integer limit) throws WxErrorException {
    JsonObject request = buildAuthUserListRequest(cursor, limit);
    return post(DOCDATA_GET_AUTH_USER_LIST, request.toString(), WxCpDocDataAuthUserListResult.class);
  }

  @Override
  public WxCpChatDataCorpAuthInfoResult getCorpAuthInfo() throws WxErrorException {
    return post(GET_CORP_AUTH_INFO, "{}", WxCpChatDataCorpAuthInfoResult.class);
  }

  @Override
  public WxCpDocDataAuthInfoResult getDocDataAuthInfo() throws WxErrorException {
    return post(DOCDATA_GET_AUTH_INFO, "{}", WxCpDocDataAuthInfoResult.class);
  }

  @Override
  public WxCpChatDataSyncCallProgramResult syncCallProgram(WxCpChatDataSyncCallProgramRequest request)
      throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    validateProgramCallParams(request.getProgramId(), request.getAbilityId(), request.getRequestData());
    return post(SYNC_CALL_PROGRAM, request.toJson(), WxCpChatDataSyncCallProgramResult.class);
  }

  @Override
  public WxCpChatDataAsyncProgramTaskResult asyncProgramTask(WxCpChatDataAsyncProgramTaskRequest request)
      throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    validateProgramCallParams(request.getProgramId(), request.getAbilityId(), request.getRequestData());
    return post(ASYNC_PROGRAM_TASK, request.toJson(), WxCpChatDataAsyncProgramTaskResult.class);
  }

  @Override
  public WxCpChatDataAsyncProgramResult getAsyncProgramResult(String jobId) throws WxErrorException {
    if (StringUtils.isBlank(jobId)) {
      throw new IllegalArgumentException("jobId 不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("jobid", jobId);
    return post(ASYNC_PROGRAM_RESULT, request.toString(), WxCpChatDataAsyncProgramResult.class);
  }

  @Override
  public WxCpBaseResp openDebugMode(String programId, String debugToken) throws WxErrorException {
    if (StringUtils.isBlank(debugToken)) {
      throw new IllegalArgumentException("debugToken 不能为空");
    }
    JsonObject request = buildProgramIdRequest(programId);
    request.addProperty("debug_token", debugToken);
    return post(OPEN_DEBUG_MODE, request.toString(), WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp closeDebugMode(String programId) throws WxErrorException {
    return post(CLOSE_DEBUG_MODE, buildProgramIdRequest(programId).toString(), WxCpBaseResp.class);
  }

  @Override
  public WxCpChatDataCheckDebugModeResult checkDebugMode(String programId) throws WxErrorException {
    return post(CHECK_DEBUG_MODE, buildProgramIdRequest(programId).toString(),
      WxCpChatDataCheckDebugModeResult.class);
  }

  private static void validateProgramCallParams(String programId, String abilityId, String requestData) {
    if (StringUtils.isBlank(programId)) {
      throw new IllegalArgumentException("programId 不能为空");
    }
    if (StringUtils.isBlank(abilityId)) {
      throw new IllegalArgumentException("abilityId 不能为空");
    }
    if (StringUtils.isBlank(requestData)) {
      throw new IllegalArgumentException("requestData 不能为空");
    }
  }

  @Override
  public WxCpBaseResp setReceiveCallback(String programId) throws WxErrorException {
    return post(SET_RECEIVE_CALLBACK, buildProgramIdRequest(programId).toString(), WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp setHideSensitiveInfoConfig(String userid, WxCpChatDataHideSensitiveInfoConfig config)
      throws WxErrorException {
    if (StringUtils.isBlank(userid)) {
      throw new IllegalArgumentException("userid 不能为空");
    }
    if (config == null) {
      throw new IllegalArgumentException("config 不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("userid", userid);
    request.add("config", WxCpGsonBuilder.create().toJsonTree(config));
    return post(SET_HIDE_SENSITIVEINFO_CONFIG, request.toString(), WxCpBaseResp.class);
  }

  @Override
  public WxCpChatDataHideSensitiveInfoResult getHideSensitiveInfoConfig(String userid) throws WxErrorException {
    if (StringUtils.isBlank(userid)) {
      throw new IllegalArgumentException("userid 不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("userid", userid);
    return post(GET_HIDE_SENSITIVEINFO_CONFIG, request.toString(), WxCpChatDataHideSensitiveInfoResult.class);
  }

  @Override
  public WxCpBaseResp setLogLevel(String programId, int logLevel) throws WxErrorException {
    if (logLevel < 1 || logLevel > 3) {
      throw new IllegalArgumentException("logLevel 须为 1(ERR)、2(INFO) 或 3(DBG)");
    }
    JsonObject request = buildProgramIdRequest(programId);
    request.addProperty("log_level", logLevel);
    return post(SET_LOG_LEVEL, request.toString(), WxCpBaseResp.class);
  }

  @Override
  public WxCpChatDataLogLevelResult getLogLevel(String programId) throws WxErrorException {
    return post(GET_LOG_LEVEL, buildProgramIdRequest(programId).toString(), WxCpChatDataLogLevelResult.class);
  }

  @Override
  public WxCpChatDataUploadMediaResult uploadMedia(String type, File file) throws WxErrorException {
    validateMediaType(type);
    if (file == null || !file.isFile()) {
      throw new IllegalArgumentException("待上传文件不存在或不是常规文件");
    }
    String fileName = file.getName();
    validateMediaFileName(fileName);
    validateMediaSize(file.length());
    byte[] bytes;
    try {
      bytes = Files.readAllBytes(file.toPath());
    } catch (IOException e) {
      throw SensitiveRequestUtils.sanitize(new WxRuntimeException("读取待上传文件失败"));
    }
    return uploadMedia(type, fileName, bytes);
  }

  @Override
  public WxCpChatDataUploadMediaResult uploadMedia(String type, String fileName, byte[] content)
      throws WxErrorException {
    validateMediaType(type);
    validateMediaFileName(fileName);
    if (content == null) {
      throw new IllegalArgumentException("待上传文件内容不能为空");
    }
    validateMediaSize(content.length);
    try {
      String url = this.cpService.getWxCpConfigStorage().getApiUrl(UPLOAD_MEDIA) + "?type=" + type;
      String response = this.cpService.upload(url, CommonUploadParam.fromBytes("media", fileName, content));
      return parseResponse(response, WxCpChatDataUploadMediaResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpChatDataUploadMediaResult uploadMedia(String type, String fileName, InputStream inputStream)
      throws WxErrorException {
    if (inputStream == null) {
      throw new IllegalArgumentException("待上传文件流不能为空");
    }
    byte[] content;
    try (InputStream in = inputStream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      validateMediaType(type);
      validateMediaFileName(fileName);
      byte[] buffer = new byte[STREAM_BUFFER_SIZE];
      int total = 0;
      int read;
      while ((read = in.read(buffer)) != -1) {
        total += read;
        if (total > MAX_MEDIA_BYTES) {
          throw new IllegalArgumentException("上传文件大小须在 6B 至 60MB 之间");
        }
        out.write(buffer, 0, read);
      }
      validateMediaSize(total);
      content = out.toByteArray();
    } catch (IOException e) {
      throw SensitiveRequestUtils.sanitize(new WxRuntimeException("读取上传文件流失败"));
    }
    return uploadMedia(type, fileName, content);
  }

  private static void validateMediaType(String type) {
    if (!MEDIA_TYPE_FILE.equals(type)) {
      throw new IllegalArgumentException("专区临时文件仅支持 type=file");
    }
  }

  private static void validateMediaFileName(String fileName) {
    if (StringUtils.isBlank(fileName) || fileName.contains("/") || fileName.contains("\\")) {
      throw new IllegalArgumentException("文件名不能为空且不能包含路径分隔符");
    }
  }

  private static void validateMediaSize(long size) {
    if (size < MIN_MEDIA_BYTES || size > MAX_MEDIA_BYTES) {
      throw new IllegalArgumentException("上传文件大小须在 6B 至 60MB 之间");
    }
  }

  private static JsonObject buildProgramIdRequest(String programId) {
    if (StringUtils.isBlank(programId)) {
      throw new IllegalArgumentException("programId 不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("program_id", programId);
    return request;
  }

  private static JsonObject buildAuthUserListRequest(String cursor, Integer limit) {
    JsonObject request = new JsonObject();
    if (StringUtils.isNotBlank(cursor)) {
      request.addProperty("cursor", cursor);
    }
    if (limit != null) {
      if (limit < 1 || limit > 1000) {
        throw new IllegalArgumentException("limit 须在 1 到 1000 之间");
      }
      request.addProperty("limit", limit);
    }
    return request;
  }

  private <T extends WxCpBaseResp> T post(String path, String requestJson, Class<T> type) throws WxErrorException {
    try {
      String url = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      String response = this.cpService.post(url, requestJson);
      return parseResponse(response, type);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private <T extends WxCpBaseResp> T parseResponse(String response, Class<T> type) throws WxErrorException {
    WxError error = WxError.fromJson(response, WxType.CP);
    if (error.getErrorCode() != 0) {
      throw new WxErrorException(error);
    }
    return WxCpGsonBuilder.create().fromJson(response, type);
  }
}
