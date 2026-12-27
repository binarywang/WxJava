package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.bean.ma.WxOpenMaAppealMaterial;
import me.chanjar.weixin.open.bean.result.*;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxOpenMaAppealTest {
  private static final String BASE = "https://api.weixin.qq.com/wxa/";

  @Test
  public void queriesOptionalDateBoundsWithoutNullKeys() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    String url = BASE + "getillegalrecords";
    doReturn("{\"errcode\":0,\"records\":[]}").when(api).post(url, "{}");
    doReturn("{\"errcode\":0,\"records\":[{\"illegal_record_id\":\"2_1\",\"create_time\":2200000000,"
      + "\"illegal_content\":\"private\",\"case_url\":\"example\"}]}")
      .when(api).post(url, "{\"start_time\":2100000000,\"end_time\":2200000000}");
    assertTrue(api.getIllegalRecords(null, null).getRecords().isEmpty());
    WxOpenMaIllegalRecordsResult result = api.getIllegalRecords(2100000000L, 2200000000L);
    assertEquals(result.getRecords().get(0).getIllegalRecordId(), "2_1");
    assertEquals(result.getRecords().get(0).getCreateTime(), Long.valueOf(2200000000L));
    assertEquals(result.getRecords().get(0).getCaseUrl(), "example");
    assertFalse(result.toString().contains("private"));
    assertTrue(api.isSensitiveRequest(url));
  }

  @Test
  public void submitsAndReadsMaterialsInOrder() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    String create = BASE + "component/createappeal";
    String query = BASE + "getappealrecords";
    String first = "{\"reason\":\"理由\",\"proof_material_ids\":[\"a\",\"b\"]}";
    String second = "{\"reason\":\"说明\",\"proof_material_ids\":[\"c\"]}";
    doReturn("{\"errcode\":0}").when(api).post(create, "{\"illegal_record_id\":\"2_1\",\"appeal_materials\":["
      + first + "," + second + "]}");
    doReturn("{\"errcode\":0,\"records\":[{\"appeal_record_id\":5000000000,\"appeal_status\":1,"
      + "\"materials\":[{\"illegal_material\":{\"content\":\"private\",\"content_url\":\"example\"},"
      + "\"appeal_material\":" + first + "}]}]}").when(api).post(query, "{\"illegal_record_id\":\"2_1\"}");
    assertTrue(api.createAppeal("2_1", Arrays.asList(
      new WxOpenMaAppealMaterial().setReason("理由").setProofMaterialIds(Arrays.asList("a", "b")),
      new WxOpenMaAppealMaterial().setReason("说明").setProofMaterialIds(Collections.singletonList("c")))).isSuccess());
    WxOpenMaAppealRecordsResult result = api.getAppealRecords("2_1");
    WxOpenMaAppealRecordsResult.AppealRecord record = result.getRecords().get(0);
    assertEquals(record.getAppealRecordId(), Long.valueOf(5000000000L));
    assertEquals(record.getAppealStatus(), Integer.valueOf(1));
    assertNull(record.getAuditTime());
    assertEquals(record.getMaterials().get(0).getIllegalMaterial().getContent(), "private");
    assertEquals(record.getMaterials().get(0).getAppealMaterial().getProofMaterialIds(), Arrays.asList("a", "b"));
    assertFalse(result.toString().contains("private"));
    assertTrue(api.isSensitiveRequest(create));
    assertTrue(api.isSensitiveRequest(query));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsAnEmptyProofIdBeforeSubmitting() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    WxOpenMaAppealMaterial invalid = new WxOpenMaAppealMaterial().setReason("理由")
      .setProofMaterialIds(Arrays.asList("test", ""));
    api.createAppeal("2_1", Collections.singletonList(invalid));
  }
}
