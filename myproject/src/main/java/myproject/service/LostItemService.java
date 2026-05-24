package myproject.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import myproject.common.page.PageResult;
import myproject.common.utils.BaseService;
import myproject.entity.LostItemEntity;
import myproject.query.LostItemQuery;
import myproject.vo.LostItemVO;

import java.io.File;
import java.util.List;
import java.util.Map;

public interface LostItemService extends BaseService<LostItemEntity> {

    PageResult<LostItemVO> page(LostItemQuery query);

    List<LostItemVO> queryList(LostItemQuery query);

    void save(LostItemVO vo);

    void update(LostItemVO vo);

    void delete(List<Long> idList);

    void export(LostItemQuery query);

    void importLostItem(File importFile);

    List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<LostItemEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<LostItemEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<LostItemEntity> wrapper);
}
