package myproject.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.entity.FoundItemEntity;
import myproject.query.FoundItemQuery;
import myproject.vo.FoundItemVO;

import java.io.File;
import java.util.List;
import java.util.Map;

public interface FoundItemService extends BaseService<FoundItemEntity> {

    PageResult<FoundItemVO> page(FoundItemQuery query);

    List<FoundItemVO> queryList(FoundItemQuery query);

    void save(FoundItemVO vo);

    void update(FoundItemVO vo);

    void delete(List<Long> idList);

    void export(FoundItemQuery query);

    void importFoundItem(File importFile);

    void updateTopStatus(Long id, Integer isTop);

    List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<FoundItemEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<FoundItemEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<FoundItemEntity> wrapper);
}
