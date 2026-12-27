package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaNovelService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.novel.*;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

import java.util.Collections;
import java.util.List;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Novel.*;

@RequiredArgsConstructor
public class WxMaNovelServiceImpl implements WxMaNovelService {
  private final WxMaService service;

  private <T extends WxMaBaseResponse> T post(String url, Object request, Class<T> resultType)
    throws WxErrorException {
    try {
      String body = WxMaGsonBuilder.create().toJson(request);
      String response = this.service.post(url, body);
      WxError error = WxError.fromJson(response, WxType.MiniApp);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxMaGsonBuilder.create().fromJson(response, resultType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaNovelCreateBookResponse createBook(WxMaNovelCreateBookRequest request) throws WxErrorException {
    return post(CREATE_BOOK_URL, request, WxMaNovelCreateBookResponse.class);
  }

  @Override
  public WxMaBaseResponse updateBook(WxMaNovelUpdateBookRequest request) throws WxErrorException {
    return post(UPDATE_BOOK_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse deleteBook(String bookId) throws WxErrorException {
    return post(DELETE_BOOK_URL, Collections.singletonMap("book_id", bookId), WxMaBaseResponse.class);
  }

  @Override
  public WxMaNovelListBookResponse listBook(WxMaNovelListBookRequest request) throws WxErrorException {
    return post(LIST_BOOK_URL, request, WxMaNovelListBookResponse.class);
  }

  @Override
  public WxMaNovelGetBookResponse getBook(WxMaNovelGetBookRequest request) throws WxErrorException {
    return post(GET_BOOK_URL, request, WxMaNovelGetBookResponse.class);
  }

  @Override
  public WxMaBaseResponse auditBook(String bookId) throws WxErrorException {
    return post(AUDIT_BOOK_URL, Collections.singletonMap("book_id", bookId), WxMaBaseResponse.class);
  }

  @Override
  public WxMaNovelCreateChapterResponse createChapter(WxMaNovelCreateChapterRequest request) throws WxErrorException {
    return post(CREATE_CHAPTER_URL, request, WxMaNovelCreateChapterResponse.class);
  }

  @Override
  public WxMaNovelBatchCreateChapterResponse batchCreateChapter(WxMaNovelBatchCreateChapterRequest request) throws WxErrorException {
    return post(BATCH_CREATE_CHAPTER_URL, request, WxMaNovelBatchCreateChapterResponse.class);
  }

  @Override
  public WxMaBaseResponse deleteChapter(WxMaNovelDeleteChapterRequest request) throws WxErrorException {
    return post(DELETE_CHAPTER_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaNovelReplaceChapterResponse replaceChapter(WxMaNovelReplaceChapterRequest request) throws WxErrorException {
    return post(REPLACE_CHAPTER_URL, request, WxMaNovelReplaceChapterResponse.class);
  }

  @Override
  public WxMaNovelListChapterResponse listChapter(WxMaNovelListChapterRequest request) throws WxErrorException {
    return post(LIST_CHAPTER_URL, request, WxMaNovelListChapterResponse.class);
  }

  @Override
  public WxMaNovelGetChapterResponse getChapter(WxMaNovelGetChapterRequest request) throws WxErrorException {
    return post(GET_CHAPTER_URL, request, WxMaNovelGetChapterResponse.class);
  }

  @Override
  public WxMaBaseResponse reorderChapter(WxMaNovelReorderChapterRequest request) throws WxErrorException {
    return post(REORDER_CHAPTER_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse updateChapterSeq(WxMaNovelUpdateChapterSeqRequest request) throws WxErrorException {
    return post(UPDATE_CHAPTER_SEQ_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaNovelBookAuthBatchResponse addBookAuth(List<WxMaNovelBookGrant> books) throws WxErrorException {
    return post(ADD_BOOK_AUTH_URL, Collections.singletonMap("books", books), WxMaNovelBookAuthBatchResponse.class);
  }

  @Override
  public WxMaNovelQueryBookAuthResponse queryBookAuth(WxMaNovelQueryBookAuthRequest request) throws WxErrorException {
    return post(QUERY_BOOK_AUTH_URL, request, WxMaNovelQueryBookAuthResponse.class);
  }

  @Override
  public WxMaBaseResponse deleteBookAuth(WxMaNovelDeleteBookAuthRequest request) throws WxErrorException {
    return post(DELETE_BOOK_AUTH_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaNovelBookAuthBatchResponse addBookAuthByAppid(List<WxMaNovelAccountGrant> infos) throws WxErrorException {
    return post(ADD_BOOK_AUTH_BY_APPID_URL, Collections.singletonMap("infos", infos), WxMaNovelBookAuthBatchResponse.class);
  }

  @Override
  public WxMaNovelQueryBookAuthV2Response queryBookAuthV2(WxMaNovelQueryBookAuthV2Request request) throws WxErrorException {
    return post(QUERY_BOOK_AUTH_V2_URL, request, WxMaNovelQueryBookAuthV2Response.class);
  }

  @Override
  public WxMaBaseResponse deleteBookAuthByAppid(String granteeAppid) throws WxErrorException {
    return post(DELETE_BOOK_AUTH_BY_APPID_URL, Collections.singletonMap("grantee_appid", granteeAppid), WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse setPreviewSetting(WxMaNovelPreviewSetting setting) throws WxErrorException {
    return post(SET_PREVIEW_SETTING_URL, Collections.singletonMap("setting", setting), WxMaBaseResponse.class);
  }

  @Override
  public WxMaNovelPreviewSettingResponse getPreviewSetting(String bookId) throws WxErrorException {
    return post(GET_PREVIEW_SETTING_URL, Collections.singletonMap("book_id", bookId), WxMaNovelPreviewSettingResponse.class);
  }

  @Override
  public WxMaBaseResponse setRecommendedNovel(WxMaNovelRecommendedNovelRequest request) throws WxErrorException {
    return post(SET_RECOMMENDED_NOVEL_URL, request, WxMaBaseResponse.class);
  }
}
