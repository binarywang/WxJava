package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Category.ADD_CATEGORY_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxStoreCategoryServiceSubmissionTest {
  @Test
  public void testInvalidIdDoesNotPost() throws WxErrorException {
    BaseWxStoreServiceImpl<?, ?> service = mock(BaseWxStoreServiceImpl.class);
    WxStoreCategoryServiceImpl categories = new WxStoreCategoryServiceImpl(service);
    assertEquals(categories.addCategory("1", "invalid", "3", null).getErrCode(),
      WxStoreBaseResponse.INTERNAL_ERROR_CODE);
    assertEquals(categories.addCategory(null, "2", "3", null).getErrCode(),
      WxStoreBaseResponse.INTERNAL_ERROR_CODE);
    verifyNoInteractions(service);
  }

  @Test
  public void testValidIdsAndCertificates() throws WxErrorException {
    BaseWxStoreServiceImpl<?, ?> service = mock(BaseWxStoreServiceImpl.class);
    when(service.post(eq(ADD_CATEGORY_URL), anyString())).thenReturn("{\"errcode\":0}");
    WxStoreCategoryServiceImpl categories = new WxStoreCategoryServiceImpl(service);
    assertEquals(categories.addCategory("1", "2", "3", Collections.singletonList("file")).getErrCode(), 0);
    ArgumentCaptor<String> json = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(ADD_CATEGORY_URL), json.capture());
    assertEquals(me.chanjar.weixin.common.util.json.GsonParser.parse(json.getValue()),
      me.chanjar.weixin.common.util.json.GsonParser.parse(
        "{\"category_info\":{\"level1\":1,\"level2\":2,\"level3\":3,\"certificate\":[\"file\"]}}"));
  }
}
