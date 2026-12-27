package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.result.*;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxOpenMaAsyncCommitTest {
  private static final String COMMIT = "https://api.weixin.qq.com/wxa/commit";
  private static final String RESULT = "https://api.weixin.qq.com/wxa/getasynccommitweappresult";

  @Test
  public void preservesSyncContractAndPollsEncodedTaskId() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    String params = "{\"template_id\":15,\"user_version\":\"1.0\",\"user_desc\":\"test\","
      + "\"ext_json\":\"{\\\"extEnable\\\":true}\"";
    doReturn("{\"errcode\":0}").when(api).post(COMMIT, params + "}");
    doReturn("{\"errcode\":0,\"task_id\":\"task+/&=\"}").when(api).post(COMMIT, params + ",\"async\":1}");
    String url = RESULT + "?task_id=task%2B%2F%26%3D";
    doReturn("{\"errcode\":0,\"status\":1}", "{\"errcode\":0,\"status\":0}").when(api).post(url, "{}");
    Map<String, Boolean> ext = Collections.singletonMap("extEnable", true);
    assertTrue(api.codeCommit(15L, "1.0", "test", ext).isSuccess());
    WxOpenMaAsyncCommitResult submitted = api.codeCommitAsync(15L, "1.0", "test", ext);
    assertEquals(submitted.getTaskId(), "task+/&=");
    assertNull(submitted.getStatus());
    assertEquals(api.getAsyncCommitResult(submitted.getTaskId()).getStatus(), Integer.valueOf(1));
    assertEquals(api.getAsyncCommitResult(submitted.getTaskId()).getStatus(), Integer.valueOf(0));
    assertTrue(api.isSensitiveRequest(url));
    assertTrue(api.isSensitiveRequest(COMMIT));
    assertTrue(api.isSensitiveRequest("https://api.weixin.qq.com/wxaapi/comment/commentinfo/get"));
    assertFalse(api.isSensitiveRequest("https://api.weixin.qq.com/wxa/get_page"));
  }

  @Test
  public void distinguishesFailedTaskFromRequestError() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"status\":2}").when(api).post(RESULT + "?task_id=failed", "{}");
    assertEquals(api.getAsyncCommitResult("failed").getStatus(), Integer.valueOf(2));
    doThrow(new WxErrorException(new WxError(80082, "private-task"))).when(api)
      .post(RESULT + "?task_id=private-task", "{}");
    try {
      api.getAsyncCommitResult("private-task");
      fail("Expected request failure");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 80082);
      assertFalse(e.getMessage().contains("private-task"));
      assertNull(e.getCause());
    }
  }
}
