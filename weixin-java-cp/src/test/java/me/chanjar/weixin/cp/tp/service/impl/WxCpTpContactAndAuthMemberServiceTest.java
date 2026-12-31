package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpTpContactBatchSearchRequest;
import me.chanjar.weixin.cp.bean.WxCpTpContactBatchSearchResp;
import me.chanjar.weixin.cp.bean.WxCpTpContactIdTranslateRequest;
import me.chanjar.weixin.cp.bean.WxCpTpContactIdTranslateResult;
import me.chanjar.weixin.cp.bean.WxCpTpContactSearch;
import me.chanjar.weixin.cp.bean.WxCpTpContactSearchResp;
import me.chanjar.weixin.cp.bean.WxCpTpContactSortRequest;
import me.chanjar.weixin.cp.bean.WxCpTpContactSortResult;
import me.chanjar.weixin.cp.bean.WxCpTpMemberAuthListResp;
import me.chanjar.weixin.cp.bean.WxCpTpSelectedTicketUserResp;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.tp.service.WxCpTpContactService;
import me.chanjar.weixin.cp.tp.service.WxCpTpUserService;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CHECK_MEMBER_AUTH;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CONTACT_BATCH_SEARCH;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CONTACT_ID_TRANSLATE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CONTACT_SORT;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.LIST_MEMBER_AUTH;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.LIST_SELECTED_TICKET_USER;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 第三方通讯录管理（批量搜索/转译/排序/成员授权）单元测试.
 */
public class WxCpTpContactAndAuthMemberServiceTest {

  private WxCpTpServiceApacheHttpClientImpl tpService;
  private WxCpTpDefaultConfigImpl configStorage;
  private WxCpTpContactService contactService;
  private WxCpTpUserService userService;

  @BeforeMethod
  public void setUp() throws WxErrorException {
    tpService = Mockito.mock(WxCpTpServiceApacheHttpClientImpl.class);
    configStorage = new WxCpTpDefaultConfigImpl();
    configStorage.updateAccessToken("ww1", "corp_tok", 7200);
    Mockito.when(tpService.getWxCpTpConfigStorage()).thenReturn(configStorage);
    Mockito.when(tpService.getWxCpProviderToken()).thenReturn("provider_tok");
    contactService = new WxCpTpContactServiceImpl(tpService);
    userService = new WxCpTpUserServiceImpl(tpService);
  }

  private String providerUrl(String path) {
    return configStorage.getApiUrl(path) + "?provider_access_token=provider_tok";
  }

  private String corpUrl(String path) {
    return configStorage.getApiUrl(path) + "?access_token=corp_tok";
  }

  @Test
  public void testContactSearchDismissUserAndBatchSearch() throws WxErrorException {
    WxCpTpContactSearch search = new WxCpTpContactSearch().setAuthCorpId("ww1").setQueryWord("zhang").setQueryRange(1);
    Assert.assertTrue(search.toJson().contains("\"query_range\":1"));
    Assert.assertFalse(search.toString().contains("zhang"));

    WxCpTpContactSearchResp searchResp = WxCpTpContactSearchResp.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"is_last\":true,\"query_result\":{\"user\":{\"userid\":[\"u_active_1\"],\"open_userid\":[\"open_active_1\"]},\"dismiss_user\":{\"userid\":[\"old_u1\"],\"open_userid\":[\"open_old_u1\"]}}}");
    Assert.assertEquals(searchResp.getQueryResult().getDismissUser().getUserid(), Collections.singletonList("old_u1"));
    String searchRespStr = searchResp.toString();
    Assert.assertFalse(searchRespStr.contains("u_active_1"));
    Assert.assertFalse(searchRespStr.contains("open_active_1"));
    Assert.assertFalse(searchRespStr.contains("old_u1"));
    Assert.assertFalse(searchRespStr.contains("open_old_u1"));

    WxCpTpContactBatchSearchRequest.QueryRequest queryReq = new WxCpTpContactBatchSearchRequest.QueryRequest()
      .setQueryWord("zhangsan").setQueryType(1).setQueryRange(1).setLimit(50);
    WxCpTpContactBatchSearchRequest batchReq = new WxCpTpContactBatchSearchRequest()
      .setAuthCorpId("ww1")
      .setAgentId(1001)
      .setQueryRequestList(Collections.singletonList(queryReq));
    Assert.assertFalse(queryReq.toString().contains("zhangsan"));
    Assert.assertFalse(batchReq.toString().contains("zhangsan"));
    Mockito.when(tpService.post(eq(providerUrl(CONTACT_BATCH_SEARCH)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"query_result_list\":[{\"query_request\":{\"query_word\":\"zhangsan\"},"
        + "\"query_result\":{\"user\":{\"userid\":[\"zhangsan_u\"]},\"dismiss_user\":{\"userid\":[\"lisi_u\"]}},\"is_last\":true}]}");

    WxCpTpContactBatchSearchResp batchResp = contactService.contactBatchSearch(batchReq);
    Assert.assertEquals(batchResp.getQueryResultList().size(), 1);
    Assert.assertEquals(batchResp.getQueryResultList().get(0).getQueryResult().getDismissUser().getUserid(),
      Collections.singletonList("lisi_u"));
    Assert.assertFalse(batchResp.toString().contains("zhangsan_u"));
    Assert.assertFalse(batchResp.toString().contains("lisi_u"));
    Assert.assertFalse(batchResp.getQueryResultList().get(0).toString().contains("zhangsan"));
    Assert.assertFalse(batchResp.getQueryResultList().get(0).toString().contains("lisi_u"));
  }

  @Test
  public void testIdTranslateAndContactSort() throws WxErrorException {
    WxCpTpContactIdTranslateRequest translateReq = new WxCpTpContactIdTranslateRequest()
      .setAuthCorpId("ww1")
      .setMediaIdList(Collections.singletonList("media1"))
      .setOutputFileName("手册")
      .setOutputFileFormat("pdf");
    Mockito.when(tpService.post(eq(providerUrl(CONTACT_ID_TRANSLATE)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"jobid\":\"job_trans_1\"}");
    WxCpTpContactIdTranslateResult translateResult = contactService.idTranslate(translateReq);
    Assert.assertEquals(translateResult.getJobId(), "job_trans_1");

    WxCpTpContactSortRequest sortReq = new WxCpTpContactSortRequest()
      .setAuthCorpId("ww1")
      .setUserIdList(Arrays.asList("zhangsan", "lisi"))
      .setSortOptions(Collections.singletonList(new WxCpTpContactSortRequest.SortOption().setSortField(0).setSortType(1)));
    Assert.assertFalse(sortReq.toString().contains("zhangsan"));
    Mockito.when(tpService.post(eq(providerUrl(CONTACT_SORT)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"useridlist\":[\"lisi\",\"zhangsan\"]}");
    WxCpTpContactSortResult sortResult = contactService.contactSort(sortReq);
    Assert.assertEquals(sortResult.getUserIdList(), Arrays.asList("lisi", "zhangsan"));
    Assert.assertFalse(sortResult.toString().contains("zhangsan"));
  }

  @Test
  public void testMemberAuthAndSelectedTicketUser() throws WxErrorException {
    Mockito.when(tpService.post(eq(corpUrl(LIST_MEMBER_AUTH)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"next_cursor\":\"c2\",\"member_auth_list\":[{\"open_userid\":\"wo1\"}]}");
    WxCpTpMemberAuthListResp authList = userService.listMemberAuth("ww1", null, 20);
    Assert.assertEquals(authList.getNextCursor(), "c2");
    Assert.assertEquals(authList.getMemberAuthList().get(0).getOpenUserId(), "wo1");
    Assert.assertFalse(authList.toString().contains("wo1"));
    Assert.assertFalse(authList.getMemberAuthList().get(0).toString().contains("wo1"));

    Mockito.when(tpService.post(eq(corpUrl(CHECK_MEMBER_AUTH)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"is_member_auth\":true}");
    Assert.assertTrue(userService.checkMemberAuth("ww1", "wo1"));

    Mockito.when(tpService.post(eq(corpUrl(LIST_SELECTED_TICKET_USER)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"operator_open_userid\":\"wo_op\","
        + "\"open_userid_list\":[\"wo1\"],\"unauth_open_userid_list\":[\"wo2\"],\"total\":2}");
    WxCpTpSelectedTicketUserResp ticketResp = userService.listSelectedTicketUser("ww1", "ticket_1");
    Assert.assertEquals(ticketResp.getOperatorOpenUserId(), "wo_op");
    Assert.assertEquals(ticketResp.getTotal(), Integer.valueOf(2));
    String ticketStr = ticketResp.toString();
    Assert.assertFalse(ticketStr.contains("wo_op"));
    Assert.assertFalse(ticketStr.contains("wo1"));
    Assert.assertFalse(ticketStr.contains("wo2"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectBlankSelectedTicket() throws WxErrorException {
    userService.listSelectedTicketUser("ww1", " ");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidBatchSearch() throws WxErrorException {
    contactService.contactBatchSearch(new WxCpTpContactBatchSearchRequest().setAuthCorpId("ww1"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidIdTranslate() throws WxErrorException {
    contactService.idTranslate(new WxCpTpContactIdTranslateRequest().setAuthCorpId("ww1"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidContactSort() throws WxErrorException {
    contactService.contactSort(new WxCpTpContactSortRequest().setAuthCorpId("ww1"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectBlankCheckMemberAuthOpenUserId() throws WxErrorException {
    userService.checkMemberAuth("ww1", " ");
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void testRejectBlankProviderTokenInContactService() throws WxErrorException {
    Mockito.when(tpService.getWxCpProviderToken()).thenReturn(" ");
    contactService.contactSort(new WxCpTpContactSortRequest()
      .setAuthCorpId("ww1")
      .setUserIdList(Collections.singletonList("u1")));
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void testRejectMissingCorpToken() throws WxErrorException {
    userService.listMemberAuth("ww_missing", null, 10);
  }
}
