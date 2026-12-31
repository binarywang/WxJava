package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaAnalysisService;
import cn.binarywang.wx.miniapp.api.WxMaCloudService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.analysis.*;
import cn.binarywang.wx.miniapp.bean.cloud.*;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import com.google.gson.JsonArray;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collections;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/**
 * 小程序云开发（#30~#47）与数据分析（#48~#57）离线审计单测.
 */
public class WxMaCloudAndAnalysisBatch2AuditTest {

  @Test
  public void shouldHandleAll18CloudApisWithSanitizationAndValidation() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respRef = new AtomicReference<>("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaServiceHttpClientImpl maService = new WxMaServiceHttpClientImpl() {
      @Override
      public String post(String url, Object obj) throws WxErrorException {
        return post(url, cn.binarywang.wx.miniapp.json.WxMaGsonBuilder.create().toJson(obj));
      }

      @Override
      public String post(String url, String postData) throws WxErrorException {
        uriRef.set(url);
        bodyRef.set(postData);
        if ((url != null && url.contains("err_func")) || (postData != null && postData.contains("trigger_secret_err"))) {
          throw new WxErrorException("异常 access_token=tok_cloud_secret_1&secretkey=sk_secret_2");
        }
        return respRef.get();
      }
    };
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wx_test_app");
    config.setCloudEnv("env-default");
    maService.setWxMaConfig(config);

    WxMaCloudService cloud = maService.getCloudService();

    // #30 databaseadd
    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\",\"id_list\":[\"doc1\"]}");
    assertEquals(cloud.add("users", Collections.singletonList(Collections.singletonMap("a", 1))).get(0), "doc1");
    assertTrue(uriRef.get().endsWith("/tcb/databaseadd"));
    assertEquals(cloud.databaseAdd("db.collection('users').add({data:{a:1}})").get(0).getAsString(), "doc1");

    // #31 databaseaggregate
    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\",\"data\":[\"{\\\"total\\\":5}\"]}");
    JsonArray agg = cloud.databaseAggregate("db.collection('orders').aggregate().end()");
    assertEquals(agg.size(), 1);
    assertTrue(uriRef.get().endsWith("/tcb/databaseaggregate"));

    // #32~#34 集合管理
    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\"}");
    cloud.databaseCollectionAdd("orders");
    assertTrue(uriRef.get().endsWith("/tcb/databasecollectionadd"));
    cloud.databaseCollectionDelete("orders");
    assertTrue(uriRef.get().endsWith("/tcb/databasecollectiondelete"));
    respRef.set("{\"errcode\":0,\"collections\":[{\"name\":\"orders\",\"count\":10}]}");
    assertEquals(cloud.databaseCollectionGet(10L, 0L).getCollections()[0].getName(), "orders");
    assertTrue(uriRef.get().endsWith("/tcb/databasecollectionget"));

    // #35~#36 count & delete
    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\",\"count\":42}");
    assertEquals(cloud.count("orders", "{}"), Long.valueOf(42L));
    assertTrue(uriRef.get().endsWith("/tcb/databasecount"));
    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\",\"deleted\":3}");
    assertEquals(cloud.delete("orders", "{}"), Integer.valueOf(3));
    assertTrue(uriRef.get().endsWith("/tcb/databasedelete"));

    // #37~#39 数据迁移导入导出及查询 + file_url 脱敏
    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\",\"job_id\":1001}");
    assertEquals(cloud.databaseMigrateExport("out.json", 1, "{}"), Long.valueOf(1001L));
    assertTrue(uriRef.get().endsWith("/tcb/databasemigrateexport"));
    assertEquals(cloud.databaseMigrateImport("orders", "in.json", 1, true, 1), Long.valueOf(1001L));
    assertTrue(uriRef.get().endsWith("/tcb/databasemigrateimport"));

    respRef.set("{\"errcode\":0,\"status\":\"success\",\"file_url\":\"https://cos.example/secret-sig-123\"}");
    WxCloudCloudDatabaseMigrateQueryInfoResult migRes = cloud.databaseMigrateQueryInfo(1001L);
    assertTrue(uriRef.get().endsWith("/tcb/databasemigratequeryinfo"));
    assertFalse(migRes.toString().contains("secret-sig-123"));

    // #40~#42 query & update & updateindex + 查询数据脱敏
    respRef.set("{\"errcode\":0,\"data\":[\"{\\\"phone\\\":\\\"13811112222\\\"}\"],\"pager\":{\"Offset\":0,\"Limit\":10,\"Total\":1}}");
    WxCloudDatabaseQueryResult qRes = cloud.query("orders", "{}", Collections.singletonMap("ts", "desc"), 0, 10);
    assertTrue(uriRef.get().endsWith("/tcb/databasequery"));
    assertFalse(qRes.toString().contains("13811112222"));

    respRef.set("{\"errcode\":0,\"matched\":1,\"modified\":1}");
    assertEquals(cloud.update("orders", "{}", "{\"status\":1}").getModified(), Long.valueOf(1L));
    assertTrue(uriRef.get().endsWith("/tcb/databaseupdate"));
    cloud.updateIndex("orders", Collections.emptyList(), Collections.singletonList("idx_1"));
    assertTrue(uriRef.get().endsWith("/tcb/updateindex"));

    // #43 invokecloudfunction 参数编码 + 异常脱敏
    respRef.set("{\"errcode\":0,\"resp_data\":\"{\\\"ok\\\":true}\"}");
    assertEquals(cloud.invokeCloudFunction("env 1", "fn+name", "{}"), "{\"ok\":true}");
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/tcb/invokecloudfunction?env=env+1&name=fn%2Bname");
    WxErrorException fnErr = expectThrows(WxErrorException.class,
      () -> cloud.invokeCloudFunction("env-1", "err_func", "{}"));
    assertFalse(fnErr.getMessage().contains("tok_cloud_secret_1"));

    // #44 getqcloudtoken + secretId/secretKey/token 脱敏
    respRef.set("{\"secretid\":\"AKID_SECRET_01\",\"secretkey\":\"SKEY_SECRET_02\",\"token\":\"TOK_SECRET_03\",\"expired_time\":1700000000}");
    WxCloudGetQcloudTokenResult qcloudToken = cloud.getQcloudToken(3600L);
    assertTrue(uriRef.get().endsWith("/tcb/getqcloudtoken"));
    assertEquals(qcloudToken.getSecretId(), "AKID_SECRET_01");
    assertFalse(qcloudToken.toString().contains("AKID_SECRET_01"));
    assertFalse(qcloudToken.toString().contains("SKEY_SECRET_02"));
    assertFalse(qcloudToken.toString().contains("TOK_SECRET_03"));

    // #45~#47 存储 delete / download / upload + 脱敏 + 长度校验
    respRef.set("{\"delete_list\":[{\"fileid\":\"f1\",\"status\":0}]}");
    assertEquals(cloud.batchDeleteFile(new String[]{"f1"}).getFileList().get(0).getFileId(), "f1");
    assertTrue(uriRef.get().endsWith("/tcb/batchdeletefile"));

    respRef.set("{\"file_list\":[{\"fileid\":\"f1\",\"download_url\":\"https://cos.example/dl?sign=secret_dl_99\",\"status\":0}]}");
    WxCloudBatchDownloadFileResult dlRes = cloud.batchDownloadFile(new String[]{"f1"}, new long[]{3600L});
    assertTrue(uriRef.get().endsWith("/tcb/batchdownloadfile"));
    assertFalse(dlRes.toString().contains("secret_dl_99"));
    assertFalse(dlRes.getFileList().get(0).toString().contains("secret_dl_99"));

    respRef.set("{\"url\":\"https://cos.example/up?sign=secret_up\",\"token\":\"up_tok_secret\",\"authorization\":\"up_auth_secret\",\"file_id\":\"f2\"}");
    WxCloudUploadFileResult upRes = cloud.uploadFile("a/b.png");
    assertTrue(uriRef.get().endsWith("/tcb/uploadfile"));
    assertFalse(upRes.toString().contains("secret_up"));
    assertFalse(upRes.toString().contains("up_tok_secret"));
    assertFalse(upRes.toString().contains("up_auth_secret"));

    // 参数为空/不一致拒斥 & 日志敏感路径覆盖检查
    expectThrows(WxErrorException.class, () -> cloud.invokeCloudFunction(" ", "fn", "{}"));
    expectThrows(WxErrorException.class, () -> cloud.batchDownloadFile("env-default", new String[]{"f1"}, new long[]{1L, 2L}));
    expectThrows(WxErrorException.class, () -> cloud.uploadFile(" "));
    expectThrows(WxErrorException.class, () -> cloud.databaseMigrateQueryInfo("env-default", null));
    expectThrows(WxErrorException.class, () -> cloud.updateIndex(" ", "col", null, null));

    assertTrue(maService.isSensitiveRequest("https://api.weixin.qq.com/tcb/getqcloudtoken"));
    assertTrue(maService.isSensitiveRequest("https://api.weixin.qq.com/tcb/uploadfile"));
    assertTrue(maService.isSensitiveRequest("https://api.weixin.qq.com/tcb/batchdownloadfile"));
    assertTrue(maService.isSensitiveRequest("https://api.weixin.qq.com/tcb/databasequery"));
    assertTrue(maService.isSensitiveRequest("https://api.weixin.qq.com/tcb/databasemigratequeryinfo"));
    assertTrue(maService.isSensitiveRequest("https://api.weixin.qq.com/tcb/invokecloudfunction?env=e&name=n"));

    WxErrorException dbQueryErr = expectThrows(WxErrorException.class,
      () -> cloud.databaseQuery("db.collection('trigger_secret_err').get()"));
    assertFalse(dbQueryErr.getMessage().contains("tok_cloud_secret_1"));
    assertFalse(dbQueryErr.getMessage().contains("sk_secret_2"));
    WxErrorException queryErr = expectThrows(WxErrorException.class,
      () -> cloud.query("trigger_secret_err", "{}", null, 0, 10));
    assertFalse(queryErr.getMessage().contains("tok_cloud_secret_1"));
    assertFalse(queryErr.getMessage().contains("sk_secret_2"));
  }

  @Test
  public void shouldHandleAll10DataAnalysisApisAndValidation() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> respRef = new AtomicReference<>();

    WxMaServiceHttpClientImpl maService = new WxMaServiceHttpClientImpl() {
      @Override
      public String post(String url, String postData) {
        uriRef.set(url);
        return respRef.get();
      }
    };
    WxMaAnalysisService analysis = maService.getAnalysisService();
    Date d = new Date(1700000000000L);

    // #48 #51 #55 #56 #57 list 类统计接口
    respRef.set("{\"list\":[{\"ref_date\":\"20261230\",\"visit_total\":100}]}");
    assertEquals(analysis.getDailySummaryTrend(d, d).size(), 1);
    assertTrue(uriRef.get().endsWith("/datacube/getweanalysisappiddailysummarytrend"));

    respRef.set("{\"list\":[{\"page_path\":\"pages/index\",\"page_visit_pv\":50}]}");
    assertEquals(analysis.getVisitPage(d, d).get(0).getPagePath(), "pages/index");
    assertTrue(uriRef.get().endsWith("/datacube/getweanalysisappidvisitpage"));

    respRef.set("{\"list\":[{\"ref_date\":\"20261230\",\"visit_pv\":20}]}");
    assertEquals(analysis.getDailyVisitTrend(d, d).size(), 1);
    assertTrue(uriRef.get().endsWith("/datacube/getweanalysisappiddailyvisittrend"));
    assertEquals(analysis.getMonthlyVisitTrend(d, d).size(), 1);
    assertTrue(uriRef.get().endsWith("/datacube/getweanalysisappidmonthlyvisittrend"));
    assertEquals(analysis.getWeeklyVisitTrend(d, d).size(), 1);
    assertTrue(uriRef.get().endsWith("/datacube/getweanalysisappidweeklyvisittrend"));

    // #49 画像 + 内部类 Item 序列化
    respRef.set("{\"ref_date\":\"20261230\",\"visit_uv_new\":{\"province\":[{\"id\":1,\"name\":\"广东\",\"value\":10}]}}");
    WxMaUserPortrait portrait = analysis.getUserPortrait(d, d);
    assertTrue(uriRef.get().endsWith("/datacube/getweanalysisappiduserportrait"));
    assertTrue(portrait.getVisitUvNew() instanceof Serializable);
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(portrait);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      WxMaUserPortrait decoded = (WxMaUserPortrait) ois.readObject();
      assertNotNull(decoded);
      assertEquals(decoded.getVisitUvNew().getProvince().get("广东"), Long.valueOf(10L));
    }

    // #50 访问分布
    respRef.set("{\"ref_date\":\"20261230\",\"list\":[]}");
    assertNotNull(analysis.getVisitDistribution(d, d));
    assertTrue(uriRef.get().endsWith("/datacube/getweanalysisappidvisitdistribution"));

    // #52 #53 #54 日/月/周留存
    respRef.set("{\"ref_date\":\"20261230\",\"visit_uv_new\":[{\"key\":0,\"value\":10}],\"visit_uv\":[{\"key\":0,\"value\":20}]}");
    assertNotNull(analysis.getDailyRetainInfo(d, d));
    assertTrue(uriRef.get().endsWith("/datacube/getweanalysisappiddailyretaininfo"));
    assertNotNull(analysis.getMonthlyRetainInfo(d, d));
    assertTrue(uriRef.get().endsWith("/datacube/getweanalysisappidmonthlyretaininfo"));
    assertNotNull(analysis.getWeeklyRetainInfo(d, d));
    assertTrue(uriRef.get().endsWith("/datacube/getweanalysisappidweeklyretaininfo"));

    // 空日期入参拒斥（不抛 NPE）
    expectThrows(WxErrorException.class, () -> analysis.getDailySummaryTrend(null, d));
    expectThrows(WxErrorException.class, () -> analysis.getUserPortrait(d, null));
  }
}
