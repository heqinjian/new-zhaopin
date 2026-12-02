package cn.campusjob.service;

import cn.campusjob.common.Dto.*;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface SeekerService {
    ResumeView resume(long userId);
    ResumeView saveResume(long userId, ResumeView input);
    AvatarView uploadAvatar(long userId, MultipartFile file);
    List<JobView> favorites(long userId);
    void favorite(long userId, long jobId);
    void unfavorite(long userId, long jobId);
    List<ApplicationView> applications(long userId);
    ApplicationView apply(long userId, long jobId);
}
