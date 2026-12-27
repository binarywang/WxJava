package me.chanjar.weixin.cp.bean.hr;

import org.testng.annotations.Test;

import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertSame;

public class WxCpHrFieldTypeTest {
  @Test
  public void testEmployeeFieldTypes() {
    WxCpHrEmployeeFieldInfo field = new WxCpHrEmployeeFieldInfo();
    assertNull(field.getFieldTypeEnum());
    for (WxCpHrFieldType type : WxCpHrFieldType.values()) {
      field.setFieldType(type.getCode());
      assertSame(field.getFieldTypeEnum(), type);
    }
    field.setFieldType(99);
    assertNull(field.getFieldTypeEnum());
  }

  @Test
  public void testUnknownCodes() {
    for (int code : new int[]{Integer.MIN_VALUE, -1, 0, Integer.MAX_VALUE}) {
      assertNull(WxCpHrFieldType.fromCode(code));
    }
  }
}
