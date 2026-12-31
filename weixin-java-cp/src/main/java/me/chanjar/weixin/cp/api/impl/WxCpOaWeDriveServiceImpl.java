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
    if (StringUtils.isBlank(request.getSpaceName())) {
      throw new IllegalArgumentException("spaceName 不能为空");
    }
    return WxCpSpaceCreateData.fromJson(postAndSanitize(SPACE_CREATE, request.toJson()));
  }

  @Override
  public WxCpBaseResp spaceRename(@NonNull WxCpSpaceRenameRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getSpaceId()) || StringUtils.isBlank(request.getSpaceName())) {
      throw new IllegalArgumentException("spaceId 和 spaceName 不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(SPACE_RENAME, request.toJson()));
  }

  @Override
  public WxCpBaseResp spaceDismiss(@NonNull String spaceId) throws WxErrorException {
    if (StringUtils.isBlank(spaceId)) {
      throw new IllegalArgumentException("spaceId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("spaceid", spaceId);
    return WxCpBaseResp.fromJson(postAndSanitize(SPACE_DISMISS, jsonObject.toString()));
  }

  @Override
  public WxCpSpaceInfo spaceInfo(@NonNull String spaceId) throws WxErrorException {
    if (StringUtils.isBlank(spaceId)) {
      throw new IllegalArgumentException("spaceId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("spaceid", spaceId);
    return WxCpSpaceInfo.fromJson(postAndSanitize(SPACE_INFO, jsonObject.toString()));
  }

  @Override
  public WxCpBaseResp spaceAclAdd(@NonNull WxCpSpaceAclAddRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getSpaceId())
      || request.getAuthInfo() == null || request.getAuthInfo().isEmpty()) {
      throw new IllegalArgumentException("spaceId 和 authInfo 不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(SPACE_ACL_ADD, request.toJson()));
  }

  @Override
  public WxCpBaseResp spaceAclDel(@NonNull WxCpSpaceAclDelRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getSpaceId())
      || request.getAuthInfo() == null || request.getAuthInfo().isEmpty()) {
      throw new IllegalArgumentException("spaceId 和 authInfo 不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(SPACE_ACL_DEL, request.toJson()));
  }

  @Override
  public WxCpBaseResp spaceSetting(@NonNull WxCpSpaceSettingRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getSpaceId())) {
      throw new IllegalArgumentException("spaceId 不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(SPACE_SETTING, request.toJson()));
  }

  @Override
  public WxCpSpaceShare spaceShare(@NonNull String spaceId) throws WxErrorException {
    if (StringUtils.isBlank(spaceId)) {
      throw new IllegalArgumentException("spaceId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("spaceid", spaceId);
    return WxCpSpaceShare.fromJson(postAndSanitize(SPACE_SHARE, jsonObject.toString()));
  }

  @Override
  public WxCpFileList fileList(@NonNull WxCpFileListRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getSpaceId()) || StringUtils.isBlank(request.getFatherId())) {
      throw new IllegalArgumentException("spaceId 和 fatherId 不能为空");
    }
    if (request.getLimit() != null && (request.getLimit() < 1 || request.getLimit() > 1000)) {
      throw new IllegalArgumentException("limit 取值范围为 1 ~ 1000");
    }
    return WxCpFileList.fromJson(postAndSanitize(FILE_LIST, request.toJson()));
  }

  @Override
  public WxCpFileUpload fileUpload(@NonNull WxCpFileUploadRequest request) throws WxErrorException {
    boolean hasSpace = StringUtils.isNotBlank(request.getSpaceId()) || StringUtils.isNotBlank(request.getFatherId());
    boolean hasTicket = StringUtils.isNotBlank(request.getSelectedTicket());
    if (hasSpace == hasTicket) {
      throw new IllegalArgumentException("spaceId/fatherId 与 selectedTicket 必须填且仅填其中一组");
    }
    if (hasSpace && (StringUtils.isBlank(request.getSpaceId()) || StringUtils.isBlank(request.getFatherId()))) {
      throw new IllegalArgumentException("使用空间上传时 spaceId 和 fatherId 均不能为空");
    }
    validateFileNameLength(request.getFileName(), "fileName");
    if (StringUtils.isBlank(request.getFileBase64Content())) {
      throw new IllegalArgumentException("fileBase64Content 不能为空");
    }
    return WxCpFileUpload.fromJson(postAndSanitize(FILE_UPLOAD, request.toJson()));
  }

  @Override
  public WxCpFileDownload fileDownload(String fileId, String selectedTicket) throws WxErrorException {
    boolean hasFileId = StringUtils.isNotBlank(fileId);
    boolean hasTicket = StringUtils.isNotBlank(selectedTicket);
    if (hasFileId == hasTicket) {
      throw new IllegalArgumentException("fileId 和 selectedTicket 必须填且仅填其中一组");
    }
    JsonObject jsonObject = new JsonObject();
    if (hasFileId) {
      jsonObject.addProperty("fileid", fileId);
    } else {
      jsonObject.addProperty("selected_ticket", selectedTicket);
    }
    return WxCpFileDownload.fromJson(postAndSanitize(FILE_DOWNLOAD, jsonObject.toString()));
  }

  @Override
  public WxCpFileRename fileRename(@NonNull String fileId, @NonNull String newName) throws WxErrorException {
    if (StringUtils.isBlank(fileId)) {
      throw new IllegalArgumentException("fileId 不能为空");
    }
    validateFileNameLength(newName, "newName");
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("fileid", fileId);
    jsonObject.addProperty("new_name", newName);
    return WxCpFileRename.fromJson(postAndSanitize(FILE_RENAME, jsonObject.toString()));
  }

  @Override
  public WxCpFileCreate fileCreate(@NonNull String spaceId, @NonNull String fatherId,
                                   @NonNull Integer fileType, @NonNull String fileName) throws WxErrorException {
    if (StringUtils.isBlank(spaceId) || StringUtils.isBlank(fatherId)) {
      throw new IllegalArgumentException("spaceId 和 fatherId 不能为空");
    }
    validateFileNameLength(fileName, "fileName");
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("spaceid", spaceId);
    jsonObject.addProperty("fatherid", fatherId);
    jsonObject.addProperty("file_type", fileType);
    jsonObject.addProperty("file_name", fileName);
    return WxCpFileCreate.fromJson(postAndSanitize(FILE_CREATE, jsonObject.toString()));
  }

  @Override
  public WxCpFileMove fileMove(@NonNull WxCpFileMoveRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getFatherId()) || request.getFileId() == null || request.getFileId().length == 0) {
      throw new IllegalArgumentException("fatherId 和 fileId 不能为空");
    }
    return WxCpFileMove.fromJson(postAndSanitize(FILE_MOVE, request.toJson()));
  }

  @Override
  public WxCpBaseResp fileDelete(@NonNull List<String> fileIds) throws WxErrorException {
    if (fileIds.isEmpty()) {
      throw new IllegalArgumentException("fileIds 不能为空");
    }
    WxCpFileDeleteRequest request = new WxCpFileDeleteRequest(fileIds);
    return WxCpBaseResp.fromJson(postAndSanitize(FILE_DELETE, request.toJson()));
  }

  @Override
  public WxCpBaseResp fileAclAdd(@NonNull WxCpFileAclAddRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getFileId())
      || request.getAuthInfo() == null || request.getAuthInfo().isEmpty()) {
      throw new IllegalArgumentException("fileId 和 authInfo 不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(FILE_ACL_ADD, request.toJson()));
  }

  @Override
  public WxCpBaseResp fileAclDel(@NonNull WxCpFileAclDelRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getFileId())
      || request.getAuthInfo() == null || request.getAuthInfo().isEmpty()) {
      throw new IllegalArgumentException("fileId 和 authInfo 不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(FILE_ACL_DEL, request.toJson()));
  }

  @Override
  public WxCpBaseResp fileSetting(@NonNull String fileId, @NonNull Integer authScope, Integer auth) throws WxErrorException {
    if (StringUtils.isBlank(fileId)) {
      throw new IllegalArgumentException("fileId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("fileid", fileId);
    jsonObject.addProperty("auth_scope", authScope);
    if (auth != null) {
      jsonObject.addProperty("auth", auth);
    }
    return WxCpBaseResp.fromJson(postAndSanitize(FILE_SETTING, jsonObject.toString()));
  }

  @Override
  public WxCpFileShare fileShare(@NonNull String fileId) throws WxErrorException {
    if (StringUtils.isBlank(fileId)) {
      throw new IllegalArgumentException("fileId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("fileid", fileId);
    return WxCpFileShare.fromJson(postAndSanitize(FILE_SHARE, jsonObject.toString()));
  }

  @Override
  public WxCpFileInfo fileInfo(@NonNull String fileId) throws WxErrorException {
    if (StringUtils.isBlank(fileId)) {
      throw new IllegalArgumentException("fileId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("fileid", fileId);
    return WxCpFileInfo.fromJson(postAndSanitize(FILE_INFO, jsonObject.toString()));
  }

  private static void validateFileNameLength(String fileName, String fieldName) {
    if (StringUtils.isBlank(fileName)) {
      throw new IllegalArgumentException(fieldName + " 不能为空");
    }
    int weighted = 0;
    for (int i = 0; i < fileName.length(); i++) {
      weighted += (fileName.charAt(i) <= 0x7F) ? 1 : 2;
      if (weighted > 255) {
        throw new IllegalArgumentException(fieldName + " 长度不能超过 255 个字符（英文算1个，汉字算2个）");
      }
    }
  }

  private WxCpWeDriveVipResult changeVipUsers(String path, List<String> userIds) throws WxErrorException {
    if (userIds == null || userIds.isEmpty() || userIds.size() > 100
      || userIds.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("须提供1到100个非空成员ID");
    }
    JsonObject request = new JsonObject();
    request.add("userid_list", WxCpGsonBuilder.create().toJsonTree(userIds));
    return WxCpGsonBuilder.create().fromJson(postAndSanitize(path, request.toString()), WxCpWeDriveVipResult.class);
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
    return WxCpGsonBuilder.create().fromJson(postAndSanitize(WEDRIVE_VIP_LIST, request.toString()), WxCpWeDriveVipPage.class);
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
    return WxCpBaseResp.fromJson(postAndSanitize(FILE_SECURE_SETTING, body.toString()));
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
