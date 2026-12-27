package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.WxCpSmartDocService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.smartdoc.*;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.*;

@RequiredArgsConstructor
public class WxCpSmartDocServiceImpl implements WxCpSmartDocService {
  private final WxCpService cpService;

  private JsonObject document(String docId) {
    JsonObject body = new JsonObject();
    body.addProperty("docid", docId);
    return body;
  }

  private <T> T post(String path, Object request, Class<T> type) throws WxErrorException {
    String url = cpService.getWxCpConfigStorage().getApiUrl(path);
    String response = cpService.post(url, WxCpGsonBuilder.create().toJson(request));
    return WxCpGsonBuilder.create().fromJson(response, type);
  }

  @Override
  public WxCpSmartDocPageResult addPage(String docId, WxCpSmartDocPage info) throws WxErrorException {
    JsonObject body = document(docId);
    body.add("info", WxCpGsonBuilder.create().toJsonTree(info));
    return post(WEDOC_SMARTDOC_ADD_PAGE, body, WxCpSmartDocPageResult.class);
  }

  @Override
  public WxCpSmartDocPageResult updatePage(String docId, WxCpSmartDocPage info) throws WxErrorException {
    JsonObject body = document(docId);
    body.add("info", WxCpGsonBuilder.create().toJsonTree(info));
    return post(WEDOC_SMARTDOC_UPDATE_PAGE, body, WxCpSmartDocPageResult.class);
  }

  @Override
  public WxCpBaseResp deletePage(String docId, String pageId) throws WxErrorException {
    JsonObject body = document(docId);
    body.addProperty("page_id", pageId);
    return post(WEDOC_SMARTDOC_DELETE_PAGE, body, WxCpBaseResp.class);
  }

  @Override
  public WxCpSmartDocHierarchyResult getPageHierarchy(String docId) throws WxErrorException {
    return post(WEDOC_SMARTDOC_GET_PAGE_HIERARCHY, document(docId), WxCpSmartDocHierarchyResult.class);
  }
}
