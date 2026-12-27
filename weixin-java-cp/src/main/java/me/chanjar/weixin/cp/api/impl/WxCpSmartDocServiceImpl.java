package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.WxCpSmartDocService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.smartdoc.*;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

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

  @Override
  public WxCpSmartDocBlocksResult addBlocks(WxCpSmartDocBlocksRequest request) throws WxErrorException {
    return post(WEDOC_SMARTDOC_ADD_BLOCKS, request, WxCpSmartDocBlocksResult.class);
  }

  @Override
  public WxCpSmartDocBlocksResult updateBlocks(WxCpSmartDocBlocksRequest request) throws WxErrorException {
    return post(WEDOC_SMARTDOC_UPDATE_BLOCKS, request, WxCpSmartDocBlocksResult.class);
  }

  @Override
  public WxCpBaseResp deleteBlocks(String docId, String pageId, List<String> ids) throws WxErrorException {
    JsonObject body = document(docId);
    body.addProperty("page_id", pageId);
    body.add("ids", WxCpGsonBuilder.create().toJsonTree(ids));
    return post(WEDOC_SMARTDOC_DELETE_BLOCKS, body, WxCpBaseResp.class);
  }

  @Override
  public WxCpSmartDocBlocksResult getBlockList(WxCpSmartDocBlockListRequest request) throws WxErrorException {
    return post(WEDOC_SMARTDOC_GET_BLOCK_LIST, request, WxCpSmartDocBlocksResult.class);
  }

  @Override
  public WxCpSmartDocExportTaskResult exportTask(String docId, String pageId) throws WxErrorException {
    JsonObject body = document(docId);
    body.addProperty("content_type", 1);
    if (pageId != null) {
      body.addProperty("page_id", pageId);
    }
    return post(WEDOC_SMARTDOC_EXPORT_TASK, body, WxCpSmartDocExportTaskResult.class);
  }

  @Override
  public WxCpSmartDocExportResult getExportResult(String taskId) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("task_id", taskId);
    return post(WEDOC_SMARTDOC_GET_EXPORT_RESULT, body, WxCpSmartDocExportResult.class);
  }

  @Override
  public WxCpSmartDocDataSourceResult getSmartSheetInfo(String docId) throws WxErrorException {
    return post(WEDOC_SMARTDOC_GET_SMARTSHEET_INFO, document(docId), WxCpSmartDocDataSourceResult.class);
  }

  @Override
  public WxCpSmartDocSheetResult addSmartSheet(String docId, WxCpSmartDocSheet info) throws WxErrorException {
    JsonObject body = document(docId);
    body.add("info", WxCpGsonBuilder.create().toJsonTree(info));
    return post(WEDOC_SMARTDOC_ADD_SMARTSHEET, body, WxCpSmartDocSheetResult.class);
  }

  @Override
  public WxCpBaseResp deleteSmartSheet(String docId, String blockId) throws WxErrorException {
    JsonObject body = document(docId);
    body.addProperty("block_id", blockId);
    return post(WEDOC_SMARTDOC_DELETE_SMARTSHEET, body, WxCpBaseResp.class);
  }

  @Override
  public WxCpSmartDocSheetResult updateSmartSheet(String docId, WxCpSmartDocSheet info) throws WxErrorException {
    JsonObject body = document(docId);
    body.add("info", WxCpGsonBuilder.create().toJsonTree(info));
    return post(WEDOC_SMARTDOC_UPDATE_SMARTSHEET, body, WxCpSmartDocSheetResult.class);
  }

  @Override
  public WxCpSmartDocPublishResult publish(WxCpSmartDocPublishRequest request) throws WxErrorException {
    return post(WEDOC_SMARTDOC_PUBLISH, request, WxCpSmartDocPublishResult.class);
  }

  @Override
  public WxCpBaseResp cancelPublish(String docId) throws WxErrorException {
    return post(WEDOC_SMARTDOC_CANCEL_PUBLISH, document(docId), WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp publishSetting(WxCpSmartDocPublishRequest request) throws WxErrorException {
    return post(WEDOC_SMARTDOC_PUBLISH_SETTING, request, WxCpBaseResp.class);
  }
}
