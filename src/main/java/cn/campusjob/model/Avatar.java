package cn.campusjob.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;



@Data
public class Avatar {
    @TableId(type = IdType.INPUT)
    private String filename;
    private Long userId;
}
