package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpMarketCodeService;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeApplication;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxMpMarketCodeApplicationTest {
  static class Client extends WxMpServiceImpl {
    String path;
    String response;
    JsonObject request;

    @Override
    public String post(WxMpApiUrl url, String postData) throws WxErrorException {
      path = url.getUrl(null);
      request = GsonParser.parse(postData);
      return response;
    }

    void check(String suffix, String body) {
      assertEquals(path, "https://api.weixin.qq.com/intp/marketcode/" + suffix);
      assertEquals(request, GsonParser.parse(body));
    }
  }

  @Test
  public void applyQueryAndDownloadUsingReturnedRange() throws Exception {
    Client client = new Client();
    WxMpMarketCodeService api = client.getMarketCodeService();
    assertSame(api, client.getMarketCodeService());
    client.response = "{\"errcode\":0,\"application_id\":5000000000}";
    long id = api.applyCode(10000, "batch");
    client.check("applycode", "{\"code_count\":10000,\"isv_application_id\":\"batch\"}");
    assertEquals(id, 5000000000L);
    client.response = "{\"status\":\"FINISH\",\"application_id\":\"5000000000\",\"create_time\":1700000000,"
      + "\"update_time\":1700000300,\"isv_application_id\":\"batch\",\"code_generate_list\":[{\"code_start\":0,\"code_end\":9999}]}";
    WxMpMarketCodeApplication app = api.queryApplication(id, null);
    client.check("applycodequery", "{\"application_id\":5000000000}");
    assertEquals(app.getApplicationId(), Long.valueOf(id));
    assertEquals(app.getStatus(), "FINISH");
    assertEquals(app.getCreateTime(), Long.valueOf(1700000000L));
    assertEquals(api.queryApplication(null, "batch").getIsvApplicationId(), "batch");
    client.check("applycodequery", "{\"isv_application_id\":\"batch\"}");
    WxMpMarketCodeApplication.CodeRange range = app.getCodeGenerateList().get(0);
    client.response = "{\"errcode\":0,\"buffer\":\"AP+A\"}";
    byte[] bytes = api.downloadCodes(id, range.getCodeStart(), range.getCodeEnd());
    client.check("applycodedownload", "{\"application_id\":5000000000,\"code_start\":0,\"code_end\":9999}");
    assertEquals(bytes, new byte[]{0, -1, -128});
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void rejectsMissingApplicationId() throws Exception {
    Client client = new Client();
    client.response = "{\"errcode\":0}";
    client.getMarketCodeService().applyCode(20000000, "batch");
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void rejectsMalformedPackage() throws Exception {
    Client client = new Client();
    client.response = "{\"buffer\":\"!\"}";
    client.getMarketCodeService().downloadCodes(1L, 0, 10);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsNonMultipleCount() throws Exception {
    new Client().getMarketCodeService().applyCode(10001, "batch");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsMissingIdentifiers() throws Exception {
    new Client().getMarketCodeService().queryApplication(null, " ");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsInvalidRange() throws Exception {
    new Client().getMarketCodeService().downloadCodes(1L, 10, 9);
  }
}
