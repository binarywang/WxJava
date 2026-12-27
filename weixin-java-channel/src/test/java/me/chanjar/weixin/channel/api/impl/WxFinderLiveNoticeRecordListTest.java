package me.chanjar.weixin.channel.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import me.chanjar.weixin.channel.bean.live.FinderLiveNoticeRecordListResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import org.testng.annotations.Test;

public class WxFinderLiveNoticeRecordListTest {
  @Test
  public void shouldPostEmptyObjectAndDecodeLiveNotices() throws WxErrorException {
    WxChannelServiceImpl channelService = new WxChannelServiceImpl() {
      @Override
      @SuppressWarnings("unchecked")
      public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
        assertTrue(executor instanceof SimplePostRequestExecutor);
        assertEquals(uri, "https://api.weixin.qq.com/channels/ec/finderlive/getfinderlivenoticerecordlist");
        assertEquals(data, "{}");
        return (T) ("{\"errcode\":\"0\",\"errmsg\":\"ok\",\"live_notice_list\":["
          + "{\"notice_id\":\"notice-id\",\"status\":0,\"status_wording\":\"预约中\","
          + "\"start_time\":\"1764050400\",\"description\":\"直播预约描述\","
          + "\"nickname\":\"直播昵称\",\"head_url\":\"https://example.org/avatar.png\"}]}");
      }
    };

    FinderLiveNoticeRecordListResponse response = channelService.getFinderLiveService().getFinderLiveNoticeRecordList();

    assertTrue(response.isSuccess());
    assertEquals(response.getLiveNoticeList().size(), 1);
    FinderLiveNoticeRecordListResponse.LiveNoticeRecord record = response.getLiveNoticeList().get(0);
    assertEquals(record.getNoticeId(), "notice-id");
    assertEquals(record.getStatus(), Integer.valueOf(0));
    assertEquals(record.getStatusWording(), "预约中");
    assertEquals(record.getStartTime(), "1764050400");
    assertEquals(record.getDescription(), "直播预约描述");
    assertEquals(record.getNickname(), "直播昵称");
    assertEquals(record.getHeadUrl(), "https://example.org/avatar.png");
    assertFalse(record.toString().contains("直播昵称"));
    assertFalse(response.toString().contains("直播预约描述"));
  }
}
