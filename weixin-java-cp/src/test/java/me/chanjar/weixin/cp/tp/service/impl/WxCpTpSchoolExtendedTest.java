package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpSchoolUserService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpSchoolUserServiceImpl;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import me.chanjar.weixin.cp.bean.school.user.WxCpSchoolBatchToExternalUserIdResult;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import me.chanjar.weixin.cp.constant.WxCpTpConsts;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.School.BATCH_TO_EXTERNAL_USERID;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.School.GET_TEACHER_VIEW_MODE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.School.SET_TEACHER_VIEW_MODE;

/**
 * 家校沟通手机号转外部联系人ID、老师查看班级模式及批量变更事件单元测试.
 */
public class WxCpTpSchoolExtendedTest {

  private WxCpService cpService;
  private WxCpDefaultConfigImpl configStorage;
  private WxCpSchoolUserService schoolUserService;

  @BeforeMethod
  public void setUp() {
    cpService = Mockito.mock(WxCpService.class);
    configStorage = new WxCpDefaultConfigImpl();
    Mockito.when(cpService.getWxCpConfigStorage()).thenReturn(configStorage);
    schoolUserService = new WxCpSchoolUserServiceImpl(cpService);
  }

  @Test
  public void testBatchToExternalUserid() throws WxErrorException {
    Mockito.when(cpService.post(configStorage.getApiUrl(BATCH_TO_EXTERNAL_USERID),
      "{\"mobiles\":[\"13800001111\",\"13800002222\"]}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"success_list\":[{\"mobile\":\"13800001111\",\"external_userid\":\"ext1\"}],"
        + "\"fail_list\":[{\"errcode\":60136,\"errmsg\":\"record not found\",\"mobile\":\"13800002222\"}]}");

    WxCpSchoolBatchToExternalUserIdResult result = schoolUserService.batchToExternalUserid(
      Arrays.asList("13800001111", "13800002222"));
    Assert.assertEquals(result.getSuccessList().get(0).getExternalUserId(), "ext1");
    Assert.assertEquals(result.getFailList().get(0).getErrcode(), Long.valueOf(60136L));
    // 校验手机号与externalUserId脱敏
    Assert.assertFalse(result.toString().contains("13800001111"));
    Assert.assertFalse(result.toString().contains("ext1"));
    Assert.assertFalse(result.getSuccessList().get(0).toString().contains("13800001111"));
    Assert.assertFalse(result.getSuccessList().get(0).toString().contains("ext1"));
    Assert.assertFalse(result.getFailList().get(0).toString().contains("13800002222"));
  }

  @Test
  public void testTeacherViewMode() throws WxErrorException {
    Mockito.when(cpService.post(configStorage.getApiUrl(SET_TEACHER_VIEW_MODE), "{\"view_mode\":1}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    Assert.assertTrue(schoolUserService.setTeacherViewMode(1).success());

    Mockito.when(cpService.get(configStorage.getApiUrl(GET_TEACHER_VIEW_MODE), null))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"view_mode\":2}");
    Assert.assertEquals(schoolUserService.getTeacherViewMode(), Integer.valueOf(2));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidTeacherViewMode() throws WxErrorException {
    schoolUserService.setTeacherViewMode(3);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectEmptyMobiles() throws WxErrorException {
    schoolUserService.batchToExternalUserid(Collections.emptyList());
  }

  @Test
  public void testChangeSchoolContactBatchXml() {
    String xml = "<xml>\n" +
      "  <SuiteId>wwSuiteId</SuiteId>\n" +
      "  <AuthCorpId>wxAuthCorpId</AuthCorpId>\n" +
      "  <InfoType>change_school_contact_batch</InfoType>\n" +
      "  <TimeStamp>1403610513</TimeStamp>\n" +
      "  <ChangeList>\n" +
      "    <TimeStamp>1403610513</TimeStamp>\n" +
      "    <ChangeType>create_student</ChangeType>\n" +
      "    <Id>zhangsan</Id>\n" +
      "  </ChangeList>\n" +
      "  <ChangeList>\n" +
      "    <TimeStamp>1403610514</TimeStamp>\n" +
      "    <ChangeType>update_student</ChangeType>\n" +
      "    <Id>zhangsan</Id>\n" +
      "    <NewId><![CDATA[zhangsan2]]></NewId>\n" +
      "  </ChangeList>\n" +
      "</xml>";
    WxCpTpXmlMessage msg = WxCpTpXmlMessage.fromXml(xml);
    Assert.assertEquals(msg.getInfoType(), WxCpTpConsts.InfoType.CHANGE_SCHOOL_CONTACT_BATCH);
    Assert.assertNotNull(msg.getSchoolContactChangeList());
    Assert.assertEquals(msg.getSchoolContactChangeList().size(), 2);
    Assert.assertEquals(msg.getSchoolContactChangeList().get(0).getChangeType(), "create_student");
    Assert.assertEquals(msg.getSchoolContactChangeList().get(1).getNewId(), "zhangsan2");
    Assert.assertFalse(msg.toString().contains("zhangsan"));
    Assert.assertFalse(msg.toString().contains("zhangsan2"));
    Assert.assertFalse(msg.getSchoolContactChangeList().get(1).toString().contains("zhangsan"));
    Assert.assertFalse(msg.getSchoolContactChangeList().get(1).toString().contains("zhangsan2"));
  }
}
