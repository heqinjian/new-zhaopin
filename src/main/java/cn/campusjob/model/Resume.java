package cn.campusjob.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;



@Data
public class Resume {
    @TableId(type = IdType.INPUT)
    private Long userId;
    private String fullName;
    private String email;
    private String school;
    private String major;
    private String education;
    private String summary;
    private String avatarUrl;
}
