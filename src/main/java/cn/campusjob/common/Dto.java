package cn.campusjob.common;

import cn.campusjob.common.JobTypes.Role;
import cn.campusjob.common.JobTypes.Status;
import cn.campusjob.common.JobTypes.Type;
import cn.campusjob.model.Job;
import cn.campusjob.model.Resume;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public final class Dto {
    private Dto() {}

    public record Registration(
        @NotBlank @Size(min=4,max=30) @Pattern(regexp="[A-Za-z0-9_]+") String username,
        @NotBlank @Size(min=8,max=72) String password, @NotNull Role role) {}

    public record Login(
        @NotBlank @Size(min=4,max=30) @Pattern(regexp="[A-Za-z0-9_]+") String username,
        @NotBlank @Size(min=8,max=72) String password) {}

    public record Account(String username, Role role) {}
    public record Session(String token, Account user) {}
    public record Principal(long id, Role role) {}

    public record JobInput(
        @NotBlank @Size(max=100) String title, @NotBlank @Size(max=100) String company,
        @NotBlank @Size(max=40) String city, @NotNull Type type,
        @NotNull @Min(0) @Max(1000000) Integer salaryMin,
        @NotNull @Min(0) @Max(1000000) Integer salaryMax,
        @NotBlank @Size(max=5000) String description) {}

    public record JobView(Long id, String title, String company, String city, Type type,
                          Integer salaryMin, Integer salaryMax, String description,
                          Status status, LocalDateTime createdAt) {
        public static JobView of(Job job) {
            return new JobView(job.getId(), job.getTitle(), job.getCompany(), job.getCity(), job.getType(),
                job.getSalaryMin(), job.getSalaryMax(), job.getDescription(), job.getStatus(), job.getCreatedAt());
        }
    }

    public record JobPage(List<JobView> items, long total, long page, long size) {}

    public record ResumeView(
        @NotBlank @Size(max=50) String fullName, @NotBlank @Email @Size(max=100) String email,
        @NotBlank @Size(max=100) String school, @NotBlank @Size(max=100) String major,
        @NotBlank @Size(max=30) String education, @Size(max=3000) String summary,
        @Size(max=100) String avatarUrl) {
        public static ResumeView of(Resume resume) {
            if (resume == null) return null;
            return new ResumeView(resume.getFullName(), resume.getEmail(), resume.getSchool(),
                resume.getMajor(), resume.getEducation(), resume.getSummary(), resume.getAvatarUrl());
        }
    }

    public record AvatarView(String avatarUrl) {}
    public record ApplicationView(Long id, JobView job, LocalDateTime appliedAt) {}
}
