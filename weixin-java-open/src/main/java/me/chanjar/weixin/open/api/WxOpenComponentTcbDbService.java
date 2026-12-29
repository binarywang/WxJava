package me.chanjar.weixin.open.api;

import me.chanjar.weixin.common.error.WxErrorException;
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

import java.util.List;

/**
 * 微信开放平台第三方平台批量代云开发数据库管理接口（使用 {@code component_access_token} 调用）.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxOpenComponentTcbDbService {

  /**
   * 数据库导入接口地址.
   */
  String API_DB_IMPORT = "https://api.weixin.qq.com/componenttcb/dbimport";

  /**
   * 数据库导出接口地址.
   */
  String API_DB_EXPORT = "https://api.weixin.qq.com/componenttcb/dbexport";

  /**
   * 数据库状态查询接口地址.
   */
  String API_DB_MIGRATION_STATE = "https://api.weixin.qq.com/componenttcb/dbmigrationstate";

  /**
   * 数据库聚合接口地址.
   */
  String API_DB_AGGREGATE = "https://api.weixin.qq.com/componenttcb/dbaggregate";

  /**
   * 获取数据库操作权限接口地址.
   */
  String API_DB_GET_ACL = "https://api.weixin.qq.com/componenttcb/dbgetacl";

  /**
   * 修改数据库操作权限接口地址.
   */
  String API_DB_MODIFY_ACL = "https://api.weixin.qq.com/componenttcb/dbmodifyacl";

  /**
   * 数据库记录管理接口地址.
   */
  String API_DB_RECORD = "https://api.weixin.qq.com/componenttcb/dbrecord";

  /**
   * 数据库索引管理接口地址.
   */
  String API_DB_INDEX = "https://api.weixin.qq.com/componenttcb/dbindex";

  /**
   * 数据库集合管理接口地址.
   */
  String API_DB_COLLECTION = "https://api.weixin.qq.com/componenttcb/dbcollection";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_dbimport.html">数据库导入</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 数据库导入请求参数（所有字段必填）
   * @return 包含 {@code job_id} 的任务结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbMigrationJobResult dbImport(WxOpenTcbDbImportRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_dbexport.html">数据库导出</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若包含查询条件等敏感信息，异常将进行脱敏。</p>
   *
   * @param env      云环境 ID
   * @param filePath 导出文件路径
   * @param fileType 导出文件类型：1 表示 JSON，2 表示 CSV
   * @param query    导出条件语句
   * @return 包含 {@code job_id} 的任务结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbMigrationJobResult dbExport(String env, String filePath, Integer fileType, String query)
    throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_dbexport.html">数据库导出</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若包含查询条件等敏感信息，异常将进行脱敏。</p>
   *
   * @param request 数据库导出请求参数（所有字段必填）
   * @return 包含 {@code job_id} 的任务结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbMigrationJobResult dbExport(WxOpenTcbDbExportRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_getmigrationstate.html">数据库状态查询</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env   环境 ID
   * @param jobId 迁移任务 ID
   * @return 迁移状态及导出文件下载链接
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbMigrationStateResult getDbMigrationState(String env, Long jobId) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_dbaggregate.html">数据库聚合</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若包含敏感查询或记录数据，失败异常将进行脱敏。</p>
   *
   * @param env   云环境 ID
   * @param query 数据库聚合操作语句
   * @return 聚合结果记录列表
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbAggregateResult dbAggregate(String env, String query) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_getpermission.html">获取数据库操作权限</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若包含权限规则等敏感内容，失败异常将进行脱敏。</p>
   *
   * @param env            环境 ID
   * @param collectionName 集合名称
   * @return 权限标签与自定义规则
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbAclResult getDbAcl(String env, String collectionName) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_setpermission.html">修改数据库操作权限</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若包含权限规则等敏感内容，失败异常将进行脱敏。</p>
   *
   * @param env            环境 ID
   * @param collectionName 集合名称
   * @param aclTag         权限标签（READONLY、PRIVATE、ADMINWRITE、ADMINONLY、CUSTOM）
   * @param rule           自定义权限规则
   * @return 微信操作结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult modifyDbAcl(String env, String collectionName, String aclTag, String rule) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_setpermission.html">修改数据库操作权限</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若包含权限规则等敏感内容，失败异常将进行脱敏。</p>
   *
   * @param request 修改数据库操作权限请求参数（所有字段必填）
   * @return 微信操作结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult modifyDbAcl(WxOpenTcbDbModifyAclRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_dbrecordmanage.html">数据库记录管理</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}），
   * 支持插入、删除、更新与查询记录；失败异常将进行脱敏以免泄露查询语句或记录内容。</p>
   *
   * @param action 操作类型（insert、delete、update、query）
   * @param env    环境 ID
   * @param query  数据库操作语句
   * @return 操作结果（按 action 返回相应字段）
   * @throws IllegalArgumentException 参数缺失或 action 非法时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbRecordResult manageDbRecord(String action, String env, String query) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_dbrecordmanage.html">数据库记录管理</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}），
   * 失败异常将进行脱敏以免泄露查询语句或记录内容。</p>
   *
   * @param request 数据库记录管理请求参数（{@code action}、{@code env}、{@code query} 必填）
   * @return 操作结果（按 action 返回相应字段）
   * @throws IllegalArgumentException 参数缺失或 action 非法时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbRecordResult manageDbRecord(WxOpenTcbDbRecordRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_dbindexmanage.html">数据库索引管理</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param action         操作类型（create 或 delete）
   * @param env            环境 ID
   * @param collectionName 集合名称
   * @param indexes        索引信息列表
   * @return 微信操作结果
   * @throws IllegalArgumentException 参数缺失或校验失败时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult manageDbIndex(String action, String env, String collectionName,
                             List<WxOpenTcbDbIndexRequest.IndexItem> indexes) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/db-mgnt/api_dbindexmanage.html">数据库索引管理</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 数据库索引管理请求参数
   * @return 微信操作结果
   * @throws IllegalArgumentException 参数缺失或校验失败时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult manageDbIndex(WxOpenTcbDbIndexRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/db-management/api_dbcollectionmanage.html">数据库集合管理</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env    环境 ID
   * @param offset 数据偏移量（可选）
   * @param limit  返回数据长度（可选）
   * @return 集合列表与总数
   * @throws IllegalArgumentException 参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbCollectionResult getDbCollections(String env, Integer offset, Integer limit) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/db-management/api_dbcollectionmanage.html">数据库集合管理</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param action         操作类型（get、add、del）
   * @param env            环境 ID
   * @param collectionName 集合名称（add/del 时必填）
   * @return 集合管理结果
   * @throws IllegalArgumentException 参数缺失或校验失败时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbCollectionResult manageDbCollection(String action, String env, String collectionName)
    throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/db-management/api_dbcollectionmanage.html">数据库集合管理</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 数据库集合管理请求参数
   * @return 集合管理结果
   * @throws IllegalArgumentException 参数缺失或校验失败时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDbCollectionResult manageDbCollection(WxOpenTcbDbCollectionRequest request) throws WxErrorException;
}
