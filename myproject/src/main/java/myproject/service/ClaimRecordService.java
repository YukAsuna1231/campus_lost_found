package myproject.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.entity.ClaimRecordEntity;
import myproject.query.ClaimRecordQuery;
import myproject.vo.ClaimRecordVO;

import java.io.File;
import java.util.List;
import java.util.Map;

public interface ClaimRecordService extends BaseService<ClaimRecordEntity> {

    PageResult<ClaimRecordVO> page(ClaimRecordQuery query);

    List<ClaimRecordVO> queryList(ClaimRecordQuery query);

    void save(ClaimRecordVO vo);

    void update(ClaimRecordVO vo);

    void delete(List<Long> idList);

    void export(ClaimRecordQuery query);

    void importClaimRecord(File importFile);

    List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<ClaimRecordEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<ClaimRecordEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<ClaimRecordEntity> wrapper);
}
