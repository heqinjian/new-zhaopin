package cn.campusjob.mapper;

import cn.campusjob.model.Favorite;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;

public interface FavoriteMapper extends BaseMapper<Favorite> {
    @Insert("""
        INSERT INTO favorite (user_id, job_id) VALUES (#{userId}, #{jobId})
        ON DUPLICATE KEY UPDATE id = id
        """)
    void saveFavorite(long userId, long jobId);
}
