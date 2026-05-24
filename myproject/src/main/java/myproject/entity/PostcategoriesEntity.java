package myproject.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("postcategories")
public class PostcategoriesEntity {
    @TableId
    private Long id;

    @TableField(fill = FieldFill.INSERT)
    private Date addtime;

    @TableField("name")
    private String categoryName;

    @TableField("sort_no")
    private Integer sortNo;
}
