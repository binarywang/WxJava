package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.WxCpUserService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;

public class WxCpContactRuleTest {
  @Test
  public void deleteContactRules() throws WxErrorException {
    WxCpService cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl("/cgi-bin/contactrule/delete")).thenReturn("https://api.test/cgi-bin/contactrule/delete");
    new WxCpUserServiceImpl(cp).deleteContactRules(Arrays.asList(100L, 5000000000L));
    verify(cp).post("https://api.test/cgi-bin/contactrule/delete", "{\"rule_ids\":[100,5000000000]}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectOversizedList() throws WxErrorException {
    new WxCpUserServiceImpl(mock(WxCpService.class)).deleteContactRules(Collections.nCopies(101, 1L));
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void legacyImplementationsRemainCompatible() throws WxErrorException {
    mock(WxCpUserService.class, CALLS_REAL_METHODS).deleteContactRules(Collections.singletonList(1L));
  }
}
