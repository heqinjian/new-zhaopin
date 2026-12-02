package cn.campusjob.service.impl;

import cn.campusjob.common.Dto.*;
import cn.campusjob.common.JobTypes.Status;
import cn.campusjob.common.JobTypes.Type;
import cn.campusjob.exception.ApiException;
import cn.campusjob.mapper.JobMapper;
import cn.campusjob.model.Job;
import cn.campusjob.service.JobService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobServiceImpl implements JobService {
    private static final Logger log = LoggerFactory.getLogger(JobServiceImpl.class);
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private final JobMapper jobs;

    public JobServiceImpl(JobMapper jobs) {
        this.jobs = jobs;
    }

    @Override
    public JobPage search(String keyword, String city, Type type, int page, int size) {
        var query = ordered().eq(Job::getStatus, Status.OPEN);
        if (keyword != null && !keyword.isBlank()) {
            String needle = keyword.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_");
            query.apply("(title LIKE {0} ESCAPE '!' OR company LIKE {0} ESCAPE '!' OR description LIKE {0} ESCAPE '!')",
                "%" + needle + "%");
        }
        if (city != null && !city.isBlank()) query.eq(Job::getCity, city.strip());
        if (type != null) query.eq(Job::getType, type);
        var result = jobs.selectPage(Page.of(page, size), query);
        return new JobPage(result.getRecords().stream().map(JobView::of).toList(), result.getTotal(), page, size);
    }

    @Override
    public JobView detail(long id) {
        return JobView.of(requireOpen(jobs.selectById(id)));
    }

    @Override
    public List<JobView> owned(long employerId) {
        return jobs.selectList(ordered().eq(Job::getEmployerId, employerId)).stream().map(JobView::of).toList();
    }

    @Override
    public JobView publish(long employerId, JobInput input) {
        var job = new Job();
        job.setEmployerId(employerId);
        job.setStatus(Status.OPEN);
        job.setCreatedAt(LocalDateTime.now(ZONE).withNano(0));
        assign(job, input);
        jobs.insert(job);
        log.info("发布职位 id={} employerId={}", job.getId(), employerId);
        return JobView.of(job);
    }

    @Override
    @Transactional
    public JobView update(long employerId, long id, JobInput input) {
        var job = requireOwner(employerId, id);
        if (job.getStatus() == Status.CLOSED) throw new ApiException(HttpStatus.CONFLICT, "已下架职位不能修改");
        assign(job, input);
        jobs.updateById(job);
        log.info("修改职位 id={} employerId={}", id, employerId);
        return JobView.of(job);
    }

    @Override
    @Transactional
    public JobView close(long employerId, long id) {
        var job = requireOwner(employerId, id);
        if (job.getStatus() == Status.OPEN) {
            job.setStatus(Status.CLOSED);
            jobs.updateById(job);
            log.info("下架职位 id={} employerId={}", id, employerId);
        }
        return JobView.of(job);
    }

    @Override
    public Job lockOpen(long id) {
        return requireOpen(jobs.lockById(id));
    }

    private Job requireOwner(long employerId, long id) {
        var job = jobs.lockById(id);
        if (job == null) throw new ApiException(HttpStatus.NOT_FOUND, "职位不存在");
        if (job.getEmployerId() != employerId) throw new ApiException(HttpStatus.FORBIDDEN, "只能管理自己的职位");
        return job;
    }

    private Job requireOpen(Job job) {
        if (job == null || job.getStatus() != Status.OPEN) {
            throw new ApiException(HttpStatus.NOT_FOUND, "职位不存在或已下架");
        }
        return job;
    }

    private LambdaQueryWrapper<Job> ordered() {
        return Wrappers.<Job>lambdaQuery().orderByDesc(Job::getCreatedAt, Job::getId);
    }

    private void assign(Job job, JobInput input) {
        if (input.salaryMax() < input.salaryMin()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "薪资上限须大于或等于下限");
        }
        job.setTitle(input.title().strip());
        job.setCompany(input.company().strip());
        job.setCity(input.city().strip());
        job.setType(input.type());
        job.setSalaryMin(input.salaryMin());
        job.setSalaryMax(input.salaryMax());
        job.setDescription(input.description().strip());
    }
}
