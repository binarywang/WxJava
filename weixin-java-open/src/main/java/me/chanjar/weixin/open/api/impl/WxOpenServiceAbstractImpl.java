package me.chanjar.weixin.open.api.impl;

import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbDbService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbFileService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbScfService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbStaticStoreService;
import me.chanjar.weixin.open.api.WxOpenConfigStorage;
import me.chanjar.weixin.open.api.WxOpenMaBasicService;
import me.chanjar.weixin.open.api.WxOpenMpService;
import me.chanjar.weixin.open.api.WxOpenPcService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.api.WxOpenWmpfService;

import java.io.IOException;

/**
 * @author <a href="https://github.com/007gzs">007</a>
 */
@Slf4j
public abstract class WxOpenServiceAbstractImpl<H, P> implements WxOpenService, RequestHttp<H, P> {
  private WxOpenComponentService wxOpenComponentService = new WxOpenComponentServiceImpl(this);
  private WxOpenConfigStorage wxOpenConfigStorage;

  @Override
  public WxOpenComponentService getWxOpenComponentService() {
    return wxOpenComponentService;
  }

  @Override
  public WxOpenConfigStorage getWxOpenConfigStorage() {
    return wxOpenConfigStorage;
  }

  @Override
  public void setWxOpenConfigStorage(WxOpenConfigStorage wxOpenConfigStorage) {
    this.wxOpenConfigStorage = wxOpenConfigStorage;
    this.initHttp();
  }

  /**
   * 初始化 RequestHttp.
   */
  public abstract void initHttp();

  protected <T, E> T execute(RequestExecutor<T, E> executor, String uri, E data) throws WxErrorException {
    boolean sensitive = isSensitiveRequest(uri);
    try {
      T result = executor.execute(uri, data, WxType.Open);
      if (sensitive) {
        log.debug("Sensitive request completed");
      } else {
        log.debug("\n【请求地址】: {}\n【请求参数】：{}\n【响应数据】：{}", uri, data, result);
      }
      return result;
    } catch (WxErrorException e) {
      WxError error = e.getError();
      if (error.getErrorCode() != 0) {
        if (sensitive) {
          log.warn("Sensitive request failed, error code: {}", error.getErrorCode());
        } else {
          log.warn("\n【请求地址】: {}\n【请求参数】：{}\n【错误信息】：{}", uri, data, error);
        }
        throw new WxErrorException(error, e);
      }
      return null;
    } catch (IOException e) {
      if (sensitive) {
        log.warn("Sensitive request failed, exception type: {}", e.getClass().getName());
      } else {
        log.warn("\n【请求地址】: {}\n【请求参数】：{}\n【异常信息】：{}", uri, data, e.getMessage());
      }
      throw new WxRuntimeException(e);
    }
  }

  static boolean isSensitiveRequest(String uri) {
    if (uri == null) {
      return false;
    }
    return matchesEndpoint(uri, WxOpenComponentService.MINIAPP_JSCODE_2_SESSION)
      || matchesEndpoint(uri, WxOpenComponentService.API_WE_DATA_GET_LOGIN_CONFIG)
      || matchesEndpoint(uri, WxOpenComponentService.API_WE_DATA_SET_LOGIN_CONFIG)
      || matchesEndpoint(uri, WxOpenComponentService.API_COMPONENT_TOKEN_URL)
      || matchesEndpoint(uri, WxOpenComponentService.API_START_PUSH_TICKET)
      || matchesEndpoint(uri, WxOpenComponentService.API_CREATE_PREAUTHCODE_URL)
      || matchesEndpoint(uri, WxOpenComponentService.API_QUERY_AUTH_URL)
      || matchesEndpoint(uri, WxOpenComponentService.API_AUTHORIZER_TOKEN_URL)
      || matchesEndpoint(uri, WxOpenComponentService.API_GET_AUTHORIZER_INFO_URL)
      || matchesEndpoint(uri, WxOpenComponentService.API_GET_AUTHORIZER_LIST)
      || matchesEndpoint(uri, WxOpenComponentService.COMPONENT_CLEAR_QUOTA_URL)
      || matchesEndpoint(uri, WxOpenComponentService.OAUTH2_ACCESS_TOKEN_URL)
      || matchesEndpoint(uri, WxOpenComponentService.OAUTH2_REFRESH_TOKEN_URL)
      || matchesEndpoint(uri, "https://api.weixin.qq.com/sns/oauth2/access_token")
      || matchesEndpoint(uri, "https://api.weixin.qq.com/sns/oauth2/refresh_token")
      || matchesEndpoint(uri, "https://api.weixin.qq.com/sns/userinfo")
      || matchesEndpoint(uri, "https://api.weixin.qq.com/sns/auth")
      || matchesEndpoint(uri, WxOpenPcService.API_CGI_BIN_TOKEN)
      || matchesEndpoint(uri, WxOpenPcService.API_PC_OPEN_SDK_TICKET)
      || matchesEndpoint(uri, WxOpenWmpfService.API_RUNTIME_ADD_DEVICE)
      || matchesEndpoint(uri, WxOpenWmpfService.API_RUNTIME_PUSH_APP_MSG)
      || matchesEndpoint(uri, WxOpenComponentTcbService.API_ESTABLISH_CLOUD_BASE_RUN_SERVER)
      || matchesEndpoint(uri, WxOpenComponentTcbService.API_CREATE_CLOUD_BASE_RUN_SERVER_VERSION)
      || matchesEndpoint(uri, WxOpenComponentTcbService.API_ROLL_UPDATE_CLOUD_BASE_RUN_SERVER_VERSION)
      || matchesEndpoint(uri, WxOpenComponentTcbScfService.API_BATCH_UPLOAD_SCF)
      || matchesEndpoint(uri, WxOpenComponentTcbScfService.API_UPDATE_SCF_CONFIG)
      || matchesEndpoint(uri, WxOpenComponentTcbScfService.API_BATCH_UPLOAD_SCF_CODE)
      || matchesEndpoint(uri, WxOpenComponentTcbScfService.API_INVOKE_CLOUD_FUNCTION)
      || matchesEndpoint(uri, WxOpenComponentTcbDbService.API_DB_EXPORT)
      || matchesEndpoint(uri, WxOpenComponentTcbDbService.API_DB_MIGRATION_STATE)
      || matchesEndpoint(uri, WxOpenComponentTcbDbService.API_DB_AGGREGATE)
      || matchesEndpoint(uri, WxOpenComponentTcbDbService.API_DB_GET_ACL)
      || matchesEndpoint(uri, WxOpenComponentTcbDbService.API_DB_MODIFY_ACL)
      || matchesEndpoint(uri, WxOpenComponentTcbDbService.API_DB_RECORD)
      || matchesEndpoint(uri, WxOpenComponentTcbFileService.API_UPLOAD_FILE)
      || matchesEndpoint(uri, WxOpenComponentTcbFileService.API_BATCH_DOWNLOAD_FILE)
      || matchesEndpoint(uri, WxOpenComponentTcbStaticStoreService.API_STATIC_UPLOAD_FILE)
      || matchesEndpoint(uri, WxOpenComponentService.API_OPENAPI_RID_GET)
      || matchesEndpoint(uri, WxOpenComponentService.BATCH_SHARE_ENV)
      || matchesEndpoint(uri, WxOpenComponentService.OPEN_APPLY_SET_ORDER_PATH_INFO)
      || matchesEndpoint(uri, WxOpenComponentService.FAST_REGISTER_TRANSACTION_WEAPP_URL)
      || matchesEndpoint(uri, WxOpenComponentService.FAST_REGISTER_WEAPP_URL)
      || matchesEndpoint(uri, WxOpenComponentService.FAST_REGISTER_ENTERPRISE_WEAPP_URL)
      || matchesEndpoint(uri, WxOpenComponentService.FAST_REGISTER_PERSONAL_WEAPP_URL)
      || matchesEndpoint(uri, WxOpenComponentService.FAST_REGISTER_BETA_WEAPP_URL)
      || matchesEndpoint(uri, WxOpenMpService.API_FAST_REGISTER)
      || matchesEndpoint(uri, WxOpenMaBasicService.OPEN_COMPONENT_REBIND_ADMIN);
  }

  private static boolean matchesEndpoint(String uri, String endpoint) {
    String base = endpoint.split("\\?", 2)[0];
    return uri.equals(base) || uri.startsWith(base + "?");
  }
}
