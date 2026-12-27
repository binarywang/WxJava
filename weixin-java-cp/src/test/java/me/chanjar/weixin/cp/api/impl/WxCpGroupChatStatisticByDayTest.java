package me.chanjar.weixin.cp.api.impl;

import java.util.Date;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.external.WxCpUserExternalGroupChatStatistic;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpGroupChatStatisticByDayTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  private static final String URL = "https://api.test/cgi-bin/externalcontact/groupchat/statistic_group_by_day";

  @Test
  public void groupsByDateWithoutSendingOwnerPaginationFields() throws Exception {
    when(cp.post(URL, "{\"day_begin_time\":1600272000,\"day_end_time\":1600358400,"
      + "\"owner_filter\":{\"userid_list\":[\"one\",\"two\"]}}"))
      .thenReturn("{\"errcode\":0,\"items\":[{\"stat_time\":1600272000,\"data\":{\"chat_total\":2,"
        + "\"msg_total\":42,\"migrate_trainee_chat_cnt\":3}},{\"stat_time\":1600358400,\"data\":{}}]}");
    WxCpUserExternalGroupChatStatistic result = new WxCpExternalContactServiceImpl(cp)
      .getGroupChatStatisticByDay(new Date(1600272000000L), new Date(1600358400000L), new String[]{"one", "two"});
    assertEquals(result.getItemList().size(), 2);
    assertEquals(result.getItemList().get(0).getStatTime().longValue(), 1600272000L);
    assertEquals(result.getItemList().get(0).getItemData().getMsgTotal(), 42);
    assertEquals(result.getItemList().get(0).getItemData().getMigrateTraineeChatCnt().intValue(), 3);
    assertNull(result.getItemList().get(1).getItemData().getMigrateTraineeChatCnt());
  }

  @Test
  public void omitsOptionalEndAndEmptyFilter() throws Exception {
    when(cp.post(URL, "{\"day_begin_time\":1600272000}")).thenReturn("{\"errcode\":0,\"items\":[]}");
    WxCpUserExternalGroupChatStatistic result = new WxCpExternalContactServiceImpl(cp)
      .getGroupChatStatisticByDay(new Date(1600272000000L), null, new String[0]);
    assertTrue(result.getItemList().isEmpty());
  }
}
