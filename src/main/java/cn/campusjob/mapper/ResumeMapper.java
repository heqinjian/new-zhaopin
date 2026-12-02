package cn.campusjob.mapper;

import cn.campusjob.model.Resume;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;

public interface ResumeMapper extends BaseMapper<Resume> {
    @Insert("""
        INSERT INTO resume (user_id, full_name, email, school, major, education, summary, avatar_url)
        VALUES (#{userId}, #{fullName}, #{email}, #{school}, #{major}, #{education}, #{summary}, #{avatarUrl}) AS incoming
        ON DUPLICATE KEY UPDATE full_name = incoming.full_name, email = incoming.email,
        school = incoming.school, major = incoming.major, education = incoming.education,
        summary = incoming.summary, avatar_url = incoming.avatar_url
        """)
    void saveResume(Resume resume);
}
