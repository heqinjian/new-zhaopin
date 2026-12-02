package cn.campusjob.service;

import cn.campusjob.common.Dto.*;
import cn.campusjob.common.JobTypes.Type;
import cn.campusjob.model.Job;
import java.util.List;

public interface JobService {
    JobPage search(String keyword, String city, Type type, int page, int size);
    JobView detail(long id);
    List<JobView> owned(long employerId);
    JobView publish(long employerId, JobInput input);
    JobView update(long employerId, long id, JobInput input);
    JobView close(long employerId, long id);
    Job lockOpen(long id);
}
