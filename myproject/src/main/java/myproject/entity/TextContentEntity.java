package myproject.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("text_content")
public class TextContentEntity {
	@TableId
	private Long id;

	private String content;

	@TableField("create_time")
	private Date createTime;

	@TableField(exist = false)
	private Date updateTime;
}
