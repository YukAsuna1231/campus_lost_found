package myproject.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
@TableName("image_content")
public class ImageContentEntity {
	@TableId
	private Long id;

	@TableField("url")
	private String path;

	@TableField(exist = false)
	private Long fileId;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField("create_time")
	private Date createTime;

	@TableField(exist = false)
	private Date updateTime;
}
