package me.chanjar.weixin.mp.api.impl;

import me.chanjar.weixin.mp.bean.storemini.*;
import org.testng.annotations.Test;

import static java.util.Collections.singletonList;
import static org.testng.Assert.*;

public class WxMpStoreMiniShopTest extends WxMpStoreMiniTestBase {

  @Test
  public void addStore() throws Exception {
    post("add_store", "{\"map_poi_id\":\"map\",\"pic_list\":\"{\\\"list\\\":[\\\"url\\\"]}\",\"contract_phone\":\"phone\","
      + "\"hour\":\"09:00-18:00\",\"credential\":\"license\",\"qualification_list\":[\"doc\"]}",
      "{\"errcode\":0,\"data\":{\"audit_id\":5000000000}}");
    WxMpStoreAddRequest request = new WxMpStoreAddRequest().setMapPoiId("map").setContractPhone("phone")
      .setHour("09:00-18:00").setCredential("license").setQualificationList(singletonList("doc"))
      .setPicList("{\"list\":[\"url\"]}");
    assertEquals(stores.addStore(request).getData().getAuditId().longValue(), 5000000000L);
  }

  @Test
  public void getStoreInfo() throws Exception {
    post("get_store_info", "{\"poi_id\":\"01\"}",
      "{\"errcode\":0,\"business\":{\"base_info\":{\"poi_id\":\"01\",\"photo_list\":[{\"photo_url\":\"url\"}],"
      + "\"open_time\":\"10:00-18:00\"}}}");
    WxMpStoreDetail detail = stores.getStoreInfo("01").getBusiness();
    assertEquals(detail.getPoiId(), "01");
    assertEquals(detail.getPhotoList().get(0).getPhotoUrl(), "url");
    assertEquals(detail.getOpenTime(), "10:00-18:00");
  }

  @Test
  public void getStoreList() throws Exception {
    post("get_store_list", "{\"offset\":0,\"limit\":2}",
      "{\"errcode\":0,\"total_count\":2,\"business_list\":[{\"base_info\":{\"business_name\":\"门店一\","
      + "\"longitude\":115.1}},{\"business_name\":\"门店二\",\"status\":1}]}");
    WxMpStorePageResult page = stores.getStoreList(0, 2);
    assertEquals(page.getTotalCount().intValue(), 2);
    assertEquals(page.getBusinessList().get(0).getBusinessName(), "门店一");
    assertEquals(page.getBusinessList().get(1).getStatus().intValue(), 1);
  }

  @Test
  public void deleteStore() throws Exception {
    post("del_store", "{\"poi_id\":\"s\"}",
      "{\"errcode\":0}");
    assertEquals(stores.deleteStore("s").getErrcode().intValue(), 0);
  }

  @Test
  public void updateStore() throws Exception {
    post("update_store", "{\"poi_id\":\"s\",\"map_poi_id\":\"map\",\"hour\":\"10:00-11:00\",\"card_id\":\"\"}",
      "{\"errcode\":0,\"data\":{\"has_audit_id\":1,\"audit_id\":123}}");
    WxMpStoreUpdateRequest request = new WxMpStoreUpdateRequest().setPoiId("s").setMapPoiId("map")
      .setHour("10:00-11:00").setCardId("");
    WxMpStoreChangeResult.Data data = stores.updateStore(request).getData();
    assertEquals(data.getHasAuditId().intValue(), 1);
    assertEquals(data.getAuditId().longValue(), 123L);
  }
}
