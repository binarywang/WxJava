package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

public class WxCpExternalContactJsonTest {
  @Test
  public void testArrayFieldsAcrossRequests() throws WxErrorException {
    WxCpService service = mock(WxCpService.class);
    WxCpConfigStorage storage = mock(WxCpConfigStorage.class);
    when(service.getWxCpConfigStorage()).thenReturn(storage);
    when(storage.getApiUrl(anyString())).thenReturn("mock-url");
    when(service.post(eq("mock-url"), anyString())).thenReturn("{\"errcode\":0}");
    WxCpExternalContactServiceImpl contacts = new WxCpExternalContactServiceImpl(service);
    contacts.markTag("user", "contact", new String[]{"a", "中文"}, new String[]{"b"});
    contacts.markTag("user", "contact", new String[0], null);
    contacts.listGroupChat(0, 10, 0, new String[]{"user"}, new String[]{"01"});

    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service, times(3)).post(eq("mock-url"), body.capture());
    JsonObject tags = GsonParser.parse(body.getAllValues().get(0));
    assertEquals(tags.getAsJsonArray("add_tag").toString(), "[\"a\",\"中文\"]");
    assertEquals(tags.getAsJsonArray("remove_tag").toString(), "[\"b\"]");
    JsonObject empty = GsonParser.parse(body.getAllValues().get(1));
    assertFalse(empty.has("add_tag"));
    assertFalse(empty.has("remove_tag"));
    JsonObject owner = GsonParser.parse(body.getAllValues().get(2)).getAsJsonObject("owner_filter");
    assertEquals(owner.getAsJsonArray("userid_list").toString(), "[\"user\"]");
    assertEquals(owner.getAsJsonArray("partyid_list").toString(), "[\"01\"]");
  }
}
