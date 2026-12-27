package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.bean.result.WxOpenMaAiAgentConfigResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class WxOpenMaAiAgentConfigTest {
  @Test
  public void shouldSendNumericSwitchesAndOmitUnchangedFields() throws WxErrorException {
    WxOpenMaServiceImpl service = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    String url = "https://api.weixin.qq.com/wxa/setaiagentconfig";
    doReturn("{\"errcode\":0}").when(service).post(url, "{\"ai_gui_switch\":1,\"auto_mcp_switch\":0}");
    doReturn("{\"errcode\":0}").when(service).post(url, "{\"self_access_switch\":1}");

    assertTrue(service.setAiAgentConfig(true, null, false).isSuccess());
    assertTrue(service.setAiAgentConfig(null, true, null).isSuccess());
  }

  @Test
  public void shouldReadSwitchEnumsUsingEmptyPost() throws WxErrorException {
    WxOpenMaServiceImpl service = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"ai_gui_switch\":\"AI_GUI_SWITCH_OPEN\","
      + "\"self_access_switch\":\"SELF_ACCESS_SWITCH_CLOSE\",\"auto_mcp_switch\":\"AUTO_MCP_SWITCH_OPEN\"}")
      .when(service).post("https://api.weixin.qq.com/wxa/getaiagentconfig", "{}");

    WxOpenMaAiAgentConfigResult result = service.getAiAgentConfig();
    assertTrue(result.isSuccess());
    assertEquals(result.getAiGuiSwitch(), "AI_GUI_SWITCH_OPEN");
    assertEquals(result.getSelfAccessSwitch(), "SELF_ACCESS_SWITCH_CLOSE");
    assertEquals(result.getAutoMcpSwitch(), "AUTO_MCP_SWITCH_OPEN");
  }

  @Test
  public void keepsAiAgentConfigOptionalForCustomImplementations() throws Exception {
    assertTrue(WxOpenMaService.class.getMethod(
      "setAiAgentConfig", Boolean.class, Boolean.class, Boolean.class).isDefault());
    assertTrue(WxOpenMaService.class.getMethod("getAiAgentConfig").isDefault());
  }
}
