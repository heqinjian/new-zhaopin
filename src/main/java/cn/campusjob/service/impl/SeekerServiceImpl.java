package cn.campusjob.service.impl;

import cn.campusjob.common.Dto.*;
import cn.campusjob.exception.ApiException;
import cn.campusjob.mapper.*;
import cn.campusjob.model.*;
import cn.campusjob.service.JobService;
import cn.campusjob.service.SeekerService;
import cn.campusjob.util.AvatarFiles;
import cn.campusjob.util.ResumeCache;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class SeekerServiceImpl implements SeekerService {
    private static final Logger log = LoggerFactory.getLogger(SeekerServiceImpl.class);
    private final ResumeMapper resumes;
    private final AvatarMapper avatars;
    private final JobMapper jobs;
    private final FavoriteMapper favorites;
    private final ApplicationMapper applications;
    private final JobService jobService;
    private final ResumeCache cache;
    private final AvatarFiles files;
    private final List<ReentrantLock> resumeLocks = IntStream.range(0, 64).mapToObj(i -> new ReentrantLock()).toList();

    public SeekerServiceImpl(ResumeMapper resumes, AvatarMapper avatars, JobMapper jobs,
                             FavoriteMapper favorites, ApplicationMapper applications, JobService jobService,
                             ResumeCache cache, AvatarFiles files) {
        this.resumes = resumes;
        this.avatars = avatars;
        this.jobs = jobs;
        this.favorites = favorites;
        this.applications = applications;
        this.jobService = jobService;
        this.cache = cache;
        this.files = files;
    }

    @Override
    public ResumeView resume(long userId) {
        return withResumeLock(userId, () -> {
            var cached = cache.get(userId);
            if (cached != null) {
                log.info("简历缓存命中 userId={}", userId);
                return cached;
            }
            log.info("简历缓存未命中，查询 MySQL userId={}", userId);
            var resume = ResumeView.of(resumes.selectById(userId));
            cache.put(userId, resume);
            return resume;
        });
    }

    @Override
    public ResumeView saveResume(long userId, ResumeView input) {
        return withResumeLock(userId, () -> {
            var resume = new Resume();
            resume.setUserId(userId);
            resume.setFullName(input.fullName().strip());
            resume.setEmail(input.email());
            resume.setSchool(input.school().strip());
            resume.setMajor(input.major().strip());
            resume.setEducation(input.education().strip());
            resume.setSummary(input.summary() == null ? "" : input.summary().strip());
            resume.setAvatarUrl(ownedAvatar(userId, input.avatarUrl()));
            resumes.saveResume(resume);
            cache.evict(userId);
            log.info("保存简历 userId={}", userId);
            return ResumeView.of(resume);
        });
    }

    @Override
    public AvatarView uploadAvatar(long userId, MultipartFile file) {
        var avatar = new Avatar();
        String filename = files.write(file);
        avatar.setFilename(filename);
        avatar.setUserId(userId);
        try {
            avatars.insert(avatar);
        } catch (RuntimeException ex) {
            files.discard(filename);
            throw ex;
        }
        return new AvatarView(AvatarFiles.URL_PREFIX + filename);
    }

    @Override
    public List<JobView> favorites(long userId) {
        var records = favorites.selectList(Wrappers.<Favorite>lambdaQuery()
            .eq(Favorite::getUserId, userId).orderByDesc(Favorite::getId));
        return withJobs(records, Favorite::getJobId, (record, job) -> job);
    }

    @Override
    @Transactional
    public void favorite(long userId, long jobId) {
        jobService.lockOpen(jobId);
        favorites.saveFavorite(userId, jobId);
        log.info("收藏职位 userId={} jobId={}", userId, jobId);
    }

    @Override
    public void unfavorite(long userId, long jobId) {
        favorites.delete(Wrappers.<Favorite>lambdaQuery().eq(Favorite::getUserId, userId).eq(Favorite::getJobId, jobId));
    }

    @Override
    public List<ApplicationView> applications(long userId) {
        var records = applications.selectList(Wrappers.<Application>lambdaQuery()
            .eq(Application::getUserId, userId).orderByDesc(Application::getId));
        return withJobs(records, Application::getJobId,
            (record, job) -> new ApplicationView(record.getId(), job, record.getAppliedAt()));
    }

    @Override
    @Transactional
    public ApplicationView apply(long userId, long jobId) {
        var job = jobService.lockOpen(jobId);
        if (resumes.selectById(userId) == null) throw new ApiException(HttpStatus.CONFLICT, "请先保存个人简历");
        var application = new Application();
        application.setUserId(userId);
        application.setJobId(jobId);
        application.setAppliedAt(LocalDateTime.now(ZoneId.of("Asia/Shanghai")).withNano(0));
        try {
            applications.insert(application);
        } catch (DuplicateKeyException ex) {
            throw new ApiException(HttpStatus.CONFLICT, "已投递此职位");
        }
        log.info("投递职位 userId={} jobId={}", userId, jobId);
        return new ApplicationView(application.getId(), JobView.of(job), application.getAppliedAt());
    }

    private <T> T withResumeLock(long userId, Supplier<T> operation) {
        var lock = resumeLocks.get(Math.floorMod(userId, resumeLocks.size()));
        lock.lock();
        try {
            return operation.get();
        } finally {
            lock.unlock();
        }
    }

    private String ownedAvatar(long userId, String url) {
        if (url == null || url.isBlank()) return null;
        if (!url.startsWith(AvatarFiles.URL_PREFIX)) throw invalidAvatar();
        String filename = url.substring(AvatarFiles.URL_PREFIX.length());
        if (!AvatarFiles.validName(filename)) throw invalidAvatar();
        var avatar = avatars.selectById(filename);
        if (avatar == null || avatar.getUserId() != userId) throw invalidAvatar();
        return url;
    }

    private ApiException invalidAvatar() {
        return new ApiException(HttpStatus.BAD_REQUEST, "请选择当前账号上传的头像");
    }

    private <T, R> List<R> withJobs(List<T> records, Function<T, Long> id,
                                   java.util.function.BiFunction<T, JobView, R> combine) {
        if (records.isEmpty()) return List.of();
        var ids = records.stream().map(id).distinct().toList();
        var found = jobs.selectBatchIds(ids).stream().collect(Collectors.toMap(Job::getId, JobView::of));
        return records.stream().map(record -> combine.apply(record, found.get(id.apply(record)))).toList();
    }
}
