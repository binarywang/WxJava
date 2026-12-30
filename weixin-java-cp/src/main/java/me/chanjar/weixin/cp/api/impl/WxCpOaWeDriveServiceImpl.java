package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpOaWeDriveService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.wedrive.*;

import java.util.List;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.*;

/**
 * 企业微信微盘接口实现类.
 *
 * @author Wang_Wong  created on  2022-04-22
 */
@Slf4j
@RequiredArgsConstructor
public class WxCpOaWeDriveServiceImpl implements WxCpOaWeDriveService {
  private final WxCpService cpService;

  @Override
  public WxCpSpaceCreateData spaceCreate(@NonNull WxCpSpaceCreateRequest request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(SPACE_CREATE);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpSpaceCreateData.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp spaceRename(@NonNull WxCpSpaceRenameRequest request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(SPACE_RENAME);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp spaceDismiss(@NonNull String spaceId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(SPACE_DISMISS);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("spaceid", spaceId);
    String responseContent = this.cpService.post(apiUrl, jsonObject.toString());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpSpaceInfo spaceInfo(@NonNull String spaceId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(SPACE_INFO);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("spaceid", spaceId);
    String responseContent = this.cpService.post(apiUrl, jsonObject.toString());
    return WxCpSpaceInfo.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp spaceAclAdd(@NonNull WxCpSpaceAclAddRequest request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(SPACE_ACL_ADD);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp spaceAclDel(@NonNull WxCpSpaceAclDelRequest request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(SPACE_ACL_DEL);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp spaceSetting(@NonNull WxCpSpaceSettingRequest request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(SPACE_SETTING);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpSpaceShare spaceShare(@NonNull String spaceId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(SPACE_SHARE);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("spaceid", spaceId);
    String responseContent = this.cpService.post(apiUrl, jsonObject.toString());
    return WxCpSpaceShare.fromJson(responseContent);
  }

  @Override
  public WxCpFileList fileList(@NonNull WxCpFileListRequest request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_LIST);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpFileList.fromJson(responseContent);
  }

  @Override
  public WxCpFileUpload fileUpload(@NonNull WxCpFileUploadRequest request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_UPLOAD);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpFileUpload.fromJson(responseContent);
  }

  @Override
  public WxCpFileDownload fileDownload(@NonNull String userId, @NonNull String fileId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_DOWNLOAD);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("userid", userId);
    jsonObject.addProperty("fileid", fileId);
    String responseContent = this.cpService.post(apiUrl, jsonObject.toString());
    return WxCpFileDownload.fromJson(responseContent);
  }

  @Override
  public WxCpFileRename fileRename(@NonNull String fileId, @NonNull String newName) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_RENAME);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("fileid", fileId);
    jsonObject.addProperty("new_name", newName);
    String responseContent = this.cpService.post(apiUrl, jsonObject.toString());
    return WxCpFileRename.fromJson(responseContent);
  }

  @Override
  public WxCpFileCreate fileCreate(@NonNull String spaceId, @NonNull String fatherId,
                                   @NonNull Integer fileType, @NonNull String fileName) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_CREATE);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("spaceid", spaceId);
    jsonObject.addProperty("fatherid", fatherId);
    jsonObject.addProperty("file_type", fileType);
    jsonObject.addProperty("file_name", fileName);
    String responseContent = this.cpService.post(apiUrl, jsonObject.toString());
    return WxCpFileCreate.fromJson(responseContent);
  }

  @Override
  public WxCpFileMove fileMove(@NonNull WxCpFileMoveRequest request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_MOVE);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpFileMove.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp fileDelete(@NonNull List<String> fileIds) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_DELETE);
    WxCpFileDeleteRequest request = new WxCpFileDeleteRequest(fileIds);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp fileAclAdd(@NonNull WxCpFileAclAddRequest request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_ACL_ADD);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp fileAclDel(@NonNull WxCpFileAclDelRequest request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_ACL_DEL);
    String responseContent = this.cpService.post(apiUrl, request.toJson());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp fileSetting(@NonNull String fileId, @NonNull Integer authScope, Integer auth) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_SETTING);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("fileid", fileId);
    jsonObject.addProperty("auth_scope", authScope);
    if (auth != null) {
      jsonObject.addProperty("auth", auth);
    }
    String responseContent = this.cpService.post(apiUrl, jsonObject.toString());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpFileShare fileShare(@NonNull String fileId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_SHARE);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("fileid", fileId);
    String responseContent = this.cpService.post(apiUrl, jsonObject.toString());
    return WxCpFileShare.fromJson(responseContent);
  }

  @Override
  public WxCpFileInfo fileInfo(@NonNull String fileId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(FILE_INFO);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("fileid", fileId);
    String responseContent = this.cpService.post(apiUrl, jsonObject.toString());
    return WxCpFileInfo.fromJson(responseContent);
  }

  private WxCpWeDriveVipResult changeVipUsers(String path, List<String> userIds) throws WxErrorException {
    if (userIds == null || userIds.isEmpty() || userIds.size() > 100
      || userIds.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("须提供1到100个非空成员ID");
    }
    JsonObject request = new JsonObject();
    request.add("userid_list", WxCpGsonBuilder.create().toJsonTree(userIds));
    String url = cpService.getWxCpConfigStorage().getApiUrl(path);
    return WxCpGsonBuilder.create().fromJson(cpService.post(url, request.toString()), WxCpWeDriveVipResult.class);
  }

  @Override
  public WxCpWeDriveVipResult batchAddVipUsers(List<String> userIds) throws WxErrorException {
    return changeVipUsers(WEDRIVE_VIP_BATCH_ADD, userIds);
  }

  @Override
  public WxCpWeDriveVipResult batchDeleteVipUsers(List<String> userIds) throws WxErrorException {
    return changeVipUsers(WEDRIVE_VIP_BATCH_DEL, userIds);
  }

  @Override
  public WxCpWeDriveVipPage listVipUsers(String cursor, Integer limit) throws WxErrorException {
    JsonObject request = new JsonObject();
    if (cursor != null) {
      request.addProperty("cursor", cursor);
    }
    if (limit != null) {
      if (limit < 1 || limit > 200) {
        throw new IllegalArgumentException("每页账号数量应为1到200");
      }
      request.addProperty("limit", limit);
    }
    String url = cpService.getWxCpConfigStorage().getApiUrl(WEDRIVE_VIP_LIST);
    return WxCpGsonBuilder.create().fromJson(cpService.post(url, request.toString()), WxCpWeDriveVipPage.class);
  }

  @Override
  public WxCpBaseResp fileSecureSetting(
    String fileId, String text, Integer marginType, Boolean showVisitorName, Boolean showText)
    throws WxErrorException {
    if (StringUtils.isBlank(fileId)) {
      throw new IllegalArgumentException("文件ID不能为空");
    }
    if (marginType != null && marginType != 1 && marginType != 2) {
      throw new IllegalArgumentException("水印密度只能为1或2");
    }
    JsonObject watermark = new JsonObject();
    if (text != null) {
      watermark.addProperty("text", text);
    }
    if (marginType != null) {
      watermark.addProperty("margin_type", marginType);
    }
    if (showVisitorName != null) {
      watermark.addProperty("show_visitor_name", showVisitorName);
    }
    if (showText != null) {
      watermark.addProperty("show_text", showText);
    }
    if (watermark.size() == 0) {
      throw new IllegalArgumentException("请至少指定一项水印设置");
    }
    JsonObject body = new JsonObject();
    body.addProperty("fileid", fileId);
    body.add("watermark", watermark);
    String url = cpService.getWxCpConfigStorage().getApiUrl(FILE_SECURE_SETTING);
    return WxCpBaseResp.fromJson(cpService.post(url, body.toString()));
  }

  @Override
  public WxCpWeDriveNewSpaceInfoResult newSpaceInfo(String spaceId) throws WxErrorException {
    if (StringUtils.isBlank(spaceId)) {
      throw new IllegalArgumentException("spaceId 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("spaceid", spaceId);
    return WxCpWeDriveNewSpaceInfoResult.fromJson(postAndSanitize(NEW_SPACE_INFO, body.toString()));
  }

  @Override
  public WxCpWeDriveFilePermissionResult getFilePermission(String fileId) throws WxErrorException {
    if (StringUtils.isBlank(fileId)) {
      throw new IllegalArgumentException("fileId 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("fileid", fileId);
    return WxCpWeDriveFilePermissionResult.fromJson(postAndSanitize(GET_FILE_PERMISSION, body.toString()));
  }

  @Override
  public WxCpWeDriveProInfoResult getProInfo() throws WxErrorException {
    return WxCpWeDriveProInfoResult.fromJson(postAndSanitize(MNG_PRO_INFO, "{}"));
  }

  @Override
  public WxCpWeDriveCapacityResult getCapacity() throws WxErrorException {
    return WxCpWeDriveCapacityResult.fromJson(postAndSanitize(MNG_CAPACITY, "{}"));
  }

  @Override
  public WxCpWeDriveFileUploadInitResult fileUploadInit(@NonNull WxCpWeDriveFileUploadInitRequest request)
    throws WxErrorException {
    boolean hasSpace = StringUtils.isNotBlank(request.getSpaceId()) || StringUtils.isNotBlank(request.getFatherId());
    boolean hasTicket = StringUtils.isNotBlank(request.getSelectedTicket());
    if (!hasSpace && !hasTicket) {
      throw new IllegalArgumentException("spaceId/fatherId 与 selectedTicket 不能同时为空");
    }
    if (StringUtils.isBlank(request.getFileName())) {
      throw new IllegalArgumentException("fileName 不能为空");
    }
    if (request.getFileName().contains("/") || request.getFileName().length() > 255) {
      throw new IllegalArgumentException("fileName 不能包含 '/' 且长度不能超过 255");
    }
    if (request.getSize() == null || request.getSize() <= 0 || request.getSize() > 20L * 1024 * 1024 * 1024) {
      throw new IllegalArgumentException("size 必须在 1 字节到 20GB 之间");
    }
    if (request.getBlockSha() == null || request.getBlockSha().isEmpty()) {
      throw new IllegalArgumentException("blockSha 不能为空");
    }
    for (int i = 0; i < request.getBlockSha().size(); i++) {
      if (StringUtils.isBlank(request.getBlockSha().get(i))) {
        throw new IllegalArgumentException("blockSha[" + i + "] 不能为空");
      }
    }
    return WxCpWeDriveFileUploadInitResult.fromJson(postAndSanitize(FILE_UPLOAD_INIT, request.toJson()));
  }

  @Override
  public WxCpBaseResp fileUploadPart(@NonNull WxCpWeDriveFileUploadPartRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getUploadKey())) {
      throw new IllegalArgumentException("uploadKey 不能为空");
    }
    if (request.getIndex() == null || request.getIndex() < 1) {
      throw new IllegalArgumentException("index 必须大于等于 1");
    }
    if (StringUtils.isBlank(request.getFileBase64Content())) {
      throw new IllegalArgumentException("fileBase64Content 不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(FILE_UPLOAD_PART, request.toJson()));
  }

  @Override
  public WxCpWeDriveFileUploadFinishResult fileUploadFinish(String uploadKey) throws WxErrorException {
    if (StringUtils.isBlank(uploadKey)) {
      throw new IllegalArgumentException("uploadKey 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("upload_key", uploadKey);
    return WxCpWeDriveFileUploadFinishResult.fromJson(postAndSanitize(FILE_UPLOAD_FINISH, body.toString()));
  }

  private String postAndSanitize(String path, String requestJson) throws WxErrorException {
    try {
      String url = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      return this.cpService.post(url, requestJson);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
