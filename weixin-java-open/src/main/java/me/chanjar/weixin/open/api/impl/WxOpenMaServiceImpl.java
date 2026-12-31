package me.chanjar.weixin.open.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxMaAuditMediaUploadResult;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaUploadAuthMaterialResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants;
import cn.binarywang.wx.miniapp.executor.UploadAuthMaterialRequestExecutor;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.*;
import me.chanjar.weixin.open.bean.ma.WxMaPrefetchDomain;
import me.chanjar.weixin.open.bean.ma.WxMaQrcodeParam;
import me.chanjar.weixin.open.bean.ma.WxMaScheme;
import me.chanjar.weixin.open.bean.ma.WxOpenMaAppealMaterial;
import me.chanjar.weixin.open.bean.ma.WxOpenMaFetchSource;
import me.chanjar.weixin.open.bean.message.WxOpenMaSubmitAuditMessage;
import me.chanjar.weixin.open.bean.message.WxOpenMaVerifyBetaWeappMessage;
import me.chanjar.weixin.open.bean.result.*;
import me.chanjar.weixin.open.executor.MaQrCodeRequestExecutor;

import java.io.File;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

/**
 * <pre>
 *     增加开放平台代小程序管理服务能力
 *     说明：这里让这个服务公开便于调用者模拟本地测试服务
 * </pre>
 *
 * @author <a href="https://github.com/007gzs">007</a>
 * @author yqx
 * created on  2018-09-12
 */
public class WxOpenMaServiceImpl extends WxMaServiceImpl implements WxOpenMaService {
  private static final String ACTION = "action";
  private static final String ACTION_GET = "get";
  private final WxOpenComponentService wxOpenComponentService;
  private final WxMaConfig wxMaConfig;
  private final String appId;
  @Getter
  private final WxOpenMaBasicService basicService;
  @Getter
  private final WxOpenMaAuthService authService;
  @Getter
  private final WxOpenMaIcpService icpService;
  @Getter
  private final WxOpenMaPrivacyService privacyService;
  @Getter
  private final WxOpenMaShoppingOrdersService shoppingOrdersService;
  @Getter
  private final WxOpenMaEmbeddedService embeddedService;
  @Getter
  private final WxOpenMaAuthAndIcpService authAndIcpService;
  @Getter
  private final WxOpenMaTcbService tcbService;

  public WxOpenMaServiceImpl(WxOpenComponentService wxOpenComponentService, String appId, WxMaConfig wxMaConfig) {
    this.wxOpenComponentService = wxOpenComponentService;
    this.appId = appId;
    this.wxMaConfig = wxMaConfig;
    this.basicService = new WxOpenMaBasicServiceImpl(this, wxOpenComponentService);
    this.authService = new WxOpenMaAuthServiceImpl(this);
    this.icpService = new WxOpenMaIcpServiceImpl(this);
    this.privacyService = new WxOpenMaPrivacyServiceImpl(this);
    this.shoppingOrdersService = new WxOpenMaShoppingOrdersServiceImpl(this);
    this.embeddedService = new WxOpenMaEmbeddedServiceImpl(this);
    this.authAndIcpService = new WxOpenMaAuthAndIcpServiceImpl(this);
    this.tcbService = new WxOpenMaTcbServiceImpl(this);
    initHttp();
  }

  @Override
  public WxMaJscode2SessionResult jsCode2SessionInfo(String jsCode) throws WxErrorException {
    return wxOpenComponentService.miniappJscode2Session(appId, jsCode);
  }

  @Override
  public WxMaConfig getWxMaConfig() {
    return wxMaConfig;
  }

  @Override
  public String getAccessToken(boolean forceRefresh) throws WxErrorException {
    return wxOpenComponentService.getAuthorizerAccessToken(appId, forceRefresh);
  }

  @Override
  public WxOpenMaDomainResult getDomain() throws WxErrorException {
    return modifyDomain(ACTION_GET, null, null, null,
      null, null, null);
  }

  @Override
  public WxOpenMaDomainResult modifyDomain(String action, List<String> requestDomains, List<String> wsRequestDomains,
                                           List<String> uploadDomains, List<String> downloadDomains,
                                           List<String> udpDomains, List<String> tcpDomains) throws WxErrorException {
    if (StringUtils.isBlank(action)) {
      throw new IllegalArgumentException("action 不能为空");
    }
    JsonObject requestJson = new JsonObject();
    requestJson.addProperty(ACTION, action);
    if (!ACTION_GET.equals(action)) {
      requestJson.add("requestdomain", toJsonArray(requestDomains));
      requestJson.add("wsrequestdomain", toJsonArray(wsRequestDomains));
      requestJson.add("uploaddomain", toJsonArray(uploadDomains));
      requestJson.add("downloaddomain", toJsonArray(downloadDomains));
      requestJson.add("udpdomain", toJsonArray(udpDomains));
      requestJson.add("tcpdomain", toJsonArray(tcpDomains));
    }

    String response = post(API_MODIFY_DOMAIN, GSON.toJson(requestJson));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaDomainResult.class);
  }

  @Override
  public WxOpenMaDomainResult modifyDomainDirectly(String action, List<String> requestDomains, List<String> wsRequestDomains,
                                                   List<String> uploadDomains, List<String> downloadDomains,
                                                   List<String> udpDomains, List<String> tcpDomains) throws WxErrorException {
    if (StringUtils.isBlank(action)) {
      throw new IllegalArgumentException("action 不能为空");
    }
    JsonObject requestJson = new JsonObject();
    requestJson.addProperty(ACTION, action);
    if (!ACTION_GET.equals(action)) {
      requestJson.add("requestdomain", toJsonArray(requestDomains));
      requestJson.add("wsrequestdomain", toJsonArray(wsRequestDomains));
      requestJson.add("uploaddomain", toJsonArray(uploadDomains));
      requestJson.add("downloaddomain", toJsonArray(downloadDomains));
      requestJson.add("udpdomain", toJsonArray(udpDomains));
      requestJson.add("tcpdomain", toJsonArray(tcpDomains));
    }

    String response = post(API_MODIFY_DOMAIN_DIRECTLY, GSON.toJson(requestJson));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaDomainResult.class);
  }

  @Override
  public String getWebViewDomain() throws WxErrorException {
    return setWebViewDomain(ACTION_GET, null);
  }

  @Override
  public WxOpenMaWebDomainResult getWebViewDomainInfo() throws WxErrorException {
    return setWebViewDomainInfo(ACTION_GET, null);
  }

  @Override
  public String setWebViewDomain(String action, List<String> domainList) throws WxErrorException {
    JsonObject requestJson = new JsonObject();
    if (StringUtils.isNotBlank(action)) {
      requestJson.addProperty(ACTION, action);
      if (!ACTION_GET.equals(action)) {
        requestJson.add("webviewdomain", toJsonArray(domainList));
      }
    } else if (domainList != null) {
      requestJson.add("webviewdomain", toJsonArray(domainList));
    }
    return post(API_SET_WEBVIEW_DOMAIN, GSON.toJson(requestJson));
  }


  @Override
  public WxOpenMaWebDomainResult setWebViewDomainInfo(String action, List<String> domainList) throws WxErrorException {
    String response = this.setWebViewDomain(action, domainList);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaWebDomainResult.class);
  }

  @Override
  public String setWebViewDomainDirectly(String action, List<String> domainList) throws WxErrorException {
    if (StringUtils.isBlank(action)) {
      throw new IllegalArgumentException("action 不能为空");
    }
    JsonObject requestJson = new JsonObject();
    requestJson.addProperty(ACTION, action);
    if (!ACTION_GET.equals(action)) {
      requestJson.add("webviewdomain", toJsonArray(domainList));
    }
    return post(API_SET_WEBVIEW_DOMAIN_DIRECTLY, GSON.toJson(requestJson));
  }

  @Override
  public WxOpenMaWebDomainResult setWebViewDomainDirectlyInfo(String action, List<String> domainList) throws WxErrorException {
    String response = this.setWebViewDomainDirectly(action, domainList);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaWebDomainResult.class);
  }

  @Override
  public WxOpenMaDomainConfirmFileResult getWebviewDomainConfirmFile() throws WxErrorException {
    return postSensitive(API_GET_WEBVIEW_DOMAIN_CONFIRM_FILE, new JsonObject(), WxOpenMaDomainConfirmFileResult.class);
  }

  @Override
  public String getAccountBasicInfo() throws WxErrorException {
    return get(API_GET_ACCOUNT_BASICINFO, "");
  }


  @Override
  public WxOpenMaBindTesterResult bindTester(String wechatId) throws WxErrorException {
    if (StringUtils.isBlank(wechatId)) {
      throw new IllegalArgumentException("wechatId 不能为空");
    }
    JsonObject paramJson = new JsonObject();
    paramJson.addProperty("wechatid", wechatId);
    return postSensitive(API_BIND_TESTER, paramJson, WxOpenMaBindTesterResult.class);
  }

  @Override
  public WxOpenResult unbindTester(String wechatId) throws WxErrorException {
    if (StringUtils.isBlank(wechatId)) {
      throw new IllegalArgumentException("wechatId 不能为空");
    }
    JsonObject paramJson = new JsonObject();
    paramJson.addProperty("wechatid", wechatId);
    return postSensitive(API_UNBIND_TESTER, paramJson, WxOpenResult.class);
  }

  @Override
  public WxOpenResult unbindTesterByUserStr(String userStr) throws WxErrorException {
    if (StringUtils.isBlank(userStr)) {
      throw new IllegalArgumentException("userStr 不能为空");
    }
    JsonObject paramJson = new JsonObject();
    paramJson.addProperty("userstr", userStr);
    return postSensitive(API_UNBIND_TESTER, paramJson, WxOpenResult.class);
  }

  @Override
  public WxOpenMaTesterListResult getTesterList() throws WxErrorException {
    JsonObject paramJson = new JsonObject();
    paramJson.addProperty(ACTION, "get_experiencer");
    return postSensitive(API_GET_TESTERLIST, paramJson, WxOpenMaTesterListResult.class);
  }

  @Override
  public WxOpenResult changeWxaSearchStatus(Integer status) throws WxErrorException {
    if (status == null || (status != 0 && status != 1)) {
      throw new IllegalArgumentException("status 只能为 0（可搜索）或 1（不可搜索）");
    }
    JsonObject paramJson = new JsonObject();
    paramJson.addProperty("status", status);
    String response = post(API_CHANGE_WXA_SEARCH_STATUS, GSON.toJson(paramJson));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaSearchStatusResult getWxaSearchStatus() throws WxErrorException {
    String response = get(API_GET_WXA_SEARCH_STATUS, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaSearchStatusResult.class);
  }

  @Override
  public WxOpenMaShowItemResult getShowWxaItem() throws WxErrorException {
    String response = get(API_GET_SHOW_WXA_ITEM, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaShowItemResult.class);
  }

  @Override
  public WxOpenResult updateShowWxaItem(Integer flag, String mpAppId) throws WxErrorException {
    if (flag == null || (flag != 0 && flag != 1)) {
      throw new IllegalArgumentException("wxa_subscribe_biz_flag 只能为 0（关闭）或 1（开启）");
    }
    if (flag == 1 && StringUtils.isBlank(mpAppId)) {
      throw new IllegalArgumentException("开启扫码关注组件时 mpAppId 不能为空");
    }
    JsonObject paramJson = new JsonObject();
    paramJson.addProperty("wxa_subscribe_biz_flag", flag);
    if (StringUtils.isNotBlank(mpAppId)) {
      paramJson.addProperty("appid", mpAppId);
    }
    String response = post(API_UPDATE_SHOW_WXA_ITEM, GSON.toJson(paramJson));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult codeCommit(Long templateId, String userVersion, String userDesc, Object extJsonObject) throws WxErrorException {
    JsonObject params = codeCommitParams(templateId, userVersion, userDesc, extJsonObject);
    String response = post(API_CODE_COMMIT, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public File getTestQrcode(String pagePath, Map<String, String> params) throws WxErrorException {
    WxMaQrcodeParam qrcodeParam = WxMaQrcodeParam.create(pagePath);
    qrcodeParam.addPageParam(params);
    WxMaService wxMaService = this;
    return wxMaService.execute(MaQrCodeRequestExecutor.create(getRequestHttp()), API_TEST_QRCODE, qrcodeParam);
  }

  @Override
  public WxOpenResult verifyBetaWeapp(WxOpenMaVerifyBetaWeappMessage verifyBetaWeappMessage) throws WxErrorException {
    if (verifyBetaWeappMessage == null || verifyBetaWeappMessage.getVerifyInfo() == null) {
      throw new IllegalArgumentException("请提供有效的企业法人认证信息");
    }
    return postSensitiveJson(API_VERIFY_BETA_WEAPP, verifyBetaWeappMessage, WxOpenResult.class);
  }

  @Override
  public WxOpenMaVerifyBetaWeappResult verifyBetaWeappInfo(WxOpenMaVerifyBetaWeappMessage verifyBetaWeappMessage)
    throws WxErrorException {
    if (verifyBetaWeappMessage == null || verifyBetaWeappMessage.getVerifyInfo() == null) {
      throw new IllegalArgumentException("请提供有效的企业法人认证信息");
    }
    return postSensitiveJson(API_VERIFY_BETA_WEAPP, verifyBetaWeappMessage, WxOpenMaVerifyBetaWeappResult.class);
  }

  @Override
  public WxOpenResult setBetaWeappNickName(String name) throws WxErrorException {
    if (StringUtils.isBlank(name)) {
      throw new IllegalArgumentException("请提供有效的小程序名称");
    }
    JsonObject params = new JsonObject();
    params.addProperty("name", name);
    String response = post(API_SET_BETA_WEAPP_NICKNAME, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaCategoryListResult getCategoryList() throws WxErrorException {
    String response = get(API_GET_CATEGORY, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaCategoryListResult.class);
  }

  @Override
  public WxOpenMaPageListResult getPageList() throws WxErrorException {
    String response = get(API_GET_PAGE, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaPageListResult.class);
  }

  @Override
  public WxOpenMaSubmitAuditResult submitAudit(WxOpenMaSubmitAuditMessage submitAuditMessage) throws WxErrorException {
    if (submitAuditMessage == null) {
      throw new IllegalArgumentException("submitAuditMessage 不能为空");
    }
    if (submitAuditMessage.getItemList() != null && submitAuditMessage.getItemList().size() > 5) {
      throw new IllegalArgumentException("审核项 item_list 至多填写 5 项");
    }
    String response = post(API_SUBMIT_AUDIT, GSON.toJson(submitAuditMessage));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaSubmitAuditResult.class);
  }

  @Override
  public WxOpenMaQueryAuditResult getAuditStatus(Long auditId) throws WxErrorException {
    if (auditId == null) {
      throw new IllegalArgumentException("auditId 不能为空");
    }
    JsonObject params = new JsonObject();
    params.addProperty("auditid", auditId);
    String response = post(API_GET_AUDIT_STATUS, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaQueryAuditResult.class);
  }

  @Override
  public WxOpenMaQueryAuditResult getLatestAuditStatus() throws WxErrorException {
    String response = get(API_GET_LATEST_AUDIT_STATUS, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaQueryAuditResult.class);
  }

  @Override
  public WxOpenResult releaseAudited() throws WxErrorException {
    JsonObject params = new JsonObject();
    String response = post(API_RELEASE, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult changeVisitStatus(String action) throws WxErrorException {
    if (!"open".equals(action) && !"close".equals(action)) {
      throw new IllegalArgumentException("action 只能为 open 或 close");
    }
    JsonObject params = new JsonObject();
    params.addProperty(ACTION, action);
    String response = post(API_CHANGE_VISITSTATUS, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaVisitStatusResult getVisitStatus() throws WxErrorException {
    String responseContent = post(API_GET_VISITSTATUS, "{}");
    return WxOpenMaVisitStatusResult.fromJson(responseContent);
  }

  @Override
  public WxOpenResult revertCodeRelease() throws WxErrorException {
    String response = get(API_REVERT_CODE_RELEASE, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult revertCodeRelease(Integer appVersion) throws WxErrorException {
    String queryParam = appVersion == null ? null : "app_version=" + appVersion;
    String response = get(API_REVERT_CODE_RELEASE, queryParam);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaHistoryVersionResult getHistoryVersion() throws WxErrorException {
    String response = get(API_REVERT_CODE_RELEASE, "action=get_history_version");
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaHistoryVersionResult.class);
  }

  @Override
  public WxOpenResult undoCodeAudit() throws WxErrorException {
    String response = get(API_UNDO_CODE_AUDIT, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public String getSupportVersion() throws WxErrorException {
    JsonObject params = new JsonObject();
    return post(API_GET_WEAPP_SUPPORT_VERSION, GSON.toJson(params));
  }

  @Override
  public WxOpenMaWeappSupportVersionResult getSupportVersionInfo() throws WxErrorException {
    String response = this.getSupportVersion();
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaWeappSupportVersionResult.class);
  }

  @Override
  public String setSupportVersion(String version) throws WxErrorException {
    if (StringUtils.isBlank(version)) {
      throw new IllegalArgumentException("version 不能为空");
    }
    JsonObject params = new JsonObject();
    params.addProperty("version", version);
    return post(API_SET_WEAPP_SUPPORT_VERSION, GSON.toJson(params));
  }

  @Override
  public WxOpenResult setSupportVersionInfo(String version) throws WxErrorException {
    String response = this.setSupportVersion(version);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult grayRelease(Integer grayPercentage) throws WxErrorException {
    return grayRelease(grayPercentage, null, null);
  }

  @Override
  public WxOpenResult grayRelease(Integer grayPercentage, Boolean supportDebuggerFirst,
                                  Boolean supportExperiencerFirst) throws WxErrorException {
    JsonObject params = new JsonObject();
    params.addProperty("gray_percentage", grayPercentage);
    if (supportDebuggerFirst != null) {
      params.addProperty("support_debuger_first", supportDebuggerFirst);
    }
    if (supportExperiencerFirst != null) {
      params.addProperty("support_experiencer_first", supportExperiencerFirst);
    }
    String response = post(API_GRAY_RELEASE, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult revertGrayRelease() throws WxErrorException {
    String response = get(API_REVERT_GRAY_RELEASE, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaGrayReleasePlanResult getGrayReleasePlan() throws WxErrorException {
    String response = get(API_GET_GRAY_RELEASE_PLAN, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaGrayReleasePlanResult.class);
  }

  @Override
  public WxOpenMaGetCodePrivacyInfoResult getCodePrivacyInfo() throws WxErrorException {
    String response = get(API_GET_CODE_PRIVACY_INFO, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaGetCodePrivacyInfoResult.class);
  }

  @Override
  public WxOpenMaQueryQuotaResult queryQuota() throws WxErrorException {
    String response = get(API_QUERY_QUOTA, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaQueryQuotaResult.class);
  }

  @Override
  public Boolean speedAudit(Long auditId) throws WxErrorException {
    if (auditId == null) {
      throw new IllegalArgumentException("auditId 不能为空");
    }
    JsonObject params = new JsonObject();
    params.addProperty("auditid", auditId);
    String response = post(API_SPEED_AUDIT, GSON.toJson(params));
    WxOpenResult result = WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
    return result.isSuccess();
  }


  @Override
  public WxOpenResult addQrcodeJump(WxQrcodeJumpRule wxQrcodeJumpRule) throws WxErrorException {
    if (wxQrcodeJumpRule == null) {
      throw new IllegalArgumentException("wxQrcodeJumpRule 不能为空");
    }
    String response = post(API_QRCODE_JUMP_ADD, GSON.toJson(wxQrcodeJumpRule));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxGetQrcodeJumpResult getQrcodeJump() throws WxErrorException {
    String response = post(API_QRCODE_JUMP_GET, "{}");
    return WxMaGsonBuilder.create().fromJson(response, WxGetQrcodeJumpResult.class);
  }

  @Override
  public WxGetQrcodeJumpResult getQrcodeJump(String appId, Integer getType, List<String> prefixList,
                                             Integer pageNum, Integer pageSize) throws WxErrorException {
    JsonObject params = new JsonObject();
    if (StringUtils.isNotBlank(appId)) {
      params.addProperty("appid", appId);
    }
    if (getType != null) {
      params.addProperty("get_type", getType);
    }
    if (prefixList != null && !prefixList.isEmpty()) {
      if (prefixList.size() > 200) {
        throw new IllegalArgumentException("prefix_list 最多传 200 个前缀");
      }
      params.add("prefix_list", toJsonArray(prefixList));
    }
    if (pageNum != null) {
      params.addProperty("page_num", pageNum);
    }
    if (pageSize != null) {
      params.addProperty("page_size", pageSize);
    }
    String response = post(API_QRCODE_JUMP_GET, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxGetQrcodeJumpResult.class);
  }

  @Override
  public WxDownlooadQrcodeJumpResult downloadQrcodeJump() throws WxErrorException {
    return postSensitive(API_QRCODE_JUMP_DOWNLOAD, new JsonObject(), WxDownlooadQrcodeJumpResult.class);
  }

  @Override
  public WxOpenResult deleteQrcodeJump(String prefix) throws WxErrorException {
    return deleteQrcodeJump(prefix, null);
  }

  @Override
  public WxOpenResult deleteQrcodeJump(String prefix, String appId) throws WxErrorException {
    if (StringUtils.isBlank(prefix)) {
      throw new IllegalArgumentException("prefix 不能为空");
    }
    JsonObject params = new JsonObject();
    params.addProperty("prefix", prefix);
    if (StringUtils.isNotBlank(appId)) {
      params.addProperty("appid", appId);
    }
    String response = post(API_QRCODE_JUMP_DELETE, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult publishQrcodeJump(String prefix) throws WxErrorException {
    if (StringUtils.isBlank(prefix)) {
      throw new IllegalArgumentException("prefix 不能为空");
    }
    JsonObject params = new JsonObject();
    params.addProperty("prefix", prefix);
    String response = post(API_QRCODE_JUMP_PUBLISH, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxMaScheme generateMaScheme(String jumpWxaPath, String jumpWxaQuery, Boolean isExpire, Long expireTime) throws WxErrorException {
    JsonObject jumpWxa = null;
    if (jumpWxaPath != null && jumpWxaQuery != null) {
      jumpWxa = new JsonObject();
      jumpWxa.addProperty("path", jumpWxaPath);
      jumpWxa.addProperty("query", jumpWxaQuery);
    }

    JsonObject params = new JsonObject();
    if (jumpWxa != null) {
      params.add("jump_wxa", jumpWxa);
    }
    if (isExpire != null) {
      params.addProperty("is_expire", isExpire);
    }
    if (expireTime != null) {
      params.addProperty("expire_time", expireTime);
    }

    Gson gson = new GsonBuilder().disableHtmlEscaping().create();

    String response = post(API_GENERATE_SCHEME, gson.toJson(params));

    return WxMaGsonBuilder.create().fromJson(response, WxMaScheme.class);
  }

  @Override
  public WxOpenResult registerShopComponent() throws WxErrorException {
    JsonObject params = new JsonObject();
    String response = post(API_REGISTER_SHOP_COMPONENT, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxMaAuditMediaUploadResult uploadMedia(File file) throws WxErrorException {
    if (file == null) {
      throw new IllegalArgumentException("上传素材 file 不能为空");
    }
    CommonUploadParam param = CommonUploadParam.fromFile("media", file);
    String result = upload(API_AUDIT_UPLOAD_MEDIA, param);
    return WxMaAuditMediaUploadResult.fromJson(result);
  }

  private JsonArray toJsonArray(List<String> strList) {
    JsonArray jsonArray = new JsonArray();
    if (strList != null && !strList.isEmpty()) {
      for (String str : strList) {
        jsonArray.add(str);
      }
    }
    return jsonArray;
  }

  @Override
  public WxOpenVersioninfoResult getVersionInfo() throws WxErrorException {
    JsonObject params = new JsonObject();
    String response = post(API_GET_VERSION_INFO, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenVersioninfoResult.class);
  }

  @Override
  public WxOpenResult setPrefetchDomain(WxMaPrefetchDomain domain) throws WxErrorException {
    if (domain == null) {
      throw new IllegalArgumentException("domain 不能为空");
    }
    String response = post(API_WX_SET_PREFETCH_DOMAIN, GSON.toJson(domain));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaPrefetchDomainResult getPrefetchDomain() throws WxErrorException {
    String response = get(API_GET_PREFETCH_DOMAIN, null);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaPrefetchDomainResult.class);
  }

  @Override
  public WxOpenMaApplyLiveInfoResult applyLiveInfo() throws WxErrorException {
    JsonObject params = new JsonObject();
    params.addProperty(ACTION, "apply");
    String response = post(API_WX_APPLY_LIVE_INFO, GSON.toJson(params));
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaApplyLiveInfoResult.class);
  }

  @Override
  public WxMaUploadAuthMaterialResult uploadAuthMaterial(File file) throws WxErrorException {
    return (WxMaUploadAuthMaterialResult) this.execute(UploadAuthMaterialRequestExecutor.create(getRequestHttp()), API_UPLOAD_AUTH_MATERIAL, file);
  }

  @Override
  public WxOpenResult setAiAgentConfig(Boolean aiGuiSwitch, Boolean selfAccessSwitch, Boolean autoMcpSwitch)
    throws WxErrorException {
    JsonObject params = new JsonObject();
    if (aiGuiSwitch != null) {
      params.addProperty("ai_gui_switch", aiGuiSwitch ? 1 : 0);
    }
    if (selfAccessSwitch != null) {
      params.addProperty("self_access_switch", selfAccessSwitch ? 1 : 0);
    }
    if (autoMcpSwitch != null) {
      params.addProperty("auto_mcp_switch", autoMcpSwitch ? 1 : 0);
    }
    return WxOpenResult.fromJson(post(API_SET_AI_AGENT_CONFIG, params.toString()));
  }

  @Override
  public WxOpenMaAiAgentConfigResult getAiAgentConfig() throws WxErrorException {
    String response = post(API_GET_AI_AGENT_CONFIG, "{}");
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaAiAgentConfigResult.class);
  }

  @Override
  protected boolean isSensitiveRequest(String uri) {
    return super.isSensitiveRequest(uri)
      || uri.startsWith("https://api.weixin.qq.com/wedata/")
      || API_GET_ILLEGAL_RECORDS.equals(uri) || API_CREATE_APPEAL.equals(uri) || API_GET_APPEAL_RECORDS.equals(uri)
      || API_FETCH_DATA_SETTING.equals(uri)
      || uri.startsWith(API_FAST_NORMALIZE_BETA_WEAPP + "?")
      || API_CODE_COMMIT.equals(uri) || uri.startsWith(API_GET_ASYNC_COMMIT_RESULT + "?")
      || API_VERIFY_BETA_WEAPP.equals(uri) || uri.startsWith(API_VERIFY_BETA_WEAPP + "?")
      || WxOpenMaBasicService.OPEN_COMPONENT_REBIND_ADMIN.equals(uri)
      || uri.startsWith(WxOpenMaBasicService.OPEN_COMPONENT_REBIND_ADMIN + "?")
      || WxOpenMaBasicService.OPEN_GET_ACCOUNT_BASIC_INFO.equals(uri)
      || uri.startsWith(WxOpenMaBasicService.OPEN_GET_ACCOUNT_BASIC_INFO + "?")
      || WxOpenMaBasicService.OPEN_SET_NICKNAME.equals(uri)
      || uri.startsWith(WxOpenMaBasicService.OPEN_SET_NICKNAME + "?")
      || WxOpenMaBasicService.OPEN_GET_ORDER_PATH_INFO.equals(uri)
      || uri.startsWith(WxOpenMaBasicService.OPEN_GET_ORDER_PATH_INFO + "?")
      || API_BIND_TESTER.equals(uri) || uri.startsWith(API_BIND_TESTER + "?")
      || API_GET_TESTERLIST.equals(uri) || uri.startsWith(API_GET_TESTERLIST + "?")
      || API_UNBIND_TESTER.equals(uri) || uri.startsWith(API_UNBIND_TESTER + "?")
      || API_QRCODE_JUMP_DOWNLOAD.equals(uri) || uri.startsWith(API_QRCODE_JUMP_DOWNLOAD + "?")
      || API_GET_WEBVIEW_DOMAIN_CONFIRM_FILE.equals(uri)
      || uri.startsWith(API_GET_WEBVIEW_DOMAIN_CONFIRM_FILE + "?")
      || WxOpenMaPrivacyService.OPEN_SET_PRIVACY_SETTING.equals(uri)
      || uri.startsWith(WxOpenMaPrivacyService.OPEN_SET_PRIVACY_SETTING + "?")
      || WxOpenMaPrivacyService.OPEN_GET_PRIVACY_SETTING.equals(uri)
      || uri.startsWith(WxOpenMaPrivacyService.OPEN_GET_PRIVACY_SETTING + "?")
      || WxOpenMaPrivacyService.OPEN_UPLOAD_PRIVACY_FILE.equals(uri)
      || uri.startsWith(WxOpenMaPrivacyService.OPEN_UPLOAD_PRIVACY_FILE + "?")
      || WxOpenMaPrivacyService.GET_PRIVATE_INTERFACE.equals(uri)
      || uri.startsWith(WxOpenMaPrivacyService.GET_PRIVATE_INTERFACE + "?")
      || WxOpenMaPrivacyService.APPLY_PRIVATE_INTERFACE.equals(uri)
      || uri.startsWith(WxOpenMaPrivacyService.APPLY_PRIVATE_INTERFACE + "?")
      || WxOpenMaAuthService.OPEN_MA_AUTH_SUBMIT.equals(uri)
      || uri.startsWith(WxOpenMaAuthService.OPEN_MA_AUTH_SUBMIT + "?")
      || WxOpenMaAuthService.OPEN_MA_AUTH_QUERY.equals(uri)
      || uri.startsWith(WxOpenMaAuthService.OPEN_MA_AUTH_QUERY + "?")
      || WxOpenMaAuthService.OPEN_MA_AUTH_UPLOAD.equals(uri)
      || uri.startsWith(WxOpenMaAuthService.OPEN_MA_AUTH_UPLOAD + "?")
      || WxOpenMaAuthService.OPEN_MA_AUTH_RESUBMIT.equals(uri)
      || uri.startsWith(WxOpenMaAuthService.OPEN_MA_AUTH_RESUBMIT + "?")
      || WxOpenMaAuthService.OPEN_MA_AUTH_IDENTITY.equals(uri)
      || uri.startsWith(WxOpenMaAuthService.OPEN_MA_AUTH_IDENTITY + "?")
      || WxOpenMaAuthAndIcpService.QUERY_AUTH_AND_ICP.equals(uri)
      || uri.startsWith(WxOpenMaAuthAndIcpService.QUERY_AUTH_AND_ICP + "?")
      || WxOpenMaAuthAndIcpService.SUBMIT_AUTH_AND_ICP.equals(uri)
      || uri.startsWith(WxOpenMaAuthAndIcpService.SUBMIT_AUTH_AND_ICP + "?")
      || WxOpenMaIcpService.QUERY_ICP_VERIFY_TASK.equals(uri)
      || uri.startsWith(WxOpenMaIcpService.QUERY_ICP_VERIFY_TASK + "?")
      || WxOpenMaIcpService.CREATE_ICP_VERIFY_TASK.equals(uri)
      || uri.startsWith(WxOpenMaIcpService.CREATE_ICP_VERIFY_TASK + "?")
      || WxOpenMaIcpService.UPLOAD_ICP_MEDIA.equals(uri)
      || uri.startsWith(WxOpenMaIcpService.UPLOAD_ICP_MEDIA + "?")
      || WxOpenMaIcpService.CANCEL_APPLY_ICP_FILING.equals(uri)
      || uri.startsWith(WxOpenMaIcpService.CANCEL_APPLY_ICP_FILING + "?")
      || WxOpenMaIcpService.APPLY_ICP_FILING.equals(uri)
      || uri.startsWith(WxOpenMaIcpService.APPLY_ICP_FILING + "?")
      || WxOpenMaIcpService.CANCEL_ICP_FILING.equals(uri)
      || uri.startsWith(WxOpenMaIcpService.CANCEL_ICP_FILING + "?")
      || WxOpenMaIcpService.GET_ICP_ENTRANCE_INFO.equals(uri)
      || uri.startsWith(WxOpenMaIcpService.GET_ICP_ENTRANCE_INFO + "?")
      || WxOpenMaIcpService.GET_ONLINE_ICP_ORDER.equals(uri)
      || uri.startsWith(WxOpenMaIcpService.GET_ONLINE_ICP_ORDER + "?")
      || WxOpenMaIcpService.GET_ICP_MEDIA.equals(uri)
      || uri.startsWith(WxOpenMaIcpService.GET_ICP_MEDIA + "?")
      || WxOpenMaTcbService.API_CHECK_MOBILE.equals(uri)
      || uri.startsWith(WxOpenMaTcbService.API_CHECK_MOBILE + "?")
      || WxOpenMaTcbService.API_SET_CALLBACK_CONFIG.equals(uri)
      || uri.startsWith(WxOpenMaTcbService.API_SET_CALLBACK_CONFIG + "?")
      || WxOpenMaTcbService.API_GET_CALLBACK_CONFIG.equals(uri)
      || uri.startsWith(WxOpenMaTcbService.API_GET_CALLBACK_CONFIG + "?")
      || WxOpenMaTcbService.API_GET_CODE_SECRET.equals(uri)
      || uri.startsWith(WxOpenMaTcbService.API_GET_CODE_SECRET + "?")
      || WxOpenMaTcbService.API_GET_UPLOAD_SIGNATURE.equals(uri)
      || uri.startsWith(WxOpenMaTcbService.API_GET_UPLOAD_SIGNATURE + "?")
      || WxOpenMaTcbService.API_DOWNLOAD_FUNCTION.equals(uri)
      || uri.startsWith(WxOpenMaTcbService.API_DOWNLOAD_FUNCTION + "?")
      || WxOpenMaTcbService.API_UPLOAD_FUNC_CONFIG.equals(uri)
      || uri.startsWith(WxOpenMaTcbService.API_UPLOAD_FUNC_CONFIG + "?")
      || WxOpenMaTcbService.API_GET_FUNC_CONFIG.equals(uri)
      || uri.startsWith(WxOpenMaTcbService.API_GET_FUNC_CONFIG + "?")
      || WxOpenMaTcbService.API_WX_PAY_LIST.equals(uri)
      || uri.startsWith(WxOpenMaTcbService.API_WX_PAY_LIST + "?")
      || WxOpenMaTcbService.API_WX_PAY_OPEN_AUTH.equals(uri)
      || uri.startsWith(WxOpenMaTcbService.API_WX_PAY_OPEN_AUTH + "?")
      || WxMaApiUrlConstants.OpenApi.GET_RID_INFO.equals(uri)
      || uri.startsWith(WxMaApiUrlConstants.OpenApi.GET_RID_INFO + "?");
  }

  private <T extends WxOpenResult> T postSensitive(String url, JsonObject body, Class<T> resultType)
    throws WxErrorException {
    return postSensitiveJson(url, body, resultType);
  }

  private <T extends WxOpenResult> T postSensitiveJson(String url, Object body, Class<T> resultType)
    throws WxErrorException {
    try {
      String response = post(url, GSON.toJson(body));
      return WxMaGsonBuilder.create().fromJson(response, resultType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private JsonObject codeCommitParams(Long templateId, String userVersion, String userDesc, Object extJsonObject) {
    JsonObject params = new JsonObject();
    params.addProperty("template_id", templateId);
    params.addProperty("user_version", userVersion);
    params.addProperty("user_desc", userDesc);
    //注意：ext_json必须是字符串类型
    params.addProperty("ext_json", GSON.toJson(extJsonObject));
    return params;
  }

  @Override
  public WxOpenMaAsyncCommitResult codeCommitAsync(Long templateId, String userVersion, String userDesc,
                                            Object extJsonObject) throws WxErrorException {
    JsonObject params = codeCommitParams(templateId, userVersion, userDesc, extJsonObject);
    params.addProperty("async", 1);
    return postSensitive(API_CODE_COMMIT, params, WxOpenMaAsyncCommitResult.class);
  }

  @Override
  public WxOpenMaAsyncCommitResult getAsyncCommitResult(String taskId) throws WxErrorException {
    String url = API_GET_ASYNC_COMMIT_RESULT + "?task_id=" + SensitiveRequestUtils.encodeQueryValue(taskId);
    return postSensitive(url, new JsonObject(), WxOpenMaAsyncCommitResult.class);
  }

  @Override
  public WxOpenMaEffectiveDomainResult getEffectiveDomain() throws WxErrorException {
    return WxMaGsonBuilder.create().fromJson(post(API_GET_EFFECTIVE_DOMAIN, "{}"), WxOpenMaEffectiveDomainResult.class);
  }

  @Override
  public WxOpenMaEffectiveWebViewDomainResult getEffectiveWebViewDomain() throws WxErrorException {
    return WxMaGsonBuilder.create().fromJson(post(API_GET_EFFECTIVE_WEBVIEW_DOMAIN, "{}"), WxOpenMaEffectiveWebViewDomainResult.class);
  }

  @Override
  public WxOpenMaBetaUpgradeResult createBetaUpgradeTask(String componentPhone) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("component_phone", componentPhone);
    body.addProperty("new_version", true);
    return postSensitive(API_FAST_NORMALIZE_BETA_WEAPP + "?action=createtask", body, WxOpenMaBetaUpgradeResult.class);
  }

  @Override
  public WxOpenMaBetaUpgradeResult queryBetaUpgradeTask(String taskId) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("taskid", taskId);
    body.addProperty("new_version", true);
    return postSensitive(API_FAST_NORMALIZE_BETA_WEAPP + "?action=query", body, WxOpenMaBetaUpgradeResult.class);
  }

  @Override
  public WxOpenMaSameEntityResult getBindOpenAccountEntity() throws WxErrorException {
    return WxMaGsonBuilder.create().fromJson(get(API_GET_SAME_ENTITY, null), WxOpenMaSameEntityResult.class);
  }

  @Override
  public WxOpenMaMpLinkResult getMpLinksForShow(int page, int num) throws WxErrorException {
    if (page < 0 || num < 1 || num > 20) {
      throw new IllegalArgumentException("页码从 0 开始，每页 1 至 20 条");
    }
    String response = get(API_GET_MP_LINK_FOR_SHOW, "page=" + page + "&num=" + num);
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaMpLinkResult.class);
  }

  @Override
  public WxOpenResult openLogisticsMessage() throws WxErrorException {
    return WxOpenResult.fromJson(post(API_OPEN_LOGISTICS_MESSAGE, "{}"));
  }

  @Override
  public WxOpenResult openLogisticsReturn() throws WxErrorException {
    return WxOpenResult.fromJson(post(API_OPEN_LOGISTICS_RETURN, "{}"));
  }

  @Override
  public WxOpenResult openLogisticsQueryPlugin() throws WxErrorException {
    return WxOpenResult.fromJson(post(API_OPEN_LOGISTICS_QUERY_PLUGIN, "{}"));
  }

  @Override
  public WxOpenMaFetchDataSettingResult getFetchDataSetting() throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty(ACTION, ACTION_GET);
    return postSensitive(API_FETCH_DATA_SETTING, body, WxOpenMaFetchDataSettingResult.class);
  }

  @Override
  public WxOpenResult setPreFetch(boolean enabled, WxOpenMaFetchSource source) throws WxErrorException {
    return setFetchData("pre", enabled, source);
  }

  @Override
  public WxOpenResult setPeriodFetch(boolean enabled, WxOpenMaFetchSource source) throws WxErrorException {
    return setFetchData("period", enabled, source);
  }

  private WxOpenResult setFetchData(String mode, boolean enabled, WxOpenMaFetchSource source) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty(ACTION, "set_" + mode + "_fetch");
    body.addProperty("is_" + mode + "_fetch_open", enabled);
    if (source.getUrl() != null) {
      body.addProperty(mode + "_fetch_type", 0);
      body.addProperty(mode + "_fetch_url", source.getUrl());
    } else {
      body.addProperty(mode + "_fetch_type", 1);
      body.addProperty(mode + "_env", source.getEnv());
      body.addProperty(mode + "_function_name", source.getFunctionName());
    }
    return postSensitive(API_FETCH_DATA_SETTING, body, WxOpenResult.class);
  }

  @Override
  public WxOpenMaIllegalRecordsResult getIllegalRecords(Long startTime, Long endTime) throws WxErrorException {
    JsonObject body = new JsonObject();
    if (startTime != null) {
      body.addProperty("start_time", startTime);
    }
    if (endTime != null) {
      body.addProperty("end_time", endTime);
    }
    return postSensitive(API_GET_ILLEGAL_RECORDS, body, WxOpenMaIllegalRecordsResult.class);
  }

  @Override
  public WxOpenResult createAppeal(String illegalRecordId, List<WxOpenMaAppealMaterial> materials) throws WxErrorException {
    if (StringUtils.isBlank(illegalRecordId) || materials == null || materials.isEmpty()) {
      throw new IllegalArgumentException("请提供违规记录 ID 和申诉材料");
    }
    for (WxOpenMaAppealMaterial material : materials) {
      if (material == null || StringUtils.isBlank(material.getReason()) || material.getProofMaterialIds() == null
        || material.getProofMaterialIds().isEmpty() || material.getProofMaterialIds().stream().anyMatch(StringUtils::isBlank)) {
        throw new IllegalArgumentException("每项申诉材料均需提供理由和临时素材 ID");
      }
    }
    JsonObject body = new JsonObject();
    body.addProperty("illegal_record_id", illegalRecordId);
    body.add("appeal_materials", GSON.toJsonTree(materials));
    return postSensitive(API_CREATE_APPEAL, body, WxOpenResult.class);
  }

  @Override
  public WxOpenMaAppealRecordsResult getAppealRecords(String illegalRecordId) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("illegal_record_id", illegalRecordId);
    return postSensitive(API_GET_APPEAL_RECORDS, body, WxOpenMaAppealRecordsResult.class);
  }

  @Override
  public WxOpenWeDataPermissionsResult getWeDataPermissions() throws WxErrorException {
    return postSensitive(API_WE_DATA_GET_PERM_LIST, new JsonObject(), WxOpenWeDataPermissionsResult.class);
  }

  @Override
  public WxOpenResult setWeDataUserPermissions(String uid, List<WxOpenWeDataPermission> permissions) throws WxErrorException {
    if (StringUtils.isBlank(uid) || permissions == null
      || permissions.stream().anyMatch(item -> item == null || StringUtils.isBlank(item.getPermId()))) {
      throw new IllegalArgumentException("请提供用户标识、权限集列表和有效的权限集 ID");
    }
    JsonObject body = new JsonObject();
    body.addProperty("uid", uid);
    body.add("perm", GSON.toJsonTree(permissions));
    return postSensitive(API_WE_DATA_SET_USER_PERM, body, WxOpenResult.class);
  }

  @Override
  public WxOpenWeDataBindingsResult getWeDataBindings() throws WxErrorException {
    return postSensitive(API_WE_DATA_QUERY_BIND_LIST, new JsonObject(), WxOpenWeDataBindingsResult.class);
  }

  @Override
  public WxOpenResult unbindWeDataUser(String uid) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("uid", uid);
    return postSensitive(API_WE_DATA_UNBIND_USER, body, WxOpenResult.class);
  }

  @Override
  public WxOpenWeDataLoginResult getWeDataLoginUrl(String userSession, String uid, String clientIp, String userAgent) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("user_session", userSession);
    body.addProperty("uid", uid);
    body.addProperty("client_ip", clientIp);
    body.addProperty("user_agent", userAgent);
    return postSensitive(API_WE_DATA_LOGIN, body, WxOpenWeDataLoginResult.class);
  }

  @Override
  public WxOpenMaAmsCheckOpenResult checkCanOpenPublisher() throws WxErrorException {
    String response = post(API_OPERATION_AMS + "?action=agency_check_can_open_publisher", "{}");
    return WxMaGsonBuilder.create().fromJson(response, WxOpenMaAmsCheckOpenResult.class);
  }
}
