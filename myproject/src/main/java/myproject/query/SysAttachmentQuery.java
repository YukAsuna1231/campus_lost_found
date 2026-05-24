package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 附件管理查询
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "附件管理查询")
public class SysAttachmentQuery extends Query {
	@Schema(description = "id")
	private Long id;

	@Schema(description = "附件名称")
	private String name;

	@Schema(description = "附件地址")
	private String url;

	@Schema(description = "附件类型")
	private String type;

	@Schema(description = "附件大小")
	private Long size;

	@Schema(description = "创建时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date[] createTime;
}
