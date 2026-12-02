package cn.campusjob.mapper;

import cn.campusjob.model.Job;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

public interface JobMapper extends BaseMapper<Job> {
    @Select("SELECT * FROM job WHERE id = #{id} FOR UPDATE")
    Job lockById(long id);
}
