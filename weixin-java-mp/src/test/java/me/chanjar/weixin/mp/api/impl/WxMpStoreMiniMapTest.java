package me.chanjar.weixin.mp.api.impl;

import me.chanjar.weixin.mp.bean.storemini.*;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxMpStoreMiniMapTest extends WxMpStoreMiniTestBase {

  @Test
  public void getDistrict() throws Exception {
    get("get_district", null,
      "{\"status\":0,\"message\":\"ok\",\"data_version\":\"v1\",\"result\":[[{\"id\":\"440000\",\"fullname\":\"广东省\","
      + "\"pinyin\":[\"guang\",\"dong\"],\"location\":{\"lat\":23.1,\"lng\":113.2},\"cidx\":[2,7]}],"
      + "[{\"id\":\"440100\"}]]}");
    WxMpStoreDistrictResult result = stores.getDistrict();
    assertEquals(result.getStatus().intValue(), 0);
    assertEquals(result.getResult().get(1).get(0).getId(), "440100");
    assertEquals(result.getResult().get(0).get(0).getLocation().getLng().doubleValue(), 113.2);
    assertEquals(result.getResult().get(0).get(0).getCidx().get(1).intValue(), 7);
  }

  @Test
  public void searchMapPoi() throws Exception {
    post("search_map_poi", "{\"districtid\":440105,\"keyword\":\"书店\"}",
      "{\"errcode\":0,\"data\":{\"item\":[{\"branch_name\":\"书店\",\"sosomap_poi_uid\":\"9007199254740993\","
      + "\"pic_urls\":[\"url\"]}]}}");
    WxMpStoreSearchMapRequest request = new WxMpStoreSearchMapRequest().setDistrictId(440105).setKeyword("书店");
    WxMpStoreSearchMapResult.Place place = stores.searchMapPoi(request).getData().getItem().get(0);
    assertEquals(place.getSosomapPoiUid(), "9007199254740993");
    assertEquals(place.getPicUrls().get(0), "url");
  }

  @Test
  public void createMapPoi() throws Exception {
    post("create_map_poi", "{\"name\":\"书店\",\"longitude\":\"113.2\",\"latitude\":\"23.1\",\"districtid\":\"440105\",\"introduct\":\"简介\"}",
      "{\"error\":null,\"data\":{\"base_id\":5000000000,\"rich_id\":6000000000}}");
    WxMpStoreCreateMapRequest request = new WxMpStoreCreateMapRequest().setName("书店")
      .setLongitude("113.2").setLatitude("23.1").setDistrictId("440105").setIntroduct("简介");
    WxMpStoreCreateMapResult.Data data = stores.createMapPoi(request).getData();
    assertEquals(data.getBaseId().longValue(), 5000000000L);
    assertEquals(data.getRichId().longValue(), 6000000000L);
  }
}
