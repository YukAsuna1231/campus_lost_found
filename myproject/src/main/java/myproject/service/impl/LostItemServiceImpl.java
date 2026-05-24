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
import myproject.convert.LostItemConvert;
import myproject.dao.LostItemDao;
import myproject.entity.LostItemEntity;
import myproject.query.LostItemQuery;
import myproject.service.LostItemService;
import myproject.vo.LostItemVO;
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
public class LostItemServiceImpl extends BaseServiceImpl<LostItemDao, LostItemEntity> implements LostItemService {
    @Override
    public PageResult<LostItemVO> page(LostItemQuery query) {
        IPage<LostItemEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(LostItemConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<LostItemVO> queryList(LostItemQuery query) {
        return LostItemConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<LostItemEntity> getWrapper(LostItemQuery query) {
        LambdaQueryWrapper<LostItemEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(query.getId() != null, LostItemEntity::getId, query.getId());
        wrapper.eq(StringUtils.isNotEmpty(query.getTitle()), LostItemEntity::getTitle, query.getTitle());
        wrapper.eq(StringUtils.isNotEmpty(query.getItemName()), LostItemEntity::getItemName, query.getItemName());
        wrapper.eq(StringUtils.isNotEmpty(query.getItemCategory()), LostItemEntity::getItemCategory, query.getItemCategory());
        wrapper.eq(StringUtils.isNotEmpty(query.getLostLocation()), LostItemEntity::getLostLocation, query.getLostLocation());
        wrapper.between(ArrayUtils.isNotEmpty(query.getLostTime()), LostItemEntity::getLostTime, ArrayUtils.isNotEmpty(query.getLostTime()) ? query.getLostTime()[0] : null, ArrayUtils.isNotEmpty(query.getLostTime()) ? query.getLostTime()[1] : null);
        wrapper.eq(StringUtils.isNotEmpty(query.getContactInformation()), LostItemEntity::getContactInformation, query.getContactInformation());
        wrapper.eq(StringUtils.isNotEmpty(query.getFeatureDescription()), LostItemEntity::getFeatureDescription, query.getFeatureDescription());
        wrapper.eq(StringUtils.isNotEmpty(query.getDetailDescription()), LostItemEntity::getDetailDescription, query.getDetailDescription());
        wrapper.eq(StringUtils.isNotEmpty(query.getRewardDescription()), LostItemEntity::getRewardDescription, query.getRewardDescription());
        wrapper.eq(StringUtils.isNotEmpty(query.getPhoto()), LostItemEntity::getPhoto, query.getPhoto());
        wrapper.eq(StringUtils.isNotEmpty(query.getPhotos()), LostItemEntity::getPhotos, query.getPhotos());
        wrapper.eq(StringUtils.isNotEmpty(query.getStatus()), LostItemEntity::getStatus, query.getStatus());
        wrapper.eq(StringUtils.isNotEmpty(query.getReviewReply()), LostItemEntity::getReviewReply, query.getReviewReply());
        wrapper.eq(query.getReviewerId() != null, LostItemEntity::getReviewerId, query.getReviewerId());
        wrapper.eq(StringUtils.isNotEmpty(query.getReviewerName()), LostItemEntity::getReviewerName, query.getReviewerName());
        wrapper.eq(query.getUserid() != null, LostItemEntity::getUserid, query.getUserid());
        wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), LostItemEntity::getUsername, query.getUsername());
        wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), LostItemEntity::getAddtime, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
        wrapper.orderByDesc(LostItemEntity::getAddtime);
        return wrapper;
    }

    @Override
    public void save(LostItemVO vo) {
        LostItemEntity entity = LostItemConvert.INSTANCE.convert(vo);
        baseMapper.insert(entity);
    }

    @Override
    public void update(LostItemVO vo) {
        LostItemEntity entity = LostItemConvert.INSTANCE.convert(vo);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        removeByIds(idList);
    }

    @Override
    @SneakyThrows
    public void export(LostItemQuery query) {
        List<LostItemVO> list = LostItemConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        ExcelUtils.excelExport(LostItemVO.class, "失物求助" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    public void importLostItem(File file) {
        ExcelUtils.readAnalysis(file, LostItemVO.class, new ExcelFinishCallBack<LostItemVO>() {
            @Override
            public void doAfterAllAnalysed(List<LostItemVO> result) {
                saveLostItems(result);
            }

            @Override
            public void doSaveBatch(List<LostItemVO> result) {
                saveLostItems(result);
            }

            private void saveLostItems(List<LostItemVO> result) {
                List<LostItemEntity> entities = LostItemConvert.INSTANCE.convertEntityList(result);
                saveBatch(entities);
            }
        });
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<LostItemEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<LostItemEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<LostItemEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }
}
