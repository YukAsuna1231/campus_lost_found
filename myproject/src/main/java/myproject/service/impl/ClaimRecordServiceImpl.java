package myproject.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.excel.ExcelFinishCallBack;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.page.PageResult;
import myproject.common.utils.DateUtils;
import myproject.common.utils.ExcelUtils;
import myproject.convert.ClaimRecordConvert;
import myproject.dao.ClaimRecordDao;
import myproject.entity.ClaimRecordEntity;
import myproject.query.ClaimRecordQuery;
import myproject.service.ClaimRecordService;
import myproject.vo.ClaimRecordVO;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class ClaimRecordServiceImpl extends BaseServiceImpl<ClaimRecordDao, ClaimRecordEntity> implements ClaimRecordService {
    @Override
    public PageResult<ClaimRecordVO> page(ClaimRecordQuery query) {
        IPage<ClaimRecordEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(ClaimRecordConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<ClaimRecordVO> queryList(ClaimRecordQuery query) {
        return ClaimRecordConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<ClaimRecordEntity> getWrapper(ClaimRecordQuery query){
        LambdaQueryWrapper<ClaimRecordEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(null != query.getId(), ClaimRecordEntity::getId, query.getId());
        wrapper.eq(null != query.getFoundItemId(), ClaimRecordEntity::getFoundItemId, query.getFoundItemId());
        wrapper.eq(StringUtils.isNotEmpty(query.getFoundItemTitle()), ClaimRecordEntity::getFoundItemTitle, query.getFoundItemTitle());
        wrapper.eq(null != query.getUserid(), ClaimRecordEntity::getUserid, query.getUserid());
        wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), ClaimRecordEntity::getUsername, query.getUsername());
        wrapper.eq(StringUtils.isNotEmpty(query.getIdentityCard()), ClaimRecordEntity::getIdentityCard, query.getIdentityCard());
        wrapper.eq(StringUtils.isNotEmpty(query.getContactInformation()), ClaimRecordEntity::getContactInformation, query.getContactInformation());
        wrapper.eq(StringUtils.isNotEmpty(query.getClaimReason()), ClaimRecordEntity::getClaimReason, query.getClaimReason());
        wrapper.eq(StringUtils.isNotEmpty(query.getQualificationNote()), ClaimRecordEntity::getQualificationNote, query.getQualificationNote());
        wrapper.eq(StringUtils.isNotEmpty(query.getStatus()), ClaimRecordEntity::getStatus, query.getStatus());
        wrapper.eq(StringUtils.isNotEmpty(query.getReviewReply()), ClaimRecordEntity::getReviewReply, query.getReviewReply());
        wrapper.eq(null != query.getReviewerId(), ClaimRecordEntity::getReviewerId, query.getReviewerId());
        wrapper.eq(StringUtils.isNotEmpty(query.getReviewerName()), ClaimRecordEntity::getReviewerName, query.getReviewerName());
        wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), ClaimRecordEntity::getAddtime,
                ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null,
                ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
        return wrapper;
    }

    @Override
    public void save(ClaimRecordVO vo) {
        ClaimRecordEntity entity = ClaimRecordConvert.INSTANCE.convert(vo);
        baseMapper.insert(entity);
    }

    @Override
    public void update(ClaimRecordVO vo) {
        ClaimRecordEntity entity = ClaimRecordConvert.INSTANCE.convert(vo);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        removeByIds(idList);
    }

    @Override
    @SneakyThrows
    public void export(ClaimRecordQuery query) {
        List<ClaimRecordVO> list = ClaimRecordConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        ExcelUtils.excelExport(ClaimRecordVO.class, "认领申请" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    public void importClaimRecord(File file) {
        ExcelUtils.readAnalysis(file, ClaimRecordVO.class, new ExcelFinishCallBack<ClaimRecordVO>() {
            @Override
            public void doAfterAllAnalysed(List<ClaimRecordVO> result) {
                saveClaimRecords(result);
            }

            @Override
            public void doSaveBatch(List<ClaimRecordVO> result) {
                saveClaimRecords(result);
            }

            private void saveClaimRecords(List<ClaimRecordVO> result) {
                List<ClaimRecordEntity> claimRecordEntities = ClaimRecordConvert.INSTANCE.convertEntityList(result);
                saveBatch(claimRecordEntities);
            }
        });
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<ClaimRecordEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<ClaimRecordEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<ClaimRecordEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }
}
