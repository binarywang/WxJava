package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpOaMailService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailAliases;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailCommonSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailGroup;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailGroupSearch;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailList;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailMeetingSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailPage;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailScheduleSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailUserOption;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailUserOptions;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailVipPage;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailVipResult;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailAuthCodeList;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailList;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.nCopies;
import static java.util.Collections.singletonList;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpOaMailServiceTest {
  private WxCpService cp;
  private WxCpOaMailService service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    service = new WxCpOMailServiceImpl(cp);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void listAppMails() throws Exception {
    String url = "https://api.test/cgi-bin/exmail/app/get_mail_list";
    when(cp.post(url, "{\"begin_time\":1,\"end_time\":3000000000}"))
      .thenReturn("{\"errcode\":0,\"next_cursor\":\"next\",\"has_more\":1,\"mail_list\":[{\"mail_id\":\"001\"}]}");
    WxCpMailPage page = service.listAppMails(1L, 3000000000L, null, null);
    assertEquals(page.getMailList().get(0).getMailId(), "001");
    assertEquals(page.getHasMore().intValue(), 1);
    when(cp.post(url, "{\"begin_time\":1,\"end_time\":3000000000,\"cursor\":\"next\",\"limit\":1000}"))
      .thenReturn("{\"errcode\":0,\"has_more\":0,\"mail_list\":[]}");
    page = service.listAppMails(1L, 3000000000L, page.getNextCursor(), 1000);
    assertTrue(page.getMailList().isEmpty());
    assertEquals(page.getHasMore().intValue(), 0);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectOversizedMailPage() throws Exception {
    service.listAppMails(1, 2, null, 1001);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectInvalidInterval() throws Exception {
    service.listAppMails(2, 1, null, null);
  }

  @Test
  public void exposeMailService() {
    WxCpService client = new WxCpServiceImpl();
    assertTrue(client.getOaMailService() instanceof WxCpOMailServiceImpl);
    assertSame(client.getOaMailService(), client.getOaMailService());
  }

  @Test
  public void readAppMail() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/app/read_mail", "{\"mail_id\":\"001\"}"))
      .thenReturn("{\"errcode\":0,\"mail_data\":\"Subject: hello\\r\\n\\r\\n内容\"}");
    assertEquals(service.readAppMail("001").getMailData(), "Subject: hello\r\n\r\n内容");
  }

  @Test
  public void updateAppEmailAlias() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/app/update_email_alias", "{\"new_email\":\"new@example.org\"}"))
      .thenReturn("{\"errcode\":0}");
    assertTrue(service.updateAppEmailAlias("new@example.org").success());
  }

  @Test
  public void getAppEmailAlias() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/app/get_email_alias", ""))
      .thenReturn("{\"errcode\":0,\"email\":\"new@example.org\",\"alias_list\":[\"old@example.org\"]}");
    WxCpMailAliases aliases = service.getAppEmailAlias();
    assertEquals(aliases.getEmail(), "new@example.org");
    assertEquals(aliases.getAliasList().get(0), "old@example.org");
  }

  @Test
  public void createMailGroup() throws Exception {
    WxCpMailGroup group = new WxCpMailGroup().setGroupId("g@example.org").setGroupName("群组")
      .setEmailList(new WxCpMailList<>(singletonList("a@example.org")))
      .setGroupList(new WxCpMailList<>(singletonList("b@example.org")))
      .setDepartmentList(new WxCpMailList<>(singletonList(3L)))
      .setTagList(new WxCpMailList<>(singletonList(3000000000L)))
      .setAllowType(3).setAllowEmailList(new WxCpMailList<>(singletonList("sender@example.org")))
      .setAllowDepartmentList(new WxCpMailList<>(singletonList(4L)))
      .setAllowTagList(new WxCpMailList<>(singletonList(5L)));
    when(cp.post("https://api.test/cgi-bin/exmail/group/create",
      "{\"groupid\":\"g@example.org\",\"groupname\":\"群组\",\"email_list\":{\"list\":[\"a@example.org\"]},"
      + "\"tag_list\":{\"list\":[3000000000]},\"department_list\":{\"list\":[3]},"
      + "\"group_list\":{\"list\":[\"b@example.org\"]},\"allow_type\":3,"
      + "\"allow_emaillist\":{\"list\":[\"sender@example.org\"]},\"allow_departmentlist\":{\"list\":[4]},"
      + "\"allow_taglist\":{\"list\":[5]}}"))
      .thenReturn("{\"errcode\":0}");
    assertTrue(service.createMailGroup(group).success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectGroupWithoutMembers() throws Exception {
    service.createMailGroup(new WxCpMailGroup().setGroupId("g@example.org").setGroupName("group"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requireCustomGroupScope() throws Exception {
    service.createMailGroup(new WxCpMailGroup().setGroupId("g@example.org").setGroupName("group")
      .setDepartmentList(new WxCpMailList<>(singletonList(1L))).setAllowType(3));
  }

  @Test
  public void updateMailGroup() throws Exception {
    WxCpMailGroup group = new WxCpMailGroup().setGroupId("g@example.org")
      .setEmailList(new WxCpMailList<>(emptyList()));
    group.setErrcode(0L);
    group.setErrmsg("ok");
    when(cp.post("https://api.test/cgi-bin/exmail/group/update",
      "{\"groupid\":\"g@example.org\",\"email_list\":{\"list\":[]}}")).thenReturn("{\"errcode\":0}");
    assertTrue(service.updateMailGroup(group).success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectUnexpectedGroupScope() throws Exception {
    service.updateMailGroup(new WxCpMailGroup().setGroupId("g@example.org").setAllowType(2)
      .setAllowTagList(new WxCpMailList<>(emptyList())));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectClearingAllMembers() throws Exception {
    service.updateMailGroup(new WxCpMailGroup().setGroupId("g@example.org")
      .setEmailList(new WxCpMailList<>(emptyList())).setGroupList(new WxCpMailList<>(emptyList()))
      .setDepartmentList(new WxCpMailList<>(emptyList())).setTagList(new WxCpMailList<>(emptyList())));
  }

  @Test
  public void deleteMailGroup() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/group/delete", "{\"groupid\":\"g@example.org\"}")).thenReturn("{\"errcode\":0}");
    assertTrue(service.deleteMailGroup("g@example.org").success());
  }

  @Test
  public void getMailGroup() throws Exception {
    when(cp.get("https://api.test/cgi-bin/exmail/group/get", "groupid=g%2Bteam%40example.org"))
      .thenReturn("{\"errcode\":0,\"groupid\":\"g+team@example.org\",\"tag_list\":{\"list\":[3000000000]},"
        + "\"allow_type\":3,\"allow_emaillist\":{\"list\":[\"sender@example.org\"]}}");
    WxCpMailGroup group = service.getMailGroup("g+team@example.org");
    assertEquals(group.getGroupId(), "g+team@example.org");
    assertEquals(group.getTagList().getList().get(0).longValue(), 3000000000L);
    assertEquals(group.getAllowEmailList().getList(), singletonList("sender@example.org"));
  }

  @Test
  public void searchMailGroups() throws Exception {
    String url = "https://api.test/cgi-bin/exmail/group/search";
    when(cp.get(url, "fuzzy=1&groupid=g%26x")).thenReturn("{\"errcode\":0,\"count\":\"1\","
      + "\"groups\":[{\"groupid\":\"g&x@example.org\",\"groupname\":\"群组\"}]}");
    WxCpMailGroupSearch result = service.searchMailGroups(true, "g&x");
    assertEquals(result.getCount().longValue(), 1L);
    assertEquals(result.getGroups().get(0).getGroupName(), "群组");
    when(cp.get(url, "fuzzy=0")).thenReturn("{\"errcode\":0,\"count\":0,\"groups\":[]}");
    assertTrue(service.searchMailGroups(false, null).getGroups().isEmpty());
  }

  @Test
  public void createPublicMailbox() throws Exception {
    WxCpPublicMailRequest request = new WxCpPublicMailRequest().setEmail("team@example.org").setName("团队")
      .setUserIdList(new WxCpMailList<>(singletonList("member")))
      .setDepartmentList(new WxCpMailList<>(singletonList(2L)))
      .setTagList(new WxCpMailList<>(singletonList(3L)));
    when(cp.post("https://api.test/cgi-bin/exmail/publicmail/create",
      "{\"email\":\"team@example.org\",\"name\":\"团队\",\"userid_list\":{\"list\":[\"member\"]},"
        + "\"department_list\":{\"list\":[2]},\"tag_list\":{\"list\":[3]}}"))
      .thenReturn("{\"errcode\":0,\"id\":3000000000}");
    WxCpPublicMailResult result = service.createPublicMailbox(request);
    assertEquals(result.getId().longValue(), 3000000000L);
    assertNull(result.getAuthCode());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectMissingMailboxMembers() throws Exception {
    service.createPublicMailbox(new WxCpPublicMailRequest().setEmail("team@example.org").setName("团队"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectImplicitPasswordCreation() throws Exception {
    service.createPublicMailbox(new WxCpPublicMailRequest().setEmail("team@example.org").setName("团队")
      .setTagList(new WxCpMailList<>(singletonList(1L)))
      .setAuthCodeInfo(new WxCpPublicMailRequest.AuthCodeInfo().setRemark("test")));
  }

  @Test
  public void updatePublicMailbox() throws Exception {
    String url = "https://api.test/cgi-bin/exmail/publicmail/update";
    WxCpPublicMailRequest request = new WxCpPublicMailRequest()
      .setUserIdList(new WxCpMailList<>(emptyList())).setAliasList(new WxCpMailList<>(emptyList()));
    when(cp.post(url, "{\"userid_list\":{\"list\":[]},\"alias_list\":{\"list\":[]},\"id\":3000000000}"))
      .thenReturn("{\"errcode\":0}");
    assertTrue(service.updatePublicMailbox(3000000000L, request).success());
    request = new WxCpPublicMailRequest().setCreateAuthCode(1)
      .setAuthCodeInfo(new WxCpPublicMailRequest.AuthCodeInfo().setRemark("test"));
    when(cp.post(url, "{\"create_auth_code\":1,\"auth_code_info\":{\"remark\":\"test\"},\"id\":1}"))
      .thenReturn("{\"errcode\":0,\"auth_code_id\":2,\"auth_code\":\"placeholder\"}");
    WxCpPublicMailResult result = service.updatePublicMailbox(1L, request);
    assertEquals(result.getAuthCodeId().longValue(), 2L);
    assertEquals(result.getAuthCode(), "placeholder");
    assertFalse(result.toString().contains("placeholder"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectTooManyMailboxAliases() throws Exception {
    service.updatePublicMailbox(1L, new WxCpPublicMailRequest()
      .setAliasList(new WxCpMailList<>(nCopies(6, "a@example.org"))));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectRemovingAllMailboxPermissions() throws Exception {
    service.updatePublicMailbox(1L, new WxCpPublicMailRequest().setUserIdList(new WxCpMailList<>(emptyList()))
      .setTagList(new WxCpMailList<>(emptyList())).setDepartmentList(new WxCpMailList<>(emptyList())));
  }

  @Test
  public void deletePublicMailbox() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/publicmail/delete", "{\"id\":3000000000}")).thenReturn("{\"errcode\":0}");
    assertTrue(service.deletePublicMailbox(3000000000L).success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectOverflowingMailboxId() throws Exception {
    service.deletePublicMailbox(4294967296L);
  }

  @Test
  public void getPublicMailboxes() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/publicmail/get", "{\"id_list\":[1,3000000000]}"))
      .thenReturn("{\"errcode\":0,\"list\":[{\"id\":3000000000,\"email\":\"team@example.org\",\"name\":\"团队\","
        + "\"userid_list\":{\"list\":[\"member\"]},\"department_list\":{\"list\":[1]},\"tag_list\":{\"list\":[2]},"
        + "\"alias_list\":{\"list\":[\"a@example.org\"]}}]}");
    WxCpPublicMailList.Mailbox box = service.getPublicMailboxes(asList(1L, 3000000000L)).getList().get(0);
    assertEquals(box.getId().longValue(), 3000000000L);
    assertEquals(box.getUserIdList().getList(), singletonList("member"));
    assertEquals(box.getDepartmentList().getList(), singletonList(1L));
    assertEquals(box.getTagList().getList(), singletonList(2L));
    assertEquals(box.getAliasList().getList(), singletonList("a@example.org"));
  }

  @Test
  public void searchPublicMailboxes() throws Exception {
    String url = "https://api.test/cgi-bin/exmail/publicmail/search";
    when(cp.get(url, "fuzzy=1&email=%E7%BB%84%2B%26")).thenReturn("{\"errcode\":0,\"list\":["
      + "{\"id\":1,\"email\":\"team@example.org\",\"name\":\"组+&\"}]}");
    WxCpPublicMailList.Mailbox box = service.searchPublicMailboxes(true, "组+&").getList().get(0);
    assertEquals(box.getName(), "组+&");
    assertEquals(box.getEmail(), "team@example.org");
    assertNull(box.getAliasList());
    when(cp.get(url, "fuzzy=0")).thenReturn("{\"errcode\":0,\"list\":[]}");
    assertTrue(service.searchPublicMailboxes(false, null).getList().isEmpty());
  }

  @Test
  public void batchAddMailVip() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/vip/batch_add", "{\"userid_list\":[\"a\",\"b\"]}"))
      .thenReturn("{\"errcode\":0,\"succ_userid_list\":[\"a\"],\"fail_userid_list\":[\"b\"]}");
    WxCpMailVipResult result = service.batchAddMailVip(asList("a", "b"));
    assertEquals(result.getSuccUserIdList(), singletonList("a"));
    assertEquals(result.getFailUserIdList(), singletonList("b"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectTooManyMailVipMembers() throws Exception {
    service.batchAddMailVip(nCopies(101, "member"));
  }

  @Test
  public void batchDeleteMailVip() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/vip/batch_del", "{\"userid_list\":[\"a\",\"b\"]}"))
      .thenReturn("{\"errcode\":0,\"succ_userid_list\":[\"a\"],\"fail_userid_list\":[\"b\"]}");
    WxCpMailVipResult result = service.batchDeleteMailVip(asList("a", "b"));
    assertEquals(result.getSuccUserIdList(), singletonList("a"));
    assertEquals(result.getFailUserIdList(), singletonList("b"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectBlankMailVipMembers() throws Exception {
    service.batchDeleteMailVip(asList("member", "  "));
  }

  @Test
  public void listPublicMailboxAuthCodes() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/publicmail/get_auth_code_list", "{\"id\":1}"))
      .thenReturn("{\"errcode\":0,\"auth_code_list\":[{\"auth_code_id\":3000000000,\"create_time\":3000000001,"
        + "\"last_use_time\":0,\"remark\":\"test\"}]}");
    WxCpPublicMailAuthCodeList.Entry item = service.listPublicMailboxAuthCodes(1L).getAuthCodeList().get(0);
    assertEquals(item.getAuthCodeId().longValue(), 3000000000L);
    assertEquals(item.getCreateTime().longValue(), 3000000001L);
    assertEquals(item.getLastUseTime().longValue(), 0L);
    assertEquals(item.getRemark(), "test");
  }

  @Test
  public void deletePublicMailboxAuthCode() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/publicmail/delete_auth_code",
      "{\"id\":1,\"auth_code_id\":3000000000}")).thenReturn("{\"errcode\":0}");
    assertTrue(service.deletePublicMailboxAuthCode(1L, 3000000000L).success());
  }

  @Test
  public void listMailVipMembers() throws Exception {
    String url = "https://api.test/cgi-bin/exmail/vip/list";
    when(cp.post(url, "{}")).thenReturn("{\"errcode\":0,\"has_more\":true,"
      + "\"next_cursor\":\"next\",\"userid_list\":[\"member\"]}");
    WxCpMailVipPage page = service.listMailVipMembers(null, null);
    assertTrue(page.getHasMore());
    assertEquals(page.getUserIdList(), singletonList("member"));
    when(cp.post(url, "{\"cursor\":\"next\",\"limit\":200}")).thenReturn("{\"errcode\":0,\"has_more\":false}");
    assertFalse(service.listMailVipMembers(page.getNextCursor(), 200).getHasMore());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectLargeVipPage() throws Exception {
    service.listMailVipMembers(null, 201);
  }

  @Test
  public void setMailboxEnabled() throws Exception {
    String url = "https://api.test/cgi-bin/exmail/account/act_email";
    when(cp.post(url, "{\"userid\":\"member\",\"type\":1}")).thenReturn("{\"errcode\":0}");
    assertTrue(service.setMailboxEnabled("member", 1L, true).success());
    when(cp.post(url, "{\"publicemail_id\":3000000000,\"type\":2}")).thenReturn("{\"errcode\":0}");
    assertTrue(service.setMailboxEnabled(null, 3000000000L, false).success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requireMailboxTarget() throws Exception {
    service.setMailboxEnabled(null, null, true);
  }

  @Test
  public void getUnreadMailCount() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/mail/get_newcount", "{\"userid\":\"member\"}"))
      .thenReturn("{\"errcode\":0,\"count\":0}");
    assertEquals(service.getUnreadMailCount("member").getCount().longValue(), 0L);
  }

  @Test
  public void getMailUserOptions() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/useroption/get", "{\"userid\":\"member\",\"type\":[2,4]}"))
      .thenReturn("{\"errcode\":0,\"option\":{\"list\":[{\"type\":2,\"value\":\"0\"},{\"type\":4,\"value\":\"1\"}]}}");
    WxCpMailUserOptions result = service.getMailUserOptions("member", asList(2, 4));
    assertEquals(result.getOption().getList().get(0).getType().intValue(), 2);
    assertEquals(result.getOption().getList().get(1).getValue(), "1");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectUnknownOptionType() throws Exception {
    service.getMailUserOptions("member", singletonList(5));
  }

  @Test
  public void updateMailUserOptions() throws Exception {
    when(cp.post("https://api.test/cgi-bin/exmail/useroption/update",
      "{\"userid\":\"member\",\"option\":{\"list\":[{\"type\":4,\"value\":\"1\"}]}}")).thenReturn("{\"errcode\":0}");
    WxCpMailUserOption option = new WxCpMailUserOption().setType(4).setValue("1");
    assertTrue(service.updateMailUserOptions("member", singletonList(option)).success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectNonBinaryOptionValue() throws Exception {
    service.updateMailUserOptions("member", singletonList(new WxCpMailUserOption().setType(1).setValue("2")));
  }

  @Test
  public void mailCommonSend() throws Exception {
    WxCpMailCommonSendRequest.TO to = new WxCpMailCommonSendRequest.TO();
    to.setEmails(singletonList("user@example.org"));
    WxCpMailCommonSendRequest.CC cc = new WxCpMailCommonSendRequest.CC();
    cc.setUserIds(singletonList("member"));
    WxCpMailCommonSendRequest.BCC bcc = new WxCpMailCommonSendRequest.BCC();
    bcc.setUserIds(singletonList("other"));
    WxCpMailCommonSendRequest.Attachment attachment = new WxCpMailCommonSendRequest.Attachment();
    attachment.setFileName("example.txt");
    attachment.setContent("YWJj");
    WxCpMailCommonSendRequest request = WxCpMailCommonSendRequest.builder()
      .to(to).cc(cc).bcc(bcc).subject("主题").content("正文").attachmentList(singletonList(attachment))
      .contentType("text").enableIdTrans(0).build();
    when(cp.post("https://api.test/cgi-bin/exmail/app/compose_send",
      "{\"to\":{\"emails\":[\"user@example.org\"]},\"cc\":{\"userids\":[\"member\"]},"
        + "\"bcc\":{\"userids\":[\"other\"]},\"subject\":\"主题\",\"content\":\"正文\","
        + "\"attachment_list\":[{\"file_name\":\"example.txt\",\"content\":\"YWJj\"}],"
        + "\"content_type\":\"text\",\"enable_id_trans\":0}")).thenReturn("{\"errcode\":0}");
    assertTrue(service.mailCommonSend(request).success());
  }

  @Test
  public void mailScheduleSend() throws Exception {
    WxCpMailScheduleSendRequest.TO to = new WxCpMailScheduleSendRequest.TO();
    to.setUserIds(singletonList("member"));
    WxCpMailScheduleSendRequest.Schedule schedule = new WxCpMailScheduleSendRequest.Schedule();
    schedule.setScheduleId("001");
    schedule.setMethod("request");
    schedule.setStartTime(1700000000);
    schedule.setEndTime(1700000300);
    WxCpMailScheduleSendRequest.Reminders reminders = new WxCpMailScheduleSendRequest.Reminders();
    reminders.setIsRemind(1);
    reminders.setIsRepeat(1);
    reminders.setIsCustomRepeat(1);
    reminders.setRepeatType(5);
    reminders.setRepeatDayOfMonth(asList("1", "15"));
    reminders.setRepeatMonthOfYear(singletonList("12"));
    schedule.setReminders(reminders);
    WxCpMailScheduleSendRequest request = WxCpMailScheduleSendRequest.builder().to(to)
      .subject("日程").content("说明").schedule(schedule).build();
    when(cp.post("https://api.test/cgi-bin/exmail/app/compose_send",
      "{\"to\":{\"userids\":[\"member\"]},\"subject\":\"日程\",\"content\":\"说明\","
        + "\"schedule\":{\"schedule_id\":\"001\",\"method\":\"request\",\"start_time\":1700000000,"
        + "\"end_time\":1700000300,\"reminders\":{\"is_remind\":1,\"is_repeat\":1,\"is_custom_repeat\":1,"
        + "\"repeat_type\":5,\"repeat_day_of_month\":[1,15],\"repeat_month_of_year\":[12]}}}"))
      .thenReturn("{\"errcode\":0}");
    assertTrue(service.mailScheduleSend(request).success());
    WxCpMailScheduleSendRequest copy = WxCpMailScheduleSendRequest.fromJson(request.toJson());
    assertEquals(copy.getSchedule().getReminders().getRepeatDayOfMonth(), asList("1", "15"));
  }

  @Test
  public void readLegacyScheduleIdAndSendCancellation() throws Exception {
    WxCpMailScheduleSendRequest request = WxCpMailScheduleSendRequest.fromJson(
      "{\"to\":{\"userids\":[\"member\"]},\"subject\":\"日程\",\"content\":\"取消\","
        + "\"schedule\":{\"is_remind\":\"001\",\"method\":\"cancel\",\"start_time\":1,\"end_time\":2}}");
    assertEquals(request.getSchedule().getScheduleId(), "001");
    when(cp.post("https://api.test/cgi-bin/exmail/app/compose_send",
      "{\"to\":{\"userids\":[\"member\"]},\"subject\":\"日程\",\"content\":\"取消\","
        + "\"schedule\":{\"schedule_id\":\"001\",\"method\":\"cancel\",\"start_time\":1,\"end_time\":2}}"))
      .thenReturn("{\"errcode\":0}");
    assertTrue(service.mailScheduleSend(request).success());
  }

  @Test
  public void mailMeetingSend() throws Exception {
    WxCpMailMeetingSendRequest.TO to = new WxCpMailMeetingSendRequest.TO();
    to.setUserIds(singletonList("member"));
    WxCpMailScheduleSendRequest.Schedule schedule = new WxCpMailScheduleSendRequest.Schedule();
    schedule.setStartTime(1700000000);
    schedule.setEndTime(1700000300);
    WxCpMailMeetingSendRequest.Meeting meeting = new WxCpMailMeetingSendRequest.Meeting();
    WxCpMailMeetingSendRequest.MeetingAdmins admins = new WxCpMailMeetingSendRequest.MeetingAdmins();
    admins.setUserIds(singletonList("member"));
    meeting.setMeetingAdmins(admins);
    WxCpMailMeetingSendRequest.Hosts hosts = new WxCpMailMeetingSendRequest.Hosts();
    hosts.setUserIds(singletonList("member"));
    meeting.setHosts(hosts);
    WxCpMailMeetingSendRequest.Option option = new WxCpMailMeetingSendRequest.Option();
    option.setEnableWaitingRoom(true);
    meeting.setOption(option);
    WxCpMailMeetingSendRequest request = WxCpMailMeetingSendRequest.builder().to(to).subject("会议")
      .content("说明").meeting(meeting).schedule(schedule).build();
    when(cp.post("https://api.test/cgi-bin/exmail/app/compose_send",
      "{\"to\":{\"userids\":[\"member\"]},\"subject\":\"会议\",\"content\":\"说明\","
        + "\"meeting\":{\"option\":{\"enable_waiting_room\":true},\"hosts\":{\"userids\":[\"member\"]},"
        + "\"meeting_admins\":{\"userids\":[\"member\"]}},\"schedule\":{\"start_time\":1700000000,\"end_time\":1700000300}}"))
      .thenReturn("{\"errcode\":0}");
    assertTrue(service.mailMeetingSend(request).success());
    WxCpMailMeetingSendRequest legacy = new WxCpMailMeetingSendRequest(to, null, null, "会议", "说明",
      null, null, null, meeting);
    legacy.setSchedule(schedule);
    assertEquals(legacy.toJson(), request.toJson());
  }
}
