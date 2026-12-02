package cn.campusjob.controller;

import cn.campusjob.common.Dto.*;
import cn.campusjob.common.JobTypes.Type;
import cn.campusjob.common.Result;
import cn.campusjob.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
public class PublicJobController {
    private final JobService jobs;

    public PublicJobController(JobService jobs) {
        this.jobs = jobs;
    }

    @Operation(summary = "搜索和分页查看开放职位")
    @GetMapping
    Result<JobPage> search(@RequestParam(required = false) @Size(max=100) String keyword,
                           @RequestParam(required = false) @Size(max=40) String city,
                           @RequestParam(required = false) Type type,
                           @RequestParam(defaultValue = "1") @Min(1) @Max(100000) int page,
                           @RequestParam(defaultValue = "9") @Min(1) @Max(50) int size) {
        return Result.ok(jobs.search(keyword, city, type, page, size));
    }

    @Operation(summary = "查看开放职位详情")
    @GetMapping("/{id}")
    Result<JobView> detail(@PathVariable @Positive long id) {
        return Result.ok(jobs.detail(id));
    }
}
