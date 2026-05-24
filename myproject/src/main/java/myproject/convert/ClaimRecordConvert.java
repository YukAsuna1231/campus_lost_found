package myproject.convert;

import myproject.entity.ClaimRecordEntity;
import myproject.vo.ClaimRecordVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface ClaimRecordConvert {
    ClaimRecordConvert INSTANCE = Mappers.getMapper(ClaimRecordConvert.class);

    ClaimRecordEntity convert(ClaimRecordVO vo);

    ClaimRecordVO convert(ClaimRecordEntity entity);

    List<ClaimRecordVO> convertList(List<ClaimRecordEntity> list);

    List<ClaimRecordEntity> convertEntityList(List<ClaimRecordVO> list);
}
