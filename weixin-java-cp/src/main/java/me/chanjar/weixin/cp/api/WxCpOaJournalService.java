package me.chanjar.weixin.cp.api;

import java.util.Date;
import lombok.NonNull;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalDownloadWedriveFileResult;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalRecordDetailResult;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalRecordListRequest;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalRecordListResult;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalStatListResult;

/**
 * 企业微信 OA 汇报应用接口.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/93496">汇报</a></p>
 *
 * @author Binary Wang
 */
public interface WxCpOaJournalService {

  /**
   * 批量获取汇报记录单号（每次最多拉取 100 条，时间间隔不超过 1 个月，限流 600 次/分钟）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/93393">批量获取汇报记录单号</a></p>
   *
   * @param request 查询条件请求
   * @return 汇报记录单号列表与分页游标
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  WxCpJournalRecordListResult getRecordList(@NonNull WxCpJournalRecordListRequest request) throws WxErrorException;

  /**
   * 获取汇报记录详情.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/93394">获取汇报记录详情</a></p>
   *
   * @param journalUuid 汇报记录 id（不多于 256 字节）
   * @return 汇报详情（含表单控件数据、富文本及评论）
   * @throws IllegalArgumentException journalUuid 不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  WxCpJournalRecordDetailResult getRecordDetail(String journalUuid) throws WxErrorException;

  /**
   * 获取汇报统计数据（查询时间区间最大长度为 1 年）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/93395">获取汇报统计数据</a></p>
   *
   * @param templateId 汇报表单 id（不多于 256 字节）
   * @param startTime  开始时间
   * @param endTime    结束时间
   * @return 汇报统计汇总数据
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         企业微信接口调用失败
   */
  WxCpJournalStatListResult getStatList(String templateId, @NonNull Date startTime, @NonNull Date endTime)
    throws WxErrorException;

  /**
   * 下载汇报中关联的微盘文件.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/98021">下载微盘文件</a></p>
   *
   * @param journalUuid 汇报记录 id
   * @param fileId      微盘 fileid（来自 getRecordDetail 的 wedrive_files）
   * @return 下载链接（有效期 2 小时）与 Cookie 凭据
   * @throws IllegalArgumentException 参数为空
   * @throws WxErrorException         企业微信接口调用失败
   */
  WxCpJournalDownloadWedriveFileResult downloadWedriveFile(String journalUuid, String fileId) throws WxErrorException;
}
