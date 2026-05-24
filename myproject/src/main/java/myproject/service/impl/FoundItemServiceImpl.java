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
import myproject.convert.FoundItemConvert;
import myproject.dao.FoundItemDao;
import myproject.entity.FoundItemEntity;
import myproject.query.FoundItemQuery;
import myproject.service.FoundItemService;
import myproject.vo.FoundItemVO;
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
public class FoundItemServiceImpl extends BaseServiceImpl<FoundItemDao, FoundItemEntity> implements FoundItemService {
    @Override
    public PageResult<FoundItemVO> page(FoundItemQuery query) {
        IPage<FoundItemEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(FoundItemConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<FoundItemVO> queryList(FoundItemQuery query) {
        return FoundItemConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<FoundItemEntity> getWrapper(FoundItemQuery query){
        LambdaQueryWrapper<FoundItemEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(null!=query.getId(), FoundItemEntity::getId, query.getId());
        wrapper.eq(StringUtils.isNotEmpty(query.getTitle()), FoundItemEntity::getTitle, query.getTitle());
        wrapper.eq(StringUtils.isNotEmpty(query.getItemName()), FoundItemEntity::getItemName, query.getItemName());
        wrapper.eq(StringUtils.isNotEmpty(query.getItemCategory()), FoundItemEntity::getItemCategory, query.getItemCategory());
        wrapper.eq(StringUtils.isNotEmpty(query.getPickupLocation()), FoundItemEntity::getPickupLocation, query.getPickupLocation());
        wrapper.between(ArrayUtils.isNotEmpty(query.getPickupTime()), FoundItemEntity::getPickupTime, ArrayUtils.isNotEmpty(query.getPickupTime()) ? query.getPickupTime()[0] : null, ArrayUtils.isNotEmpty(query.getPickupTime()) ? query.getPickupTime()[1] : null);
        wrapper.eq(StringUtils.isNotEmpty(query.getClaimLocation()), FoundItemEntity::getClaimLocation, query.getClaimLocation());
        wrapper.eq(StringUtils.isNotEmpty(query.getContactInformation()), FoundItemEntity::getContactInformation, query.getContactInformation());
        wrapper.eq(StringUtils.isNotEmpty(query.getDetailDescription()), FoundItemEntity::getDetailDescription, query.getDetailDescription());
        wrapper.eq(StringUtils.isNotEmpty(query.getClaimRequirement()), FoundItemEntity::getClaimRequirement, query.getClaimRequirement());
        wrapper.eq(StringUtils.isNotEmpty(query.getPhoto()), FoundItemEntity::getPhoto, query.getPhoto());
        wrapper.eq(StringUtils.isNotEmpty(query.getPhotos()), FoundItemEntity::getPhotos, query.getPhotos());
        wrapper.eq(StringUtils.isNotEmpty(query.getStatus()), FoundItemEntity::getStatus, query.getStatus());
        wrapper.eq(StringUtils.isNotEmpty(query.getReviewReply()), FoundItemEntity::getReviewReply, query.getReviewReply());
        wrapper.eq(null!=query.getReviewerId(), FoundItemEntity::getReviewerId, query.getReviewerId());
        wrapper.eq(StringUtils.isNotEmpty(query.getReviewerName()), FoundItemEntity::getReviewerName, query.getReviewerName());
        wrapper.eq(null!=query.getUserid(), FoundItemEntity::getUserid, query.getUserid());
        wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), FoundItemEntity::getUsername, query.getUsername());
        wrapper.eq(null!=query.getClaimedByUserid(), FoundItemEntity::getClaimedByUserid, query.getClaimedByUserid());
        wrapper.eq(StringUtils.isNotEmpty(query.getClaimedByUsername()), FoundItemEntity::getClaimedByUsername, query.getClaimedByUsername());
        wrapper.between(ArrayUtils.isNotEmpty(query.getClaimedTime()), FoundItemEntity::getClaimedTime, ArrayUtils.isNotEmpty(query.getClaimedTime()) ? query.getClaimedTime()[0] : null, ArrayUtils.isNotEmpty(query.getClaimedTime()) ? query.getClaimedTime()[1] : null);
        wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), FoundItemEntity::getAddtime, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
        wrapper.eq(null != query.getIsTop(), FoundItemEntity::getIsTop, query.getIsTop());
        wrapper.orderByDesc(FoundItemEntity::getIsTop);
        if (StringUtils.isBlank(query.getOrder())) {
            wrapper.orderByAsc(FoundItemEntity::getAddtime);
        }
        return wrapper;
    }

    @Override
    public void save(FoundItemVO vo) {
        normalizeLegacyFields(vo);
        FoundItemEntity entity = FoundItemConvert.INSTANCE.convert(vo);
        baseMapper.insert(entity);
    }

    @Override
    public void update(FoundItemVO vo) {
        normalizeLegacyFields(vo);
        FoundItemEntity entity = FoundItemConvert.INSTANCE.convert(vo);
        updateById(entity);
    }

    private void normalizeLegacyFields(FoundItemVO vo) {
        if (StringUtils.isBlank(vo.getTitle()) && StringUtils.isNotBlank(vo.getName())) {
            vo.setTitle(vo.getName());
        }
        if (StringUtils.isBlank(vo.getItemName()) && StringUtils.isNotBlank(vo.getName())) {
            vo.setItemName(vo.getName());
        }
        if (StringUtils.isBlank(vo.getDetailDescription()) && StringUtils.isNotBlank(vo.getProfile())) {
            vo.setDetailDescription(vo.getProfile());
        }
        if (StringUtils.isBlank(vo.getClaimLocation()) && StringUtils.isNotBlank(vo.getClaimplace())) {
            vo.setClaimLocation(vo.getClaimplace());
        }
        if (StringUtils.isBlank(vo.getContactInformation()) && StringUtils.isNotBlank(vo.getContactinformation())) {
            vo.setContactInformation(vo.getContactinformation());
        }
        if (StringUtils.isBlank(vo.getStatus()) && StringUtils.isNotBlank(vo.getState())) {
            vo.setStatus(vo.getState());
        }
        if (vo.getPickupTime() == null && vo.getPickupthetime() != null) {
            vo.setPickupTime(vo.getPickupthetime());
        }
        if (StringUtils.isBlank(vo.getPickupLocation()) && StringUtils.isNotBlank(vo.getPickuplocation())) {
            vo.setPickupLocation(vo.getPickuplocation());
        }
        if (StringUtils.isBlank(vo.getDetails()) && StringUtils.isNotBlank(vo.getDetailDescription())) {
            vo.setDetails(vo.getDetailDescription());
        }
        if (vo.getUserid() == null && vo.getAdduserid() != null) {
            vo.setUserid(vo.getAdduserid());
        }
        if (StringUtils.isBlank(vo.getUsername()) && StringUtils.isNotBlank(vo.getAddusername())) {
            vo.setUsername(vo.getAddusername());
        }
    }

    @Override
    public void updateTopStatus(Long id, Integer isTop) {
        lambdaUpdate()
                .eq(FoundItemEntity::getId, id)
                .set(FoundItemEntity::getIsTop, isTop == null ? 0 : isTop)
                .update();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        removeByIds(idList);
    }

    @Override
    @SneakyThrows
    public void export(FoundItemQuery query) {
        List<FoundItemVO> list = FoundItemConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        ExcelUtils.excelExport(FoundItemVO.class, "招领发布" + DateUtils.format(new Date()), null, list);
    }

    @Override
    @SneakyThrows
    public void importFoundItem(File file) {
        ExcelUtils.readAnalysis(file, FoundItemVO.class, new ExcelFinishCallBack<FoundItemVO>() {
            @Override
            public void doAfterAllAnalysed(List<FoundItemVO> result) {
                saveFoundItems(result);
            }

            @Override
            public void doSaveBatch(List<FoundItemVO> result) {
                saveFoundItems(result);
            }

            private void saveFoundItems(List<FoundItemVO> result) {
                List<FoundItemEntity> foundItemEntities = FoundItemConvert.INSTANCE.convertEntityList(result);
                saveBatch(foundItemEntities);
            }
        });
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<FoundItemEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<FoundItemEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<FoundItemEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }
}
