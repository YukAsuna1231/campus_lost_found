package myproject.convert;

import myproject.entity.FoundItemEntity;
import myproject.vo.FoundItemVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface FoundItemConvert {
    FoundItemConvert INSTANCE = Mappers.getMapper(FoundItemConvert.class);

    FoundItemEntity convert(FoundItemVO vo);

    FoundItemVO convert(FoundItemEntity entity);

    List<FoundItemVO> convertList(List<FoundItemEntity> list);

    List<FoundItemEntity> convertEntityList(List<FoundItemVO> list);
}
