package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.ma.WxOpenMaApplyOrderPathInfo;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvRequest;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

public class WxOpenComponentRequestTest {
  private static class RecordingService extends WxOpenComponentServiceImpl {
    private String url;
    private String body;

    RecordingService() {
      super(null);
    }

    @Override
    public String post(String uri, String postData) {
      url = uri;
      body = postData;
      return "{\"errcode\":0}";
    }
  }

  @Test
  public void testShareEnvironment() throws WxErrorException {
    RecordingService service = new RecordingService();
    ShareCloudBaseEnvRequest.DataDTO data = new ShareCloudBaseEnvRequest.DataDTO();
    data.setEnv("test");
    data.setAppids(Collections.singletonList("app-test"));
    ShareCloudBaseEnvRequest request = new ShareCloudBaseEnvRequest(Collections.singletonList(data), 1);
    assertNotNull(service.shareCloudBaseEnv(request));
    assertEquals(service.url, RecordingService.BATCH_SHARE_ENV);
    assertEquals(service.body, "{\"data\":[{\"env\":\"test\",\"appids\":[\"app-test\"]}],\"source_type\":1}");
    request.setData(null);
    service.shareCloudBaseEnv(request);
    assertEquals(service.body, "{\"source_type\":1}");
  }

  @Test
  public void testOrderPath() throws WxErrorException {
    RecordingService service = new RecordingService();
    WxOpenMaApplyOrderPathInfo.BatchReqBean batch = new WxOpenMaApplyOrderPathInfo.BatchReqBean();
    batch.setPath("pages/a&b");
    batch.setImgList(Collections.singletonList("image"));
    assertNotNull(service.applySetOrderPathInfo(new WxOpenMaApplyOrderPathInfo(batch)));
    assertEquals(service.url, RecordingService.OPEN_APPLY_SET_ORDER_PATH_INFO);
    assertEquals(service.body, "{\"batch_req\":{\"path\":\"pages/a\\u0026b\",\"img_list\":[\"image\"]}}");
  }
}
