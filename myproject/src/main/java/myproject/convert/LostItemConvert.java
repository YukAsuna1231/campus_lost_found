package myproject.convert;

import myproject.entity.LostItemEntity;
import myproject.vo.LostItemVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface LostItemConvert {
    LostItemConvert INSTANCE = Mappers.getMapper(LostItemConvert.class);

    LostItemEntity convert(LostItemVO vo);

    LostItemVO convert(LostItemEntity entity);

    List<LostItemVO> convertList(List<LostItemEntity> list);

    List<LostItemEntity> convertEntityList(List<LostItemVO> list);
}
