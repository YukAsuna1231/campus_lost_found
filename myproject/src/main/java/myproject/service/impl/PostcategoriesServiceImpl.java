package myproject.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.page.PageResult;
import myproject.common.utils.DateUtils;
import myproject.common.utils.ExcelUtils;
import myproject.convert.PostcategoriesConvert;
import myproject.dao.PostcategoriesDao;
import myproject.entity.PostcategoriesEntity;
import myproject.query.PostcategoriesQuery;
import myproject.service.PostcategoriesService;
import myproject.vo.PostcategoriesVO;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
public class PostcategoriesServiceImpl extends BaseServiceImpl<PostcategoriesDao, PostcategoriesEntity> implements PostcategoriesService {

    @Override
    public PageResult<PostcategoriesVO> page(PostcategoriesQuery query) {
        IPage<PostcategoriesEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
        return new PageResult<>(PostcategoriesConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
    }

    @Override
    public List<PostcategoriesVO> queryList(PostcategoriesQuery query) {
        return PostcategoriesConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
    }

    private LambdaQueryWrapper<PostcategoriesEntity> getWrapper(PostcategoriesQuery query) {
        LambdaQueryWrapper<PostcategoriesEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(query.getId() != null, PostcategoriesEntity::getId, query.getId());
        wrapper.between(
                ArrayUtils.isNotEmpty(query.getAddtime()),
                PostcategoriesEntity::getAddtime,
                ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null,
                ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null
        );
        wrapper.like(StringUtils.isNotBlank(query.getCategoryName()), PostcategoriesEntity::getCategoryName, query.getCategoryName());
        wrapper.eq(query.getSortNo() != null, PostcategoriesEntity::getSortNo, query.getSortNo());
        wrapper.orderByAsc(PostcategoriesEntity::getSortNo).orderByDesc(PostcategoriesEntity::getAddtime);
        return wrapper;
    }

    @Override
    public void save(PostcategoriesVO vo) {
        PostcategoriesEntity entity = PostcategoriesConvert.INSTANCE.convert(vo);
        if (entity.getSortNo() == null) {
            entity.setSortNo(0);
        }
        baseMapper.insert(entity);
    }

    @Override
    public void update(PostcategoriesVO vo) {
        PostcategoriesEntity entity = PostcategoriesConvert.INSTANCE.convert(vo);
        if (entity.getSortNo() == null) {
            entity.setSortNo(0);
        }
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> idList) {
        removeByIds(idList);
    }

    @Override
    @SneakyThrows
    public void export(PostcategoriesQuery query) {
        List<PostcategoriesVO> list = PostcategoriesConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
        ExcelUtils.excelExport(PostcategoriesVO.class, "帖子话题分类" + DateUtils.format(new Date()), null, list);
    }
}
