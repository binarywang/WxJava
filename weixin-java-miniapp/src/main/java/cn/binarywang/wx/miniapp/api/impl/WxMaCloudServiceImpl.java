package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaCloudService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.cloud.*;
import cn.binarywang.wx.miniapp.bean.cloud.request.WxCloudSendSmsV2Request;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Cloud.*;

/**
 * 云开发相关接口实现类.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on  2020-01-22
 */
@Slf4j
@RequiredArgsConstructor
public class WxMaCloudServiceImpl implements WxMaCloudService {
  private static final Joiner blankJoiner = Joiner.on("").skipNulls();

  private final WxMaService wxMaService;

  @Override
  public String invokeCloudFunction(String name, String body) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return invokeCloudFunction(cloudEnv, name, body);
  }

  @Override
  public String invokeCloudFunction(String env, String name, String body) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, name)) {
      throw new WxErrorException("云环境 env 和云函数名称 name 不能为空");
    }
    try {
      String url = String.format(INVOKE_CLOUD_FUNCTION_URL,
        SensitiveRequestUtils.encodeQueryValue(env), SensitiveRequestUtils.encodeQueryValue(name));
      final String response = this.wxMaService.post(url, body);
      return GsonParser.parse(response).get("resp_data").getAsString();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public List<String> add(String collection, List<?> list) throws WxErrorException {
    if (StringUtils.isBlank(collection) || list == null) {
      throw new WxErrorException("集合名称和插入数据列表不能为空");
    }
    String jsonData = WxMaGsonBuilder.create().toJson(list);
    String query = blankJoiner.join(
      "db.collection('", collection, "')",
      ".add({data: ", jsonData, "})");

    JsonObject params = new JsonObject();
    params.addProperty("env", this.wxMaService.getWxMaConfig().getCloudEnv());
    params.addProperty("query", query);

    String responseContent = wxMaService.post(DATABASE_ADD_URL, params.toString());
    JsonObject jsonObject = GsonParser.parse(responseContent);
    if (jsonObject.get(WxConsts.ERR_CODE).getAsInt() != 0) {
      throw new WxErrorException(WxError.fromJson(responseContent));
    }
    JsonArray idArray = jsonObject.getAsJsonArray("id_list");
    List<String> idList = new ArrayList<>();
    for (JsonElement id : idArray) {
      idList.add(id.getAsString());
    }
    return idList;
  }

  @Override
  public String add(String collection, Object obj) throws WxErrorException {
    if (StringUtils.isBlank(collection) || obj == null) {
      throw new WxErrorException("集合名称和插入对象不能为空");
    }
    String jsonData = WxMaGsonBuilder.create().toJson(obj);
    String query = blankJoiner.join(
      "db.collection('", collection, "')",
      ".add({data: ", jsonData, "})");

    JsonObject params = new JsonObject();
    params.addProperty("env", this.wxMaService.getWxMaConfig().getCloudEnv());
    params.addProperty("query", query);

    String responseContent = wxMaService.post(DATABASE_ADD_URL, params.toString());
    JsonObject jsonObject = GsonParser.parse(responseContent);
    if (jsonObject.get(WxConsts.ERR_CODE).getAsInt() != 0) {
      throw new WxErrorException(WxError.fromJson(responseContent));
    }
    JsonArray idArray = jsonObject.getAsJsonArray("id_list");
    return idArray.getAsString();
  }

  @Override
  public JsonArray databaseAdd(String query) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return databaseAdd(cloudEnv, query);
  }

  @Override
  public JsonArray databaseAdd(String env, String query) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, query)) {
      throw new WxErrorException("云环境 env 和查询语句 query 不能为空");
    }
    String response = this.wxMaService.post(DATABASE_ADD_URL, ImmutableMap.of("env", env, "query", query));
    return GsonParser.parse(response).get("id_list").getAsJsonArray();
  }

  @Override
  public Integer delete(String collection, String whereJson) throws WxErrorException {
    if (StringUtils.isAnyBlank(collection, whereJson)) {
      throw new WxErrorException("集合名称和删除条件不能为空");
    }
    String query = blankJoiner.join(
      "db.collection('", collection, "')",
      ".where(", whereJson, ").remove()");

    JsonObject params = new JsonObject();
    params.addProperty("env", this.wxMaService.getWxMaConfig().getCloudEnv());
    params.addProperty("query", query);

    String responseContent = wxMaService.post(DATABASE_DELETE_URL, params.toString());
    JsonObject jsonObject = GsonParser.parse(responseContent);
    if (jsonObject.get(WxConsts.ERR_CODE).getAsInt() != 0) {
      throw new WxErrorException(WxError.fromJson(responseContent));
    }
    return jsonObject.get("deleted").getAsInt();
  }

  @Override
  public int databaseDelete(String query) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return databaseDelete(cloudEnv, query);
  }

  @Override
  public int databaseDelete(String env, String query) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, query)) {
      throw new WxErrorException("云环境 env 和删除语句 query 不能为空");
    }
    String response = this.wxMaService.post(DATABASE_DELETE_URL, ImmutableMap.of("env", env, "query", query));
    return GsonParser.parse(response).get("deleted").getAsInt();
  }

  @Override
  public WxCloudDatabaseUpdateResult update(String collection, String whereJson, String updateJson) throws WxErrorException {
    if (StringUtils.isAnyBlank(collection, whereJson, updateJson)) {
      throw new WxErrorException("集合名称、更新条件和更新内容不能为空");
    }
    String query = blankJoiner.join(
      "db.collection('", collection, "')",
      ".where(", whereJson, ").update({data:", updateJson, " })");

    JsonObject params = new JsonObject();
    params.addProperty("env", this.wxMaService.getWxMaConfig().getCloudEnv());
    params.addProperty("query", query);

    String responseContent = wxMaService.post(DATABASE_UPDATE_URL, params.toString());
    return WxGsonBuilder.create().fromJson(responseContent, WxCloudDatabaseUpdateResult.class);
  }

  @Override
  public WxCloudDatabaseUpdateResult databaseUpdate(String query) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return databaseUpdate(cloudEnv, query);
  }

  @Override
  public WxCloudDatabaseUpdateResult databaseUpdate(String env, String query) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, query)) {
      throw new WxErrorException("云环境 env 和更新语句 query 不能为空");
    }
    String response = this.wxMaService.post(DATABASE_UPDATE_URL, ImmutableMap.of("env", env, "query", query));
    return WxGsonBuilder.create().fromJson(response, WxCloudDatabaseUpdateResult.class);
  }

  @Override
  public WxCloudDatabaseQueryResult query(String collection, String whereJson, Map<String, String> orderBy,
                                          Integer skip, Integer limit) throws WxErrorException {
    if (StringUtils.isBlank(collection)) {
      throw new WxErrorException("集合名称不能为空");
    }
    if (StringUtils.isBlank(whereJson)) {
      whereJson = "{}";
    }
    StringBuilder orderBySb = new StringBuilder();
    if (null != orderBy && !orderBy.isEmpty()) {
      for (Map.Entry<String, String> entry : orderBy.entrySet()) {
        orderBySb.append(".orderBy('").append(entry.getKey()).append("', '").append(entry.getValue()).append("')");
      }
    }

    if (null == limit) {
      limit = 100;
    }
    if (null == skip) {
      skip = 0;
    }
    String query = blankJoiner.join(
      "db.collection('", collection, "')",
      ".where(", whereJson, ")", orderBySb.toString(), ".skip(", skip, ").limit(", limit, ").get()");

    JsonObject params = new JsonObject();
    params.addProperty("env", this.wxMaService.getWxMaConfig().getCloudEnv());
    params.addProperty("query", query);

    try {
      String responseContent = wxMaService.post(DATABASE_QUERY_URL, params.toString());
      return WxGsonBuilder.create().fromJson(responseContent, WxCloudDatabaseQueryResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCloudDatabaseQueryResult databaseQuery(String query) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return databaseQuery(cloudEnv, query);
  }

  @Override
  public WxCloudDatabaseQueryResult databaseQuery(String env, String query) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, query)) {
      throw new WxErrorException("云环境 env 和查询语句 query 不能为空");
    }
    try {
      String response = this.wxMaService.post(DATABASE_QUERY_URL, ImmutableMap.of("env", env, "query", query));
      return WxGsonBuilder.create().fromJson(response, WxCloudDatabaseQueryResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public JsonArray databaseAggregate(String query) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return databaseAggregate(cloudEnv, query);
  }

  @Override
  public JsonArray databaseAggregate(String env, String query) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, query)) {
      throw new WxErrorException("云环境 env 和聚合语句 query 不能为空");
    }
    String response = this.wxMaService.post(DATABASE_AGGREGATE_URL, ImmutableMap.of("env", env, "query", query));
    return GsonParser.parse(response).get("data").getAsJsonArray();
  }

  @Override
  public Long count(String collection, String whereJson) throws WxErrorException {
    if (StringUtils.isAnyBlank(collection, whereJson)) {
      throw new WxErrorException("集合名称和统计条件不能为空");
    }
    String query = blankJoiner.join(
      "db.collection('", collection, "')",
      ".where(", whereJson, ").count()");

    JsonObject params = new JsonObject();
    params.addProperty("env", this.wxMaService.getWxMaConfig().getCloudEnv());
    params.addProperty("query", query);

    String responseContent = wxMaService.post(DATABASE_COUNT_URL, params.toString());
    return GsonParser.parse(responseContent).get("count").getAsLong();
  }

  @Override
  public Long databaseCount(String query) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return databaseCount(cloudEnv, query);
  }

  @Override
  public Long databaseCount(String env, String query) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, query)) {
      throw new WxErrorException("云环境 env 和统计语句 query 不能为空");
    }
    String response = this.wxMaService.post(DATABASE_COUNT_URL, ImmutableMap.of("env", env, "query", query));
    return GsonParser.parse(response).get("count").getAsLong();
  }

  @Override
  public void updateIndex(String collectionName, List<WxCloudDatabaseCreateIndexRequest> createIndexes,
                          List<String> dropIndexNames) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    updateIndex(cloudEnv, collectionName, createIndexes, dropIndexNames);
  }

  @Override
  public void updateIndex(String env, String collectionName, List<WxCloudDatabaseCreateIndexRequest> createIndexes,
                          List<String> dropIndexNames) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, collectionName)) {
      throw new WxErrorException("云环境 env 和集合名称 collectionName 不能为空");
    }
    List<Map<String, String>> dropIndexes = Lists.newArrayList();
    if (dropIndexNames != null) {
      for (String index : dropIndexNames) {
        dropIndexes.add(ImmutableMap.of("name", index));
      }
    }

    Map<String, Object> body = new HashMap<>(4);
    body.put("env", env);
    body.put("collection_name", collectionName);
    if (createIndexes != null) {
      body.put("create_indexes", createIndexes);
    }
    body.put("drop_indexes", dropIndexes);
    this.wxMaService.post(UPDATE_INDEX_URL, body);
  }

  @Override
  public Long databaseMigrateImport(String collectionName, String filePath, int fileType,
                                    boolean stopOnError, int conflictMode) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return databaseMigrateImport(cloudEnv, collectionName, filePath, fileType, stopOnError, conflictMode);
  }

  @Override
  public Long databaseMigrateImport(String env, String collectionName, String filePath, int fileType,
                                    boolean stopOnError, int conflictMode) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, collectionName, filePath)) {
      throw new WxErrorException("云环境 env、集合名称和导入文件路径不能为空");
    }
    JsonObject params = new JsonObject();
    params.addProperty("env", env);
    params.addProperty("collection_name", collectionName);
    params.addProperty("file_path", filePath);
    params.addProperty("file_type", fileType);
    params.addProperty("stop_on_error", stopOnError);
    params.addProperty("conflict_mode", conflictMode);

    String response = this.wxMaService.post(DATABASE_MIGRATE_IMPORT_URL, params.toString());
    return GsonParser.parse(response).get("job_id").getAsLong();
  }

  @Override
  public Long databaseMigrateExport(String filePath, int fileType, String query) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return databaseMigrateExport(cloudEnv, filePath, fileType, query);
  }

  @Override
  public Long databaseMigrateExport(String env, String filePath, int fileType, String query) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, filePath, query)) {
      throw new WxErrorException("云环境 env、导出文件路径和导出条件不能为空");
    }
    JsonObject params = new JsonObject();
    params.addProperty("env", env);
    params.addProperty("file_path", filePath);
    params.addProperty("file_type", fileType);
    params.addProperty("query", query);

    String response = this.wxMaService.post(DATABASE_MIGRATE_EXPORT_URL, params.toString());
    return GsonParser.parse(response).get("job_id").getAsLong();
  }

  @Override
  public WxCloudCloudDatabaseMigrateQueryInfoResult databaseMigrateQueryInfo(Long jobId) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return databaseMigrateQueryInfo(cloudEnv, jobId);
  }

  @Override
  public WxCloudCloudDatabaseMigrateQueryInfoResult databaseMigrateQueryInfo(String env, Long jobId) throws WxErrorException {
    if (StringUtils.isBlank(env) || jobId == null) {
      throw new WxErrorException("云环境 env 和迁移任务 jobId 不能为空");
    }
    try {
      String response = this.wxMaService.post(DATABASE_MIGRATE_QUERY_INFO_URL, ImmutableMap.of("env", env, "job_id",
        jobId));
      return WxGsonBuilder.create().fromJson(response, WxCloudCloudDatabaseMigrateQueryInfoResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCloudUploadFileResult uploadFile(String path) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return uploadFile(cloudEnv, path);
  }

  @Override
  public WxCloudUploadFileResult uploadFile(String env, String path) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, path)) {
      throw new WxErrorException("云环境 env 和上传路径 path 不能为空");
    }
    try {
      String response = this.wxMaService.post(UPLOAD_FILE_URL, ImmutableMap.of("env", env, "path", path));
      return WxGsonBuilder.create().fromJson(response, WxCloudUploadFileResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCloudBatchDownloadFileResult batchDownloadFile(String[] fileIds, long[] maxAges) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return batchDownloadFile(cloudEnv, fileIds, maxAges);
  }

  @Override
  public WxCloudBatchDownloadFileResult batchDownloadFile(String env, String[] fileIds, long[] maxAges) throws WxErrorException {
    if (StringUtils.isBlank(env) || fileIds == null || maxAges == null || fileIds.length != maxAges.length) {
      throw new WxErrorException("云环境 env、文件ID列表及有效期列表不能为空且长度一致");
    }
    List<Map<String, Serializable>> fileList = Lists.newArrayList();
    int i = 0;
    for (String fileId : fileIds) {
      fileList.add(ImmutableMap.of("fileid", fileId, "max_age", (Serializable) maxAges[i++]));
    }

    try {
      String response = this.wxMaService.post(BATCH_DOWNLOAD_FILE_URL, ImmutableMap.of("env", env, "file_list", fileList));
      return WxGsonBuilder.create().fromJson(response, WxCloudBatchDownloadFileResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCloudBatchDeleteFileResult batchDeleteFile(String[] fileIds) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return batchDeleteFile(cloudEnv, fileIds);
  }

  @Override
  public WxCloudBatchDeleteFileResult batchDeleteFile(String env, String[] fileIds) throws WxErrorException {
    if (StringUtils.isBlank(env) || fileIds == null) {
      throw new WxErrorException("云环境 env 和待删除文件ID列表不能为空");
    }
    String response = this.wxMaService.post(BATCH_DELETE_FILE_URL, ImmutableMap.of("env", env, "fileid_list", fileIds));
    return WxGsonBuilder.create().fromJson(response, WxCloudBatchDeleteFileResult.class);
  }

  @Override
  public WxCloudGetQcloudTokenResult getQcloudToken(long lifeSpan) throws WxErrorException {
    try {
      String response = this.wxMaService.post(GET_QCLOUD_TOKEN_URL, ImmutableMap.of("lifespan", lifeSpan));
      return WxGsonBuilder.create().fromJson(response, WxCloudGetQcloudTokenResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void databaseCollectionAdd(String collectionName) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    databaseCollectionAdd(cloudEnv, collectionName);
  }

  @Override
  public void databaseCollectionAdd(String env, String collectionName) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, collectionName)) {
      throw new WxErrorException("云环境 env 和集合名称 collectionName 不能为空");
    }
    this.wxMaService.post(DATABASE_COLLECTION_ADD_URL, ImmutableMap.of("env", env, "collection_name", collectionName));
  }

  @Override
  public void databaseCollectionDelete(String collectionName) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    databaseCollectionDelete(cloudEnv, collectionName);
  }

  @Override
  public void databaseCollectionDelete(String env, String collectionName) throws WxErrorException {
    if (StringUtils.isAnyBlank(env, collectionName)) {
      throw new WxErrorException("云环境 env 和集合名称 collectionName 不能为空");
    }
    this.wxMaService.post(DATABASE_COLLECTION_DELETE_URL, ImmutableMap.of("env", env, "collection_name",
      collectionName));
  }

  @Override
  public WxCloudDatabaseCollectionGetResult databaseCollectionGet(Long limit, Long offset) throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return databaseCollectionGet(cloudEnv, limit, offset);
  }

  @Override
  public WxCloudDatabaseCollectionGetResult databaseCollectionGet(String env, Long limit, Long offset) throws WxErrorException {
    if (StringUtils.isBlank(env)) {
      throw new WxErrorException("云环境 env 不能为空");
    }
    Map<String, Object> params = new HashMap<>(2);
    params.put("env", env);
    if (limit != null) {
      params.put("limit", limit);
    }

    if (offset != null) {
      params.put("offset", offset);
    }

    String response = this.wxMaService.post(DATABASE_COLLECTION_GET_URL, params);
    return WxGsonBuilder.create().fromJson(response, WxCloudDatabaseCollectionGetResult.class);
  }

  @Override
  public WxCloudSendSmsV2Result sendSmsV2(WxCloudSendSmsV2Request request) throws WxErrorException {
    // 如果没有指定云环境ID，取默认云环境ID
    if (request.getEnv() == null) {
      String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
      request.setEnv(cloudEnv);
    }
    String response = this.wxMaService.post(SEND_SMS_V2_URL, request);
    return WxGsonBuilder.create().fromJson(response, WxCloudSendSmsV2Result.class);
  }

  @Override
  public WxCloudGetOpenDataResult getOpenData(List<String> cloudIdList, String openid)
      throws WxErrorException {
    String url = GET_OPEN_DATA_URL;
    if (openid != null && !openid.isEmpty()) {
      url = url + "?openid=" + SensitiveRequestUtils.encodeQueryValue(openid);
    }
    Map<String, Object> body = new HashMap<>(2);
    body.put("cloudid_list", cloudIdList);
    return WxMaSensitiveRequest.post(this.wxMaService, url, body, WxCloudGetOpenDataResult.class);
  }

  @Override
  public WxCloudGetVoIPSignResult getVoIPSign(
      String groupId, long timestamp, String nonce, String openid) throws WxErrorException {
    String url = GET_VOIP_SIGN_URL;
    if (openid != null && !openid.isEmpty()) {
      url = url + "?openid=" + SensitiveRequestUtils.encodeQueryValue(openid);
    }
    Map<String, Object> body = new HashMap<>(4);
    body.put("group_id", groupId);
    body.put("timestamp", timestamp);
    body.put("nonce", nonce);
    return WxMaSensitiveRequest.post(this.wxMaService, url, body, WxCloudGetVoIPSignResult.class);
  }

  @Override
  public WxMaBaseResponse addDelayedFunctionTask(String functionName, String data, long delayTime)
      throws WxErrorException {
    String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
    return addDelayedFunctionTask(cloudEnv, functionName, data, delayTime);
  }

  @Override
  public WxMaBaseResponse addDelayedFunctionTask(
      String env, String functionName, String data, long delayTime) throws WxErrorException {
    Map<String, Object> body = new HashMap<>(8);
    body.put("env", env);
    body.put("function_name", functionName);
    body.put("data", data);
    body.put("delay_time", delayTime);
    return WxMaSensitiveRequest.post(
        this.wxMaService, ADD_DELAYED_FUNCTION_TASK_URL, body, WxMaBaseResponse.class);
  }

  @Override
  public WxCloudCreateSendSmsTaskResult createSendSmsTask(WxCloudCreateSendSmsTaskRequest request)
      throws WxErrorException {
    String env = request.getEnv();
    if (env == null) {
      env = this.wxMaService.getWxMaConfig().getCloudEnv();
    }
    Map<String, Object> body = new HashMap<>(4);
    body.put("env", env);
    body.put("file_url", request.getFileUrl());
    body.put("template_id", request.getTemplateId() != null ? request.getTemplateId() : "844110");
    return WxMaSensitiveRequest.post(
        this.wxMaService, CREATE_SEND_SMS_TASK_URL, body, WxCloudCreateSendSmsTaskResult.class);
  }

  @Override
  public WxMaBaseResponse report(WxCloudReportRequest request) throws WxErrorException {
    WxCloudReportRequest payload = request;
    if (request.getEnvId() == null) {
      String cloudEnv = this.wxMaService.getWxMaConfig().getCloudEnv();
      payload =
          new WxCloudReportRequest()
              .setReportAction(request.getReportAction())
              .setEnvId(cloudEnv)
              .setActivityId(request.getActivityId())
              .setTaskId(request.getTaskId())
              .setPhoneCount(request.getPhoneCount())
              .setChannelId(request.getChannelId())
              .setSessionId(request.getSessionId());
    }
    return WxMaSensitiveRequest.post(
        this.wxMaService, CLOUDBASE_REPORT_URL, payload, WxMaBaseResponse.class);
  }

  @Override
  public WxCloudDescribeSmsRecordsResult describeSmsRecords(
      WxCloudDescribeSmsRecordsRequest request) throws WxErrorException {
    WxCloudDescribeSmsRecordsRequest inner = request;
    if (request.getEnvId() == null) {
      inner =
          new WxCloudDescribeSmsRecordsRequest()
              .setEnvId(this.wxMaService.getWxMaConfig().getCloudEnv())
              .setStartDate(request.getStartDate())
              .setEndDate(request.getEndDate())
              .setMobile(request.getMobile())
              .setQueryId(request.getQueryId())
              .setPageNumber(request.getPageNumber())
              .setPageSize(request.getPageSize());
    }
    Map<String, Object> body = new HashMap<>(2);
    body.put("PostData", inner);
    return WxMaSensitiveRequest.post(
            this.wxMaService,
            DESCRIBE_SMS_RECORDS_URL,
            body,
            WxCloudDescribeSmsRecordsResult.class)
        .normalize();
  }

  @Override
  public WxCloudDescribeExtensionUploadInfoResult describeExtensionUploadInfo(
      WxCloudDescribeExtensionUploadInfoRequest request) throws WxErrorException {
    Map<String, Object> body = new HashMap<>(2);
    body.put("PostData", request);
    return WxMaSensitiveRequest.post(
            this.wxMaService,
            DESCRIBE_EXTENSION_UPLOAD_INFO_URL,
            body,
            WxCloudDescribeExtensionUploadInfoResult.class)
        .normalize();
  }

  @Override
  public WxCloudGetStatisticsResult getStatistics(WxCloudGetStatisticsRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        this.wxMaService, GET_STATISTICS_URL, request, WxCloudGetStatisticsResult.class);
  }
}
