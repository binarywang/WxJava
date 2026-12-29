package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.student.WxMaQuickCheckStudentIdentityResult;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

/** {@link WxMaStudentServiceImpl} 单元测试。 */
public class WxMaStudentServiceImplTest {

  private static final String QUICK_CHECK_URL =
      "https://api.weixin.qq.com/intp/quickcheckstudentidentity";

  @Test
  public void testQuickCheckStudentIdentity() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(
            QUICK_CHECK_URL,
            "{\"openid\":\"user-openid\",\"wx_studentcheck_code\":\"student-code-123\"}"))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"bind_status\":3,\"is_student\":true}");

    WxMaQuickCheckStudentIdentityResult result =
        new WxMaStudentServiceImpl(service)
            .quickCheckStudentIdentity("user-openid", "student-code-123");
    assertEquals(result.getBindStatus().intValue(), 3);
    assertTrue(result.getIsStudent());
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(QUICK_CHECK_URL));
  }

  @Test
  public void testQuickCheckStudentIdentityErrorSanitized() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(QUICK_CHECK_URL), anyString()))
        .thenReturn("{\"errcode\":40097,\"errmsg\":\"student-code-123 mismatch\"}");
    try {
      new WxMaStudentServiceImpl(service)
          .quickCheckStudentIdentity("user-openid", "student-code-123");
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("student-code-123"));
    }
  }

  @Test
  public void testServiceInstanceCached() {
    WxMaServiceImpl service = new WxMaServiceImpl();
    assertSame(service.getStudentService(), service.getStudentService());
  }
}
