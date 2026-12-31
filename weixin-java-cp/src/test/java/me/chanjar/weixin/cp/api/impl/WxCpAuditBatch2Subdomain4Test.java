package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocCreateData;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocCreateRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocRenameRequest;
import me.chanjar.weixin.cp.bean.school.user.WxCpBatchCreateParentRequest;
import me.chanjar.weixin.cp.bean.school.user.WxCpBatchCreateStudentRequest;
import me.chanjar.weixin.cp.bean.school.user.WxCpBatchUpdateParentRequest;
import me.chanjar.weixin.cp.bean.school.user.WxCpBatchUpdateStudentRequest;
import me.chanjar.weixin.cp.bean.school.user.WxCpCreateDepartmentRequest;
import me.chanjar.weixin.cp.bean.school.user.WxCpCreateParentRequest;
import me.chanjar.weixin.cp.bean.school.user.WxCpDepartmentList;
import me.chanjar.weixin.cp.bean.school.user.WxCpUpdateDepartmentRequest;
import me.chanjar.weixin.cp.bean.school.user.WxCpUpdateParentRequest;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.Serializable;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 第二批企业微信路径审计子域4（家校沟通学生家长部门/文档管理/全局敏感URI清单）离线单元测试.
 */
public class WxCpAuditBatch2Subdomain4Test {
  private WxCpService cpService;
  private WxCpSchoolUserServiceImpl schoolUserService;
  private WxCpOaWeDocServiceImpl weDocService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(invocation -> "https://api.test" + invocation.getArgument(0));
    schoolUserService = new WxCpSchoolUserServiceImpl(cpService);
    weDocService = new WxCpOaWeDocServiceImpl(cpService);
  }

  @Test
  public void testCreateAndUpdateStudentWithMobileAndToInvite() throws Exception {
    when(cpService.post(anyString(), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    schoolUserService.createStudent("stu_1", "张三", Collections.singletonList(2), "13800138000", false);
    ArgumentCaptor<String> createCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/school/user/create_student"), createCaptor.capture());
    JsonObject createBody = GsonParser.parse(createCaptor.getValue());
    assertEquals(createBody.get("student_userid").getAsString(), "stu_1");
    assertEquals(createBody.get("mobile").getAsString(), "13800138000");
    assertFalse(createBody.get("to_invite").getAsBoolean());

    schoolUserService.updateStudent("stu_1", null, "张三改", null, "13900139000");
    ArgumentCaptor<String> updateCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/school/user/update_student"), updateCaptor.capture());
    JsonObject updateBody = GsonParser.parse(updateCaptor.getValue());
    assertEquals(updateBody.get("mobile").getAsString(), "13900139000");
    assertEquals(updateBody.get("name").getAsString(), "张三改");
  }

  @Test
  public void testWeDocCreateRenameValidationAndSanitization() throws Exception {
    try {
      weDocService.docRename(new WxCpDocRenameRequest().setDocId("d1").setNewName(" "));
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      weDocService.docRename(new WxCpDocRenameRequest().setNewName("新标题"));
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }

    when(cpService.post(anyString(), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "leak_doc_admin_userid")));
    try {
      weDocService.docCreate(new WxCpDocCreateRequest().setDocType(10).setDocName("智能表"));
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("leak_doc_admin_userid"));
    }
  }

  @Test
  public void testIsSensitiveRequestCoversAuditBatch2Paths() {
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/kf/sync_msg"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/export/user"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/batch/openuserid_to_userid"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/appchat/get"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/user/get?userid=u1"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/user/list?department_id=1"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/auth/getuserinfo?code=c1"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/tag/get?tagid=1"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/department/get?id=1"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/media/upload_by_url"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/wedoc/create_doc"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/wedoc/rename_doc"));
    assertFalse(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/department/simplelist"));
  }

  @Test
  public void testSubdomain4BeansMobileFieldSerializableAndDesensitizedToString() {
    WxCpBatchUpdateStudentRequest stuUpdate = new WxCpBatchUpdateStudentRequest();
    WxCpBatchUpdateStudentRequest.Student stuItem = new WxCpBatchUpdateStudentRequest.Student();
    stuItem.setStudentUserId("secret_stu_1");
    stuItem.setMobile("13700137000");
    stuUpdate.setStudents(Collections.singletonList(stuItem));
    JsonObject stuJson = GsonParser.parse(stuUpdate.toJson());
    assertEquals(stuJson.getAsJsonArray("students").get(0).getAsJsonObject().get("mobile").getAsString(), "13700137000");
    assertFalse(stuUpdate.toString().contains("13700137000"));
    assertFalse(stuItem.toString().contains("13700137000"));
    assertFalse(stuItem.toString().contains("secret_stu_1"));

    WxCpBatchCreateStudentRequest stuCreate = new WxCpBatchCreateStudentRequest();
    WxCpBatchCreateStudentRequest.Student sc = new WxCpBatchCreateStudentRequest.Student();
    sc.setStudentUserId("secret_sc_1");
    stuCreate.setStudents(Collections.singletonList(sc));
    assertFalse(stuCreate.toString().contains("secret_sc_1"));

    WxCpCreateParentRequest createParent = new WxCpCreateParentRequest()
      .setParentUserId("secret_par_1")
      .setMobile("13600136000");
    assertFalse(createParent.toString().contains("13600136000"));

    WxCpUpdateParentRequest updateParent = new WxCpUpdateParentRequest()
      .setParentUserId("secret_par_2")
      .setMobile("13500135000");
    assertFalse(updateParent.toString().contains("13500135000"));

    WxCpBatchCreateParentRequest bcp = new WxCpBatchCreateParentRequest();
    WxCpBatchCreateParentRequest.Parent bp = WxCpBatchCreateParentRequest.Parent.builder()
      .parentUserId("secret_bp_1").mobile("13400134000").build();
    bcp.setParents(Collections.singletonList(bp));
    assertFalse(bcp.toString().contains("13400134000"));
    assertFalse(bp.toString().contains("13400134000"));

    WxCpBatchUpdateParentRequest bup = new WxCpBatchUpdateParentRequest();
    WxCpBatchUpdateParentRequest.Parent buItem = WxCpBatchUpdateParentRequest.Parent.builder()
      .parentUserId("secret_bup_1").mobile("13300133000").build();
    bup.setParents(Collections.singletonList(buItem));
    assertFalse(bup.toString().contains("13300133000"));

    WxCpDepartmentList deptList = new WxCpDepartmentList();
    WxCpDepartmentList.Department dept = new WxCpDepartmentList.Department();
    WxCpDepartmentList.DepartmentAdmin admin = new WxCpDepartmentList.DepartmentAdmin();
    admin.setUserId("secret_admin_1");
    dept.setDepartmentAdmins(Collections.singletonList(admin));
    deptList.setDepartments(Collections.singletonList(dept));
    assertTrue(dept instanceof Serializable);
    assertFalse(deptList.toString().contains("secret_admin_1"));
    assertFalse(admin.toString().contains("secret_admin_1"));

    WxCpCreateDepartmentRequest createDept = new WxCpCreateDepartmentRequest();
    WxCpCreateDepartmentRequest.DepartmentAdmin cAdmin = new WxCpCreateDepartmentRequest.DepartmentAdmin();
    cAdmin.setUserId("secret_cadmin");
    createDept.setDepartmentAdmins(Collections.singletonList(cAdmin));
    assertFalse(createDept.toString().contains("secret_cadmin"));

    WxCpUpdateDepartmentRequest updateDept = new WxCpUpdateDepartmentRequest();
    WxCpUpdateDepartmentRequest.DepartmentAdmin uAdmin = new WxCpUpdateDepartmentRequest.DepartmentAdmin();
    uAdmin.setUserId("secret_uadmin");
    updateDept.setDepartmentAdmins(Collections.singletonList(uAdmin));
    assertFalse(updateDept.toString().contains("secret_uadmin"));

    WxCpDocCreateRequest docReq = new WxCpDocCreateRequest()
      .setDocName("周报")
      .setAdminUsers(Collections.singletonList("secret_doc_admin"));
    assertFalse(docReq.toString().contains("secret_doc_admin"));

    WxCpDocCreateData docData = new WxCpDocCreateData();
    docData.setUrl("https://doc.weixin.qq.com/secret/123");
    assertFalse(docData.toString().contains("https://doc.weixin.qq.com"));
  }
}
