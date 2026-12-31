package me.chanjar.weixin.qidian.api.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.qidian.api.WxQidianDialService;
import me.chanjar.weixin.qidian.api.WxQidianService;
import me.chanjar.weixin.qidian.bean.dial.IVRDialRequest;
import me.chanjar.weixin.qidian.bean.dial.IVRDialResponse;
import me.chanjar.weixin.qidian.bean.dial.IVRListResponse;

import static me.chanjar.weixin.qidian.enums.WxQidianApiUrl.Dial.GET_IVR_LIST;
import static me.chanjar.weixin.qidian.enums.WxQidianApiUrl.Dial.IVR_DIAL;

/**
 * 基础话务相关操作实现.
 *
 * @author Binary Wang
 */
@Slf4j
@RequiredArgsConstructor
public class WxQidianDialServiceImpl implements WxQidianDialService {
  private final WxQidianService wxQidianService;

  @Override
  public IVRDialResponse ivrDial(IVRDialRequest ivrDial) throws WxErrorException {
    if (ivrDial == null) {
      throw new WxErrorException("IVR外呼请求参数不能为空");
    }
    String json = ivrDial.toJson();
    log.debug("IVR外呼请求，ivrId={}", ivrDial.getIvr_id());

    String result = this.wxQidianService.post(IVR_DIAL, json);
    IVRDialResponse response = IVRDialResponse.fromJson(result);
    log.debug("IVR外呼完成，ivrId={}, code={}, errcode={}",
      ivrDial.getIvr_id(),
      response == null ? null : response.getCode(),
      response == null ? null : response.getErrcode());
    return response;
  }

  @Override
  public IVRListResponse getIVRList() throws WxErrorException {
    String result = this.wxQidianService.get(GET_IVR_LIST, null);
    return IVRListResponse.fromJson(result);
  }

}
