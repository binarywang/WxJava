package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpAgentWorkBenchService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.workbench.WxCpWorkBenchDataResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpWorkBenchDataTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void readsAllFourMemberDisplayTypes() throws Exception {
    String url = "https://api.test/cgi-bin/agent/get_workbench_data";
    String body = "{\"agentid\":1000005,\"userid\":\"member\"}";
    when(cp.post(url, body)).thenReturn(
      "{\"errcode\":0,\"data\":{\"type\":\"keydata\",\"keydata\":{\"items\":[{\"key\":\"待办\","
        + "\"data\":\"2\",\"jump_url\":\"https://example.org\"}]}}}",
      "{\"errcode\":0,\"data\":{\"type\":\"image\",\"image\":{\"url\":\"img\",\"pagepath\":\"home\"}}}",
      "{\"errcode\":0,\"data\":{\"type\":\"list\",\"list\":{\"items\":[{\"title\":\"标题\"}]}}}",
      "{\"errcode\":0,\"data\":{\"type\":\"webview\",\"webview\":{\"height\":\"single_row\","
        + "\"enable_webview_click\":false,\"hide_title\":true}}}");
    WxCpAgentWorkBenchServiceImpl workbench = new WxCpAgentWorkBenchServiceImpl(cp);
    WxCpWorkBenchDataResult.UserData data = workbench.getWorkBenchData(1000005L, "member").getData();
    assertEquals(data.getType(), "keydata");
    assertEquals(data.getKeyData().getItems().get(0).getJumpUrl(), "https://example.org");
    assertEquals(data.getKeyData().getItems().get(0).getData(), "2");
    assertEquals(workbench.getWorkBenchData(1000005L, "member").getData().getImage().getPagePath(), "home");
    assertEquals(workbench.getWorkBenchData(1000005L, "member").getData().getList().getItems().get(0).getTitle(), "标题");
    WxCpWorkBenchDataResult.WebView web = workbench.getWorkBenchData(1000005L, "member").getData().getWebView();
    assertFalse(web.getEnableWebviewClick());
    assertTrue(web.getHideTitle());
    assertEquals(web.getHeight(), "single_row");
  }

  @Test
  public void keepsNewMethodOptionalForCustomImplementations() throws Exception {
    assertTrue(WxCpAgentWorkBenchService.class.getMethod("getWorkBenchData", Long.class, String.class).isDefault());
  }
}
