package me.chanjar.weixin.cp.tp.service.impl;

import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlDataRequest;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlDataResult;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.tp.service.WxCpTpDeviceDataService;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.DeviceData.GET_ACCESS_CONTROL_DATA;

/** 第三方应用智慧硬件数据服务。 */
@RequiredArgsConstructor
public class WxCpTpDeviceDataServiceImpl implements WxCpTpDeviceDataService {
  private final WxCpTpService mainService;

  @Override
  public WxCpAccessControlDataResult getAccessControlData(WxCpAccessControlDataRequest request, String corpId)
    throws WxErrorException {
    if (StringUtils.isBlank(corpId) || request == null) {
      throw new IllegalArgumentException("请提供授权企业ID和查询条件");
    }
    validate(request);
    WxCpTpConfigStorage config = mainService.getWxCpTpConfigStorage();
    String token = config.getAccessToken(corpId);
    if (StringUtils.isBlank(token) || config.isAccessTokenExpired(corpId)) {
      throw new WxErrorException("请先获取或刷新授权企业的应用凭据");
    }
    String url = config.getApiUrl(GET_ACCESS_CONTROL_DATA) + "?access_token=" + SensitiveRequestUtils.encodeQueryValue(token);
    String response = mainService.post(url, WxCpGsonBuilder.create().toJson(request), true);
    return WxCpGsonBuilder.create().fromJson(response, WxCpAccessControlDataResult.class);
  }

  private void validate(WxCpAccessControlDataRequest request) {
    Integer userType = request.getUserType();
    if (userType == null || (userType != 0 && userType != 2)) {
      throw new IllegalArgumentException("仅支持查询企业成员或学生通行记录");
    }
    Long begin = request.getBeginTime();
    Long end = request.getEndTime();
    // 月份长短不同，先排除必定超过一个月的时间段。
    if (begin == null || end == null || begin < 0 || end > 0xffffffffL
      || end < begin || end - begin > TimeUnit.DAYS.toSeconds(31)) {
      throw new IllegalArgumentException("请提供有效的上传起止时间，跨度不超过一个月");
    }
    Integer filter = request.getDataFilterType();
    if (filter == null || (filter != 1 && filter != 2)) {
      throw new IllegalArgumentException("请按设备序列号或成员标识筛选");
    }
    checkList(request.getDeviceSnList(), filter == 1);
    checkList(request.getOpenUserIdList(), filter == 2);
    Integer limit = request.getLimit();
    Long agentId = request.getAgentId();
    if ((limit != null && (limit < 1 || limit > 500)) || (agentId != null && (agentId < 0 || agentId > 0xffffffffL))) {
      throw new IllegalArgumentException("分页数量或应用ID无效");
    }
  }

  private void checkList(List<String> values, boolean required) {
    if (values == null || values.isEmpty()) {
      if (required) {
        throw new IllegalArgumentException("请提供对应的设备或成员筛选条件");
      }
      return;
    }
    if (values.size() > 100 || values.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("筛选列表最多100项，且每项不能为空");
    }
  }
}
