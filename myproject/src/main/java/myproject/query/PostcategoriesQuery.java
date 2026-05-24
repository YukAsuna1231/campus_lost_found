package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "帖子话题分类查询")
public class PostcategoriesQuery extends Query {
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date[] addtime;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "排序号")
    private Integer sortNo;
}
