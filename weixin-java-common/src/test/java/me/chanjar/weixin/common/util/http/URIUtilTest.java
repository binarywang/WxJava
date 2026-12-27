package me.chanjar.weixin.common.util.http;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class URIUtilTest {
  @DataProvider
  public Object[][] queries() {
    return new Object[][]{
      {"/api", null, "/api"},
      {"/api?x=1", "", "/api?x=1"},
      {"/api", "a=1", "/api?a=1"},
      {"/api?", "a=1", "/api?a=1"},
      {"/api?x=1", "a=1", "/api?x=1&a=1"},
      {"/api?x=1&", "a=1", "/api?x=1&a=1"},
      {"/api?x=?", "a=1", "/api?x=?&a=1"},
      {"/api#part?x", "a=1", "/api?a=1#part?x"},
      {"/api?x=1#part", "ticket=A%2FB+%26", "/api?x=1&ticket=A%2FB+%26#part"}
    };
  }

  @Test(dataProvider = "queries")
  public void testAppendQuery(String uri, String query, String expected) {
    Assert.assertEquals(URIUtil.appendQuery(uri, query), expected);
  }
}
