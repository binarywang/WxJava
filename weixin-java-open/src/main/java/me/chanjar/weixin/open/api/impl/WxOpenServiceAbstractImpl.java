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
    String loginUrl = WxOpenComponentService.MINIAPP_JSCODE_2_SESSION.split("\\?", 2)[0];
    String tokenUrl = WxOpenComponentService.API_COMPONENT_TOKEN_URL;
    String registrationUrl = WxOpenComponentService.FAST_REGISTER_TRANSACTION_WEAPP_URL;
    String queryAuthUrl = WxOpenComponentService.API_QUERY_AUTH_URL;
    return uri.equals(loginUrl) || uri.startsWith(loginUrl + "?")
      || uri.equals(WxOpenComponentService.API_WE_DATA_GET_LOGIN_CONFIG)
      || uri.startsWith(WxOpenComponentService.API_WE_DATA_GET_LOGIN_CONFIG + "?")
      || uri.equals(WxOpenComponentService.API_WE_DATA_SET_LOGIN_CONFIG)
      || uri.startsWith(WxOpenComponentService.API_WE_DATA_SET_LOGIN_CONFIG + "?")
      || uri.equals(tokenUrl) || uri.startsWith(tokenUrl + "?")
      || uri.equals(WxOpenPcService.API_CGI_BIN_TOKEN)
      || uri.startsWith(WxOpenPcService.API_CGI_BIN_TOKEN + "?")
      || uri.equals(WxOpenPcService.API_PC_OPEN_SDK_TICKET)
      || uri.startsWith(WxOpenPcService.API_PC_OPEN_SDK_TICKET + "?")
      || uri.equals(WxOpenWmpfService.API_RUNTIME_ADD_DEVICE)
      || uri.startsWith(WxOpenWmpfService.API_RUNTIME_ADD_DEVICE + "?")
      || uri.equals(WxOpenWmpfService.API_RUNTIME_PUSH_APP_MSG)
      || uri.startsWith(WxOpenWmpfService.API_RUNTIME_PUSH_APP_MSG + "?")
      || uri.equals(WxOpenComponentTcbService.API_ESTABLISH_CLOUD_BASE_RUN_SERVER)
      || uri.startsWith(WxOpenComponentTcbService.API_ESTABLISH_CLOUD_BASE_RUN_SERVER + "?")
      || uri.equals(WxOpenComponentTcbService.API_CREATE_CLOUD_BASE_RUN_SERVER_VERSION)
      || uri.startsWith(WxOpenComponentTcbService.API_CREATE_CLOUD_BASE_RUN_SERVER_VERSION + "?")
      || uri.equals(WxOpenComponentTcbService.API_ROLL_UPDATE_CLOUD_BASE_RUN_SERVER_VERSION)
      || uri.startsWith(WxOpenComponentTcbService.API_ROLL_UPDATE_CLOUD_BASE_RUN_SERVER_VERSION + "?")
      || uri.equals(WxOpenComponentTcbScfService.API_BATCH_UPLOAD_SCF)
      || uri.startsWith(WxOpenComponentTcbScfService.API_BATCH_UPLOAD_SCF + "?")
      || uri.equals(WxOpenComponentTcbScfService.API_UPDATE_SCF_CONFIG)
      || uri.startsWith(WxOpenComponentTcbScfService.API_UPDATE_SCF_CONFIG + "?")
      || uri.equals(WxOpenComponentTcbScfService.API_BATCH_UPLOAD_SCF_CODE)
      || uri.startsWith(WxOpenComponentTcbScfService.API_BATCH_UPLOAD_SCF_CODE + "?")
      || uri.equals(WxOpenComponentTcbScfService.API_INVOKE_CLOUD_FUNCTION)
      || uri.startsWith(WxOpenComponentTcbScfService.API_INVOKE_CLOUD_FUNCTION + "?")
      || uri.equals(WxOpenComponentTcbDbService.API_DB_EXPORT)
      || uri.startsWith(WxOpenComponentTcbDbService.API_DB_EXPORT + "?")
      || uri.equals(WxOpenComponentTcbDbService.API_DB_MIGRATION_STATE)
      || uri.startsWith(WxOpenComponentTcbDbService.API_DB_MIGRATION_STATE + "?")
      || uri.equals(WxOpenComponentTcbDbService.API_DB_AGGREGATE)
      || uri.startsWith(WxOpenComponentTcbDbService.API_DB_AGGREGATE + "?")
      || uri.equals(WxOpenComponentTcbDbService.API_DB_GET_ACL)
      || uri.startsWith(WxOpenComponentTcbDbService.API_DB_GET_ACL + "?")
      || uri.equals(WxOpenComponentTcbDbService.API_DB_MODIFY_ACL)
      || uri.startsWith(WxOpenComponentTcbDbService.API_DB_MODIFY_ACL + "?")
      || uri.equals(WxOpenComponentTcbDbService.API_DB_RECORD)
      || uri.startsWith(WxOpenComponentTcbDbService.API_DB_RECORD + "?")
      || uri.equals(WxOpenComponentTcbFileService.API_UPLOAD_FILE)
      || uri.startsWith(WxOpenComponentTcbFileService.API_UPLOAD_FILE + "?")
      || uri.equals(WxOpenComponentTcbFileService.API_BATCH_DOWNLOAD_FILE)
      || uri.startsWith(WxOpenComponentTcbFileService.API_BATCH_DOWNLOAD_FILE + "?")
      || uri.equals(WxOpenComponentTcbStaticStoreService.API_STATIC_UPLOAD_FILE)
      || uri.startsWith(WxOpenComponentTcbStaticStoreService.API_STATIC_UPLOAD_FILE + "?")
      || uri.equals(WxOpenComponentService.API_OPENAPI_RID_GET)
      || uri.startsWith(WxOpenComponentService.API_OPENAPI_RID_GET + "?")
      || uri.equals(registrationUrl) || uri.startsWith(registrationUrl + "?")
      || uri.equals(queryAuthUrl) || uri.startsWith(queryAuthUrl + "?");
  }
}
