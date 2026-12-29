package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.open.api.WxOpenComponentTcbDbService;
import me.chanjar.weixin.open.api.WxOpenService;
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
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台第三方平台批量代云开发数据库管理接口单元测试.
 */
public class WxOpenComponentTcbDbServiceImplTest {
  private static final String TOKEN_PARAM = "?access_token=component-token";

  private WxOpenComponentTcbDbService createDbService(WxOpenService openService) {
    WxOpenInMemoryConfigStorage storage = new WxOpenInMemoryConfigStorage();
    storage.updateComponentAccessToken("component-token", 7200);
    when(openService.getWxOpenConfigStorage()).thenReturn(storage);
    return new WxOpenComponentServiceImpl(openService).getTcbService().getDbService();
  }

  @Test
  public void testDbImport() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbDbService dbService = createDbService(openService);

    String url = WxOpenComponentTcbDbService.API_DB_IMPORT + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"qbasetest-a5c40e\",\"collection_name\":\"test1\","
      + "\"file_path\":\"test_import\",\"file_type\":1,\"stop_on_error\":false,\"conflict_mode\":2}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"job_id\":123456}");

    WxOpenTcbDbMigrationJobResult result = dbService.dbImport(WxOpenTcbDbImportRequest.builder()
      .env("qbasetest-a5c40e")
      .collectionName("test1")
      .filePath("test_import")
      .fileType(1)
      .stopOnError(false)
      .conflictMode(2)
      .build());

    assertTrue(result.isSuccess());
    assertEquals(result.getJobId(), Long.valueOf(123456L));
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testDbImportRejectsMissingParams() throws Exception {
    createDbService(mock(WxOpenService.class)).dbImport(WxOpenTcbDbImportRequest.builder()
      .env("env-1")
      .collectionName("test1")
      .build());
  }

  @Test
  public void testDbExportAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbDbService dbService = createDbService(openService);

    String url = WxOpenComponentTcbDbService.API_DB_EXPORT + TOKEN_PARAM;
    String query = "db.collection('users').where({secret:'s3cr3t'}).get()";
    String expectedBody = "{\"env\":\"test2-4a89da\",\"file_path\":\"test_export\","
      + "\"file_type\":1,\"query\":\"db.collection('users').where({secret:'s3cr3t'}).get()\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"job_id\":100074947}")
      .thenThrow(new WxErrorException(new WxError(40097, "invalid query " + query)));

    WxOpenTcbDbExportRequest request = WxOpenTcbDbExportRequest.builder()
      .env("test2-4a89da")
      .filePath("test_export")
      .fileType(1)
      .query(query)
      .build();
    assertFalse(request.toString().contains("s3cr3t"));

    WxOpenTcbDbMigrationJobResult result = dbService.dbExport(request);
    assertTrue(result.isSuccess());
    assertEquals(result.getJobId(), Long.valueOf(100074947L));

    try {
      dbService.dbExport("test2-4a89da", "test_export", 1, query);
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("s3cr3t"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testDbExportRejectsMissingQuery() throws Exception {
    createDbService(mock(WxOpenService.class)).dbExport("env-1", "test_export", 1, " ");
  }

  @Test
  public void testGetDbMigrationStateAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbDbService dbService = createDbService(openService);

    String url = WxOpenComponentTcbDbService.API_DB_MIGRATION_STATE + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"test2-4a89da\",\"job_id\":100071736}";
    String secretUrl = "https://tcb.cos.example.com/export.json?sign=secret-download-token";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"status\":\"success\",\"record_success\":3,"
        + "\"record_fail\":0,\"error_msg\":\"导出完成.\",\"file_url\":\"" + secretUrl + "\"}")
      .thenThrow(new WxErrorException(new WxError(40097, "failed " + secretUrl)));

    WxOpenTcbDbMigrationStateResult result = dbService.getDbMigrationState("test2-4a89da", 100071736L);
    assertTrue(result.isSuccess());
    assertEquals(result.getStatus(), "success");
    assertEquals(result.getRecordSuccess(), Long.valueOf(3L));
    assertEquals(result.getRecordFail(), Long.valueOf(0L));
    assertEquals(result.getErrorMsg(), "导出完成.");
    assertEquals(result.getFileUrl(), secretUrl);
    assertFalse(result.toString().contains("secret-download-token"));

    try {
      dbService.getDbMigrationState("test2-4a89da", 100071736L);
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("secret-download-token"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetDbMigrationStateRejectsNullJobId() throws Exception {
    createDbService(mock(WxOpenService.class)).getDbMigrationState("env-1", null);
  }

  @Test
  public void testDbAggregateAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbDbService dbService = createDbService(openService);

    String url = WxOpenComponentTcbDbService.API_DB_AGGREGATE + TOKEN_PARAM;
    String query = "db.collection(\"test_collection\").aggregate().match({tags:\"cloud\"}).limit(10).end()";
    String expectedBody = "{\"env\":\"test2-4a89da\","
      + "\"query\":\"db.collection(\\\"test_collection\\\").aggregate().match({tags:\\\"cloud\\\"}).limit(10).end()\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"data\":[\"{\\\"_id\\\":\\\"1\\\",\\\"phone\\\":\\\"13800000000\\\"}\"]}")
      .thenThrow(new WxErrorException(new WxError(40097, "bad aggregate 13800000000")));

    WxOpenTcbDbAggregateResult result = dbService.dbAggregate("test2-4a89da", query);
    assertTrue(result.isSuccess());
    assertEquals(result.getData().size(), 1);
    assertTrue(result.getData().get(0).contains("13800000000"));
    assertFalse(result.toString().contains("13800000000"));
    assertTrue(result.toString().contains("dataSize=1"));

    try {
      dbService.dbAggregate("test2-4a89da", query);
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("13800000000"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testDbAggregateRejectsBlankQuery() throws Exception {
    createDbService(mock(WxOpenService.class)).dbAggregate("env-1", " ");
  }

  @Test
  public void testGetDbAclAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbDbService dbService = createDbService(openService);

    String url = WxOpenComponentTcbDbService.API_DB_GET_ACL + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"myttest-8gu57so0bd9f9e8a\",\"collection_name\":\"test\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"acl_tag\":\"CUSTOM\","
        + "\"rule\":\"{\\\"read\\\":true,\\\"write\\\":\\\"doc._openid == auth.openid\\\"}\"}")
      .thenThrow(new WxErrorException(new WxError(40097, "rule error doc._openid == auth.openid")));

    WxOpenTcbDbAclResult result = dbService.getDbAcl("myttest-8gu57so0bd9f9e8a", "test");
    assertTrue(result.isSuccess());
    assertEquals(result.getAclTag(), "CUSTOM");
    assertTrue(result.getRule().contains("doc._openid == auth.openid"));
    assertFalse(result.toString().contains("doc._openid"));

    try {
      dbService.getDbAcl("myttest-8gu57so0bd9f9e8a", "test");
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("doc._openid"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetDbAclRejectsBlankCollection() throws Exception {
    createDbService(mock(WxOpenService.class)).getDbAcl("env-1", "");
  }

  @Test
  public void testModifyDbAclAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbDbService dbService = createDbService(openService);

    String url = WxOpenComponentTcbDbService.API_DB_MODIFY_ACL + TOKEN_PARAM;
    String rule = "{\"read\":true,\"write\":\"doc._openid == auth.openid\"}";
    String expectedBody = "{\"env\":\"myttest-8gu57so0bd9f9e8a\",\"collection_name\":\"test\","
      + "\"acl_tag\":\"CUSTOM\",\"rule\":\"{\\\"read\\\":true,\\\"write\\\":\\\"doc._openid == auth.openid\\\"}\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .thenThrow(new WxErrorException(new WxError(40097, "invalid rule doc._openid == auth.openid")));

    WxOpenTcbDbModifyAclRequest request = WxOpenTcbDbModifyAclRequest.builder()
      .env("myttest-8gu57so0bd9f9e8a")
      .collectionName("test")
      .aclTag("CUSTOM")
      .rule(rule)
      .build();
    assertFalse(request.toString().contains("doc._openid"));

    WxOpenResult result = dbService.modifyDbAcl(request);
    assertTrue(result.isSuccess());

    try {
      dbService.modifyDbAcl("myttest-8gu57so0bd9f9e8a", "test", "CUSTOM", rule);
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("doc._openid"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testModifyDbAclRejectsNullRule() throws Exception {
    createDbService(mock(WxOpenService.class)).modifyDbAcl("env-1", "test", "CUSTOM", null);
  }

  @Test
  public void testManageDbRecordAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbDbService dbService = createDbService(openService);

    String url = WxOpenComponentTcbDbService.API_DB_RECORD + TOKEN_PARAM;
    String query = "db.collection(\"geo\").where({token:\"secret-rec\"}).get()";
    String expectedBody = "{\"action\":\"query\",\"env\":\"test2-4a89da\","
      + "\"query\":\"db.collection(\\\"geo\\\").where({token:\\\"secret-rec\\\"}).get()\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"pager\":{\"offset\":1,\"limit\":10,\"total\":2},"
        + "\"data\":[\"{\\\"_id\\\":\\\"id-1\\\",\\\"token\\\":\\\"secret-rec\\\"}\"]}")
      .thenThrow(new WxErrorException(new WxError(40097, "record error secret-rec")));

    WxOpenTcbDbRecordRequest request = WxOpenTcbDbRecordRequest.builder()
      .action("query")
      .env("test2-4a89da")
      .query(query)
      .build();
    assertFalse(request.toString().contains("secret-rec"));

    WxOpenTcbDbRecordResult result = dbService.manageDbRecord(request);
    assertTrue(result.isSuccess());
    assertEquals(result.getPager().getOffset(), Long.valueOf(1L));
    assertEquals(result.getPager().getLimit(), Long.valueOf(10L));
    assertEquals(result.getPager().getTotal(), Long.valueOf(2L));
    assertEquals(result.getData().size(), 1);
    assertFalse(result.toString().contains("secret-rec"));
    assertTrue(result.toString().contains("dataSize=1"));

    try {
      dbService.manageDbRecord("query", "test2-4a89da", query);
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("secret-rec"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testManageDbRecordRejectsInvalidAction() throws Exception {
    createDbService(mock(WxOpenService.class)).manageDbRecord("drop", "env-1", "db.collection('a').get()");
  }

  @Test
  public void testManageDbIndexCreateAndDelete() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbDbService dbService = createDbService(openService);

    String url = WxOpenComponentTcbDbService.API_DB_INDEX + TOKEN_PARAM;
    String createBody = "{\"action\":\"create\",\"env\":\"mmtest-5g7z68c153d7ff4b\","
      + "\"collection_name\":\"test\",\"indexes\":[{\"name\":\"due_index\","
      + "\"keys\":[{\"name\":\"due\",\"direction\":\"1\"}]}]}";
    String deleteBody = "{\"action\":\"delete\",\"env\":\"mmtest-5g7z68c153d7ff4b\","
      + "\"collection_name\":\"test\",\"indexes\":[{\"name\":\"due_index\"}]}";
    when(openService.post(url, createBody)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    when(openService.post(url, deleteBody)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxOpenResult createResult = dbService.manageDbIndex(
      "create",
      "mmtest-5g7z68c153d7ff4b",
      "test",
      Collections.singletonList(WxOpenTcbDbIndexRequest.IndexItem.builder()
        .name("due_index")
        .keys(Collections.singletonList(WxOpenTcbDbIndexRequest.KeyItem.builder()
          .name("due")
          .direction("1")
          .build()))
        .build()));
    assertTrue(createResult.isSuccess());

    WxOpenResult deleteResult = dbService.manageDbIndex(
      "delete",
      "mmtest-5g7z68c153d7ff4b",
      "test",
      Collections.singletonList(WxOpenTcbDbIndexRequest.IndexItem.builder()
        .name("due_index")
        .build()));
    assertTrue(deleteResult.isSuccess());

    verify(openService).post(url, createBody);
    verify(openService).post(url, deleteBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testManageDbIndexCreateRejectsMissingKeys() throws Exception {
    createDbService(mock(WxOpenService.class)).manageDbIndex(
      "create",
      "env-1",
      "test",
      Collections.singletonList(WxOpenTcbDbIndexRequest.IndexItem.builder().name("due_index").build()));
  }

  @Test
  public void testManageDbCollectionGetAddDel() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbDbService dbService = createDbService(openService);

    String url = WxOpenComponentTcbDbService.API_DB_COLLECTION + TOKEN_PARAM;
    String addBody = "{\"env\":\"dev-3gewtf9c10f60c76\",\"action\":\"add\",\"collection_name\":\"testcollection\"}";
    String getBody = "{\"env\":\"test-env1\",\"action\":\"get\",\"limit\":10,\"offset\":0}";
    String delBody = "{\"env\":\"dev-3gewtf9c10f60c76\",\"action\":\"del\",\"collection_name\":\"testcollection\"}";

    when(openService.post(url, addBody)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    when(openService.post(url, getBody)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
      + "\"collections\":[{\"name\":\"testcollection\",\"count\":0,\"size\":0,\"index_count\":2,\"index_size\":8192}],"
      + "\"total\":1}");
    when(openService.post(url, delBody)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    assertTrue(dbService.manageDbCollection("add", "dev-3gewtf9c10f60c76", "testcollection").isSuccess());

    WxOpenTcbDbCollectionResult getResult = dbService.getDbCollections("test-env1", 0, 10);
    assertTrue(getResult.isSuccess());
    assertEquals(getResult.getTotal(), Long.valueOf(1L));
    assertEquals(getResult.getCollections().size(), 1);
    assertEquals(getResult.getCollections().get(0).getName(), "testcollection");
    assertEquals(getResult.getCollections().get(0).getIndexCount(), Long.valueOf(2L));
    assertEquals(getResult.getCollections().get(0).getIndexSize(), Long.valueOf(8192L));

    assertTrue(dbService.manageDbCollection("del", "dev-3gewtf9c10f60c76", "testcollection").isSuccess());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testManageDbCollectionAddRejectsBlankName() throws Exception {
    createDbService(mock(WxOpenService.class)).manageDbCollection(WxOpenTcbDbCollectionRequest.builder()
      .action("add")
      .env("env-1")
      .build());
  }

  @Test
  public void testSensitiveRequestAndRuntimeExceptionSanitization() throws Exception {
    for (String sensitiveUrl : Arrays.asList(
      WxOpenComponentTcbDbService.API_DB_EXPORT,
      WxOpenComponentTcbDbService.API_DB_MIGRATION_STATE,
      WxOpenComponentTcbDbService.API_DB_AGGREGATE,
      WxOpenComponentTcbDbService.API_DB_GET_ACL,
      WxOpenComponentTcbDbService.API_DB_MODIFY_ACL,
      WxOpenComponentTcbDbService.API_DB_RECORD
    )) {
      assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(sensitiveUrl));
      assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(sensitiveUrl + TOKEN_PARAM));
    }
    assertFalse(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbDbService.API_DB_IMPORT + TOKEN_PARAM));

    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbDbService dbService = createDbService(openService);
    when(openService.post(anyString(), anyString()))
      .thenThrow(new WxRuntimeException("transport failed secret-db-payload"));

    try {
      dbService.dbExport("env-1", "test_export", 1, "db.collection('a').get()");
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-db-payload"));
      assertNull(e.getCause());
    }

    try {
      dbService.getDbMigrationState("env-1", 10001L);
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-db-payload"));
      assertNull(e.getCause());
    }

    try {
      dbService.dbAggregate("env-1", "db.collection('a').aggregate().end()");
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-db-payload"));
      assertNull(e.getCause());
    }

    try {
      dbService.getDbAcl("env-1", "test");
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-db-payload"));
      assertNull(e.getCause());
    }

    try {
      dbService.modifyDbAcl("env-1", "test", "CUSTOM", "{}");
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-db-payload"));
      assertNull(e.getCause());
    }

    try {
      dbService.manageDbRecord("query", "env-1", "db.collection('a').get()");
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-db-payload"));
      assertNull(e.getCause());
    }
  }
}
