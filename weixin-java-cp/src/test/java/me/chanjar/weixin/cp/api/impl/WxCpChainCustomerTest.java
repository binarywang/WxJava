package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainExternalUserResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainPendingIdListResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpChainCustomerTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void matchesExistingCustomerAcrossCompaniesOrWithinOneCompany() throws Exception {
    String url = "https://api.test/cgi-bin/corpgroup/unionid_to_external_userid";
    when(cp.post(url, "{\"unionid\":\"union\",\"openid\":\"open\"}"))
      .thenReturn("{\"errcode\":0,\"external_userid_info\":[{\"corpid\":\"corp\",\"external_userid\":\"user\"}]}");
    when(cp.post(url, "{\"unionid\":\"union\",\"openid\":\"open\",\"corpid\":\"corp\",\"mass_call_ticket\":\"test\"}"))
      .thenReturn("{\"errcode\":0,\"external_userid_info\":[]}");
    WxCpCorpGroupServiceImpl service = new WxCpCorpGroupServiceImpl(cp);
    WxCpChainExternalUserResult.ExternalUser user = service.unionIdToExternalUserId("union", "open", null, null)
      .getExternalUserIdInfo().get(0);
    assertEquals(user.getCorpId(), "corp");
    assertEquals(user.getExternalUserId(), "user");
    assertTrue(service.unionIdToExternalUserId("union", "open", "corp", "test").getExternalUserIdInfo().isEmpty());
  }

  @Test
  public void looksUpPendingIdBeforeCustomerIsAdded() throws Exception {
    when(cp.post("https://api.test/cgi-bin/corpgroup/unionid_to_pending_id",
      "{\"unionid\":\"union\",\"openid\":\"open\"}")).thenReturn("{\"errcode\":0,\"pending_id\":\"pending\"}");
    assertEquals(new WxCpCorpGroupServiceImpl(cp).unionIdToPendingId("union", "open").getPendingId(), "pending");
  }

  @Test
  public void batchLookupUsesSingularArrayKeyAndOptionalChat() throws Exception {
    String url = "https://api.test/cgi-bin/corpgroup/batch/external_userid_to_pending_id";
    when(cp.post(url, "{\"external_userid\":[\"a\",\"b\"],\"chat_id\":\"chat\"}"))
      .thenReturn("{\"errcode\":0,\"result\":[{\"external_userid\":\"b\",\"pending_id\":\"p\"}]}");
    when(cp.post(url, "{\"external_userid\":[\"a\"]}")).thenReturn("{\"errcode\":0,\"result\":[]}");
    WxCpCorpGroupServiceImpl service = new WxCpCorpGroupServiceImpl(cp);
    WxCpChainPendingIdListResult.Mapping mapping = service.externalUserIdToPendingId(Arrays.asList("a", "b"), "chat")
      .getResult().get(0);
    assertEquals(mapping.getExternalUserId(), "b");
    assertEquals(mapping.getPendingId(), "p");
    assertTrue(service.externalUserIdToPendingId(Collections.singletonList("a"), null).getResult().isEmpty());
  }
}
