package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbDbService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbAclResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbAggregateResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbCollectionRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbCollectionResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbExportRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbImportRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbIndexRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbMigrationJobResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbMigrationStateResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbModifyAclRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbRecordRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDbRecordResult;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 微信开放平台第三方平台批量代云开发数据库管理接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@AllArgsConstructor
public class WxOpenComponentTcbDbServiceImpl implements WxOpenComponentTcbDbService {
  private static final Set<String> VALID_RECORD_ACTIONS = Collections.unmodifiableSet(
    new HashSet<String>(Arrays.asList("insert", "delete", "update", "query")));
  private static final Set<String> VALID_INDEX_ACTIONS = Collections.unmodifiableSet(
    new HashSet<String>(Arrays.asList("create", "delete")));
  private static final Set<String> VALID_INDEX_DIRECTIONS = Collections.unmodifiableSet(
    new HashSet<String>(Arrays.asList("1", "-1", "2dsphere")));
  private static final Set<String> VALID_COLLECTION_ACTIONS = Collections.unmodifiableSet(
    new HashSet<String>(Arrays.asList("get", "add", "del")));

  private final WxOpenComponentService wxOpenComponentService;

  @Override
  public WxOpenTcbDbMigrationJobResult dbImport(WxOpenTcbDbImportRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnv())
      || StringUtils.isBlank(request.getCollectionName())
      || StringUtils.isBlank(request.getFilePath())
      || request.getFileType() == null
      || request.getStopOnError() == null
      || request.getConflictMode() == null) {
      throw new IllegalArgumentException("请提供完整的数据库导入参数");
    }
    String response = postWithAccessTokenKey(API_DB_IMPORT, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbDbMigrationJobResult.class);
  }

  @Override
  public WxOpenTcbDbMigrationJobResult dbExport(String env, String filePath, Integer fileType, String query)
    throws WxErrorException {
    return dbExport(WxOpenTcbDbExportRequest.builder()
      .env(env)
      .filePath(filePath)
      .fileType(fileType)
      .query(query)
      .build());
  }

  @Override
  public WxOpenTcbDbMigrationJobResult dbExport(WxOpenTcbDbExportRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnv())
      || StringUtils.isBlank(request.getFilePath())
      || request.getFileType() == null
      || StringUtils.isBlank(request.getQuery())) {
      throw new IllegalArgumentException("请提供完整的数据库导出参数");
    }
    String response = postSensitiveWithAccessTokenKey(API_DB_EXPORT, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbDbMigrationJobResult.class);
  }

  @Override
  public WxOpenTcbDbMigrationStateResult getDbMigrationState(String env, Long jobId) throws WxErrorException {
    if (StringUtils.isBlank(env) || jobId == null) {
      throw new IllegalArgumentException("请提供有效的环境 ID 和迁移任务 ID");
    }
    JsonObject params = new JsonObject();
    params.addProperty("env", env);
    params.addProperty("job_id", jobId);
    String response = postSensitiveWithAccessTokenKey(API_DB_MIGRATION_STATE, params.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbDbMigrationStateResult.class);
  }

  @Override
  public WxOpenTcbDbAggregateResult dbAggregate(String env, String query) throws WxErrorException {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(query)) {
      throw new IllegalArgumentException("请提供有效的环境 ID 和聚合查询语句");
    }
    JsonObject params = new JsonObject();
    params.addProperty("env", env);
    params.addProperty("query", query);
    String response = postSensitiveWithAccessTokenKey(API_DB_AGGREGATE, params.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbDbAggregateResult.class);
  }

  @Override
  public WxOpenTcbDbAclResult getDbAcl(String env, String collectionName) throws WxErrorException {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(collectionName)) {
      throw new IllegalArgumentException("请提供有效的环境 ID 和集合名称");
    }
    JsonObject params = new JsonObject();
    params.addProperty("env", env);
    params.addProperty("collection_name", collectionName);
    String response = postSensitiveWithAccessTokenKey(API_DB_GET_ACL, params.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbDbAclResult.class);
  }

  @Override
  public WxOpenResult modifyDbAcl(String env, String collectionName, String aclTag, String rule)
    throws WxErrorException {
    return modifyDbAcl(WxOpenTcbDbModifyAclRequest.builder()
      .env(env)
      .collectionName(collectionName)
      .aclTag(aclTag)
      .rule(rule)
      .build());
  }

  @Override
  public WxOpenResult modifyDbAcl(WxOpenTcbDbModifyAclRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnv())
      || StringUtils.isBlank(request.getCollectionName())
      || StringUtils.isBlank(request.getAclTag())
      || request.getRule() == null) {
      throw new IllegalArgumentException("请提供有效的环境 ID、集合名称、权限标签和规则");
    }
    String response = postSensitiveWithAccessTokenKey(API_DB_MODIFY_ACL, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenTcbDbRecordResult manageDbRecord(String action, String env, String query) throws WxErrorException {
    return manageDbRecord(WxOpenTcbDbRecordRequest.builder()
      .action(action)
      .env(env)
      .query(query)
      .build());
  }

  @Override
  public WxOpenTcbDbRecordResult manageDbRecord(WxOpenTcbDbRecordRequest request) throws WxErrorException {
    if (request == null || !VALID_RECORD_ACTIONS.contains(request.getAction())
      || StringUtils.isBlank(request.getEnv())
      || StringUtils.isBlank(request.getQuery())) {
      throw new IllegalArgumentException("请提供有效的记录操作类型(insert/delete/update/query)、环境 ID 和操作语句");
    }
    String response = postSensitiveWithAccessTokenKey(API_DB_RECORD, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbDbRecordResult.class);
  }

  @Override
  public WxOpenResult manageDbIndex(String action, String env, String collectionName,
                                    List<WxOpenTcbDbIndexRequest.IndexItem> indexes) throws WxErrorException {
    return manageDbIndex(WxOpenTcbDbIndexRequest.builder()
      .action(action)
      .env(env)
      .collectionName(collectionName)
      .indexes(indexes)
      .build());
  }

  @Override
  public WxOpenResult manageDbIndex(WxOpenTcbDbIndexRequest request) throws WxErrorException {
    if (request == null || !VALID_INDEX_ACTIONS.contains(request.getAction())
      || StringUtils.isBlank(request.getEnv())
      || StringUtils.isBlank(request.getCollectionName())
      || request.getIndexes() == null || request.getIndexes().isEmpty()) {
      throw new IllegalArgumentException("请提供有效的索引操作类型(create/delete)、环境 ID、集合名称及索引列表");
    }
    boolean isCreate = "create".equals(request.getAction());
    for (WxOpenTcbDbIndexRequest.IndexItem item : request.getIndexes()) {
      if (item == null || StringUtils.isBlank(item.getName())) {
        throw new IllegalArgumentException("每个索引项均须包含有效的索引名称");
      }
      if (isCreate) {
        if (item.getKeys() == null || item.getKeys().isEmpty()) {
          throw new IllegalArgumentException("创建索引时每个索引项均须包含非空 keys 列表");
        }
        for (WxOpenTcbDbIndexRequest.KeyItem key : item.getKeys()) {
          if (key == null || StringUtils.isBlank(key.getName())
            || !VALID_INDEX_DIRECTIONS.contains(key.getDirection())) {
            throw new IllegalArgumentException("索引字段须包含有效字段名和排序方向(1/-1/2dsphere)");
          }
        }
      }
    }
    String response = postWithAccessTokenKey(API_DB_INDEX, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenTcbDbCollectionResult getDbCollections(String env, Integer offset, Integer limit)
    throws WxErrorException {
    return manageDbCollection(WxOpenTcbDbCollectionRequest.builder()
      .action("get")
      .env(env)
      .offset(offset)
      .limit(limit)
      .build());
  }

  @Override
  public WxOpenTcbDbCollectionResult manageDbCollection(String action, String env, String collectionName)
    throws WxErrorException {
    return manageDbCollection(WxOpenTcbDbCollectionRequest.builder()
      .action(action)
      .env(env)
      .collectionName(collectionName)
      .build());
  }

  @Override
  public WxOpenTcbDbCollectionResult manageDbCollection(WxOpenTcbDbCollectionRequest request)
    throws WxErrorException {
    if (request == null || !VALID_COLLECTION_ACTIONS.contains(request.getAction())
      || StringUtils.isBlank(request.getEnv())) {
      throw new IllegalArgumentException("请提供有效的集合操作类型(get/add/del)和环境 ID");
    }
    if (("add".equals(request.getAction()) || "del".equals(request.getAction()))
      && StringUtils.isBlank(request.getCollectionName())) {
      throw new IllegalArgumentException("新增或删除集合时须提供有效的集合名称");
    }
    String response = postWithAccessTokenKey(API_DB_COLLECTION, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbDbCollectionResult.class);
  }

  protected String postSensitiveWithAccessTokenKey(String url, String postData) throws WxErrorException {
    try {
      return postWithAccessTokenKey(url, postData);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  protected String postWithAccessTokenKey(String url, String postData) throws WxErrorException {
    return wxOpenComponentService.post(url, postData, "access_token");
  }
}
