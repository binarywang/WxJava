package me.chanjar.weixin.qidian.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import java.util.Collections;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.qidian.api.WxQidianService;
import me.chanjar.weixin.qidian.bean.WxQidianHostConfig;
import me.chanjar.weixin.qidian.bean.call.GetSwitchBoardListResponse;
import me.chanjar.weixin.qidian.bean.call.SwitchBoard;
import me.chanjar.weixin.qidian.bean.call.SwitchBoardList;
import me.chanjar.weixin.qidian.config.impl.WxQidianDefaultConfigImpl;
import me.chanjar.weixin.qidian.enums.WxQidianApiUrl;
import org.testng.annotations.Test;

/**
 * 企点通话数据接口（{@link WxQidianCallDataServiceImpl}）离线单元测试.
 */
public class WxQidianCallDataServiceImplTest {

  @Test
  public void testGetSwitchBoardListAndNullSafeRecords() throws WxErrorException {
    String jsonResponse = "{\"errcode\":0,\"errmsg\":\"ok\","
      + "\"data\":{\"records\":[{\"switchboard\":\"010-88886666\",\"createTime\":\"2026-12-31 09:00:00\","
      + "\"callinStatus\":true,\"calloutStatus\":true,\"spName\":\"电信\",\"cityName\":\"北京\"}]}}";

    final String[] capturedPath = new String[1];
    WxQidianService mockService = new WxQidianServiceImpl() {
      @Override
      public String get(WxQidianApiUrl url, String queryParam) {
        capturedPath[0] = url.getUrl(getWxMpConfigStorage());
        return jsonResponse;
      }
    };
    WxQidianDefaultConfigImpl config = new WxQidianDefaultConfigImpl();
    config.setAppId("qd_app_01");
    config.setHostConfig(WxQidianHostConfig.builder().qidianHost("https://mock.qidian.local").build());
    mockService.setWxMpConfigStorage(config);

    WxQidianCallDataServiceImpl callDataService = new WxQidianCallDataServiceImpl(mockService);
    GetSwitchBoardListResponse response = callDataService.getSwitchBoardList();

    assertEquals(capturedPath[0], "https://mock.qidian.local/cgi-bin/call/callData/getswitchboardlist");
    assertEquals(response.getErrcode(), Integer.valueOf(0));
    assertNotNull(response.getData());
    assertEquals(response.getData().switchBoards(), Collections.singletonList("010-88886666"));
    SwitchBoard board = response.getData().getRecords().get(0);
    assertEquals(board.getCityName(), "北京");
    assertFalse(board.toString().contains("010-88886666"));

    // 验证 records 为 null 时 switchBoards() 返回空集合而不抛 NullPointerException
    SwitchBoardList emptyList = new SwitchBoardList();
    assertTrue(emptyList.switchBoards().isEmpty());
  }

  @Test
  public void testGetSwitchBoardListErrorPropagation() {
    WxQidianService errorService = new WxQidianServiceImpl() {
      @Override
      public String get(WxQidianApiUrl url, String queryParam) throws WxErrorException {
        throw new WxErrorException(WxError.builder().errorCode(48001).errorMsg("api功能未授权").build());
      }
    };
    WxQidianCallDataServiceImpl callDataService = new WxQidianCallDataServiceImpl(errorService);
    WxErrorException err = expectThrows(WxErrorException.class, callDataService::getSwitchBoardList);
    assertEquals(err.getError().getErrorCode(), 48001);
  }
}
