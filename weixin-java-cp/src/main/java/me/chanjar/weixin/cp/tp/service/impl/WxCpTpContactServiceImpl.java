package me.chanjar.weixin.cp.tp.service.impl;

import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.bean.WxCpTpContactBatchSearchRequest;
import me.chanjar.weixin.cp.bean.WxCpTpContactBatchSearchResp;
import me.chanjar.weixin.cp.bean.WxCpTpContactIdTranslateRequest;
import me.chanjar.weixin.cp.bean.WxCpTpContactIdTranslateResult;
import me.chanjar.weixin.cp.bean.WxCpTpContactSearch;
import me.chanjar.weixin.cp.bean.WxCpTpContactSearchResp;
import me.chanjar.weixin.cp.bean.WxCpTpContactSortRequest;
import me.chanjar.weixin.cp.bean.WxCpTpContactSortResult;
import me.chanjar.weixin.cp.tp.service.WxCpTpContactService;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CONTACT_BATCH_SEARCH;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CONTACT_ID_TRANSLATE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CONTACT_SEARCH;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.CONTACT_SORT;

/**
 * The type Wx cp tp contact service.
 *
 * @author uianz
 * @since 2020 /12/23 下午 02:39
 */
@RequiredArgsConstructor
public class WxCpTpContactServiceImpl implements WxCpTpContactService {

  private final WxCpTpService mainService;

  @Override
  public WxCpTpContactSearchResp contactSearch(WxCpTpContactSearch wxCpTpContactSearch) throws WxErrorException {
    String responseText =
      mainService.post(mainService.getWxCpTpConfigStorage().getApiUrl(CONTACT_SEARCH) + "?provider_access_token=" + mainService.getWxCpProviderToken(), wxCpTpContactSearch.toJson());
    return WxCpTpContactSearchResp.fromJson(responseText);
  }

  private String buildProviderUrl(String path) throws WxErrorException {
    String token = mainService.getWxCpProviderToken();
    if (StringUtils.isBlank(token)) {
      throw new WxErrorException("服务商 provider_access_token 不能为空");
    }
    return mainService.getWxCpTpConfigStorage().getApiUrl(path)
      + "?provider_access_token=" + SensitiveRequestUtils.encodeQueryValue(token);
  }

  @Override
  public WxCpTpContactBatchSearchResp contactBatchSearch(WxCpTpContactBatchSearchRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getAuthCorpId())
      || request.getQueryRequestList() == null || request.getQueryRequestList().isEmpty()) {
      throw new IllegalArgumentException("authCorpId 和 queryRequestList 不能为空");
    }
    String responseText = mainService.post(buildProviderUrl(CONTACT_BATCH_SEARCH), request.toJson(), true);
    return WxCpTpContactBatchSearchResp.fromJson(responseText);
  }

  @Override
  public WxCpTpContactIdTranslateResult idTranslate(WxCpTpContactIdTranslateRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getAuthCorpId())
      || request.getMediaIdList() == null || request.getMediaIdList().isEmpty()) {
      throw new IllegalArgumentException("authCorpId 和 mediaIdList 不能为空");
    }
    String responseText = mainService.post(buildProviderUrl(CONTACT_ID_TRANSLATE), request.toJson(), true);
    return WxCpTpContactIdTranslateResult.fromJson(responseText);
  }

  @Override
  public WxCpTpContactSortResult contactSort(WxCpTpContactSortRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getAuthCorpId())
      || request.getUserIdList() == null || request.getUserIdList().isEmpty()) {
      throw new IllegalArgumentException("authCorpId 和 userIdList 不能为空");
    }
    String responseText = mainService.post(buildProviderUrl(CONTACT_SORT), request.toJson(), true);
    return WxCpTpContactSortResult.fromJson(responseText);
  }

}
