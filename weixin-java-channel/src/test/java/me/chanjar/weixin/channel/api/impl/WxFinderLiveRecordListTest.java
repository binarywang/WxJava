package me.chanjar.weixin.channel.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import me.chanjar.weixin.channel.bean.live.FinderLiveRecordListResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import org.testng.annotations.Test;

public class WxFinderLiveRecordListTest {
  @Test
  public void shouldPostEmptyObjectAndDecodeLiveRecords() throws WxErrorException {
    WxChannelServiceImpl channelService = new WxChannelServiceImpl() {
      @Override
      @SuppressWarnings("unchecked")
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        assertTrue(executor instanceof SimplePostRequestExecutor);
        assertEquals(uri, "https://api.weixin.qq.com/channels/ec/finderlive/getfinderliverecordlist");
        assertEquals(data, "{}");
        return (T) ("{\"errcode\":\"0\",\"errmsg\":\"ok\",\"live_list\":[{\"export_id\":\"live-id\","
          + "\"description\":\"直播描述\",\"cover_url\":\"https://example.org/cover.png\","
          + "\"nickname\":\"直播昵称\",\"head_url\":\"https://example.org/avatar.png\"}]}");
      }
    };

    FinderLiveRecordListResponse response = channelService.getFinderLiveService().getFinderLiveRecordList();

    assertTrue(response.isSuccess());
    assertEquals(response.getErrMsg(), "ok");
    assertEquals(response.getLiveList().size(), 1);
    FinderLiveRecordListResponse.LiveRecord record = response.getLiveList().get(0);
    assertEquals(record.getExportId(), "live-id");
    assertEquals(record.getDescription(), "直播描述");
    assertEquals(record.getCoverUrl(), "https://example.org/cover.png");
    assertEquals(record.getNickname(), "直播昵称");
    assertEquals(record.getHeadUrl(), "https://example.org/avatar.png");
    assertFalse(record.toString().contains("直播昵称"));
    assertFalse(response.toString().contains("直播描述"));
  }
}
