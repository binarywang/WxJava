package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpOaJournalService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalDownloadWedriveFileResult;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalRecordDetailResult;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalRecordListRequest;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalRecordListResult;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalStatListResult;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.JOURNAL_DOWNLOAD_WEDRIVE_FILE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.JOURNAL_GET_RECORD_DETAIL;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.JOURNAL_GET_RECORD_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.JOURNAL_GET_STAT_LIST;

/**
 * 企业微信 OA 汇报应用接口实现类.
 *
 * @author Binary Wang
 */
@RequiredArgsConstructor
public class WxCpOaJournalServiceImpl implements WxCpOaJournalService {
  private static final long MAX_MONTH_SECONDS = 31L * 24 * 60 * 60;
  private static final long MAX_YEAR_SECONDS = 366L * 24 * 60 * 60;

  private final WxCpService cpService;

  @Override
  public WxCpJournalRecordListResult getRecordList(@NonNull WxCpJournalRecordListRequest request)
    throws WxErrorException {
    Long start = request.getStartTime();
    Long end = request.getEndTime();
    if (start == null || end == null || end < start || end - start > MAX_MONTH_SECONDS) {
      throw new IllegalArgumentException("starttime 与 endtime 不能为空且间隔不能超过 1 个月");
    }
    if (request.getCursor() == null || request.getCursor() < 0) {
      throw new IllegalArgumentException("cursor 不能为空且不能小于 0");
    }
    if (request.getLimit() == null || request.getLimit() < 1 || request.getLimit() > 100) {
      throw new IllegalArgumentException("limit 必须在 1 到 100 之间");
    }
    if (request.getFilters() != null) {
      for (int i = 0; i < request.getFilters().size(); i++) {
        WxCpJournalRecordListRequest.FilterItem filter = request.getFilters().get(i);
        if (filter == null) {
          throw new IllegalArgumentException("filters[" + i + "] 不能为空");
        }
        if (filter.getKey() != null && filter.getKey().getBytes(StandardCharsets.UTF_8).length > 256) {
          throw new IllegalArgumentException("filters[" + i + "].key 不能超过 256 字节");
        }
        if (filter.getValue() != null && filter.getValue().getBytes(StandardCharsets.UTF_8).length > 256) {
          throw new IllegalArgumentException("filters[" + i + "].value 不能超过 256 字节");
        }
      }
    }
    return WxCpJournalRecordListResult.fromJson(postAndSanitize(JOURNAL_GET_RECORD_LIST, request.toJson()));
  }

  @Override
  public WxCpJournalRecordDetailResult getRecordDetail(String journalUuid) throws WxErrorException {
    if (StringUtils.isBlank(journalUuid) || journalUuid.getBytes(StandardCharsets.UTF_8).length > 256) {
      throw new IllegalArgumentException("journalUuid 不能为空且不能超过 256 字节");
    }
    JsonObject body = new JsonObject();
    body.addProperty("journaluuid", journalUuid);
    return WxCpJournalRecordDetailResult.fromJson(postAndSanitize(JOURNAL_GET_RECORD_DETAIL, body.toString()));
  }

  @Override
  public WxCpJournalStatListResult getStatList(String templateId, @NonNull Date startTime, @NonNull Date endTime)
    throws WxErrorException {
    if (StringUtils.isBlank(templateId) || templateId.getBytes(StandardCharsets.UTF_8).length > 256) {
      throw new IllegalArgumentException("templateId 不能为空且不能超过 256 字节");
    }
    long startTs = startTime.getTime() / 1000L;
    long endTs = endTime.getTime() / 1000L;
    if (endTs < startTs || endTs - startTs > MAX_YEAR_SECONDS) {
      throw new IllegalArgumentException("汇报统计查询时间跨度不能超过 1 年");
    }
    JsonObject body = new JsonObject();
    body.addProperty("template_id", templateId);
    body.addProperty("starttime", startTs);
    body.addProperty("endtime", endTs);
    return WxCpJournalStatListResult.fromJson(postAndSanitize(JOURNAL_GET_STAT_LIST, body.toString()));
  }

  @Override
  public WxCpJournalDownloadWedriveFileResult downloadWedriveFile(String journalUuid, String fileId)
    throws WxErrorException {
    if (StringUtils.isBlank(journalUuid)) {
      throw new IllegalArgumentException("journalUuid 不能为空");
    }
    if (StringUtils.isBlank(fileId)) {
      throw new IllegalArgumentException("fileId 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("journaluuid", journalUuid);
    body.addProperty("fileid", fileId);
    return WxCpJournalDownloadWedriveFileResult.fromJson(
      postAndSanitize(JOURNAL_DOWNLOAD_WEDRIVE_FILE, body.toString()));
  }

  private String postAndSanitize(String path, String requestJson) throws WxErrorException {
    try {
      String url = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      return this.cpService.post(url, requestJson);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
