package me.chanjar.weixin.common.util;

import me.chanjar.weixin.common.annotation.Required;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.fail;

public class BeanUtilsTest {
  private static class Ancestor {
    @Required private String ignored;
  }

  private static class Parent extends Ancestor {
    @Required private Integer count;
  }

  private static class Child extends Parent {
    @Required private String name;
    private String optional;
  }

  @Test(invocationCount = 12, threadPoolSize = 4)
  public void testRequiredFieldsAcrossInstances() throws WxErrorException {
    Child bean = new Child();
    bean.name = "  ";
    try {
      BeanUtils.checkRequiredFields(bean);
      fail("应报告当前类和直接父类的缺失字段");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorMsg(), "必填字段【[name, count]】必须提供值！");
    }
    bean.name = "ok";
    ((Parent) bean).count = 0;
    BeanUtils.checkRequiredFields(bean);
  }
}
