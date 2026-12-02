package cn.campusjob.controller;

import cn.campusjob.common.Dto.*;
import cn.campusjob.common.Result;
import cn.campusjob.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import static cn.campusjob.interceptor.AuthInterceptor.PRINCIPAL;

@RestController
@RequestMapping("/api/employer/jobs")
@SecurityRequirement(name = "bearerAuth")
public class EmployerController {
    private final JobService jobs;

    public EmployerController(JobService jobs) {
        this.jobs = jobs;
    }

    @Operation(summary = "查看本人发布的职位")
    @GetMapping
    Result<List<JobView>> owned(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user) {
        return Result.ok(jobs.owned(user.id()));
    }

    @Operation(summary = "发布职位")
    @PostMapping(consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    Result<JobView> publish(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user,
                           @Valid @RequestBody JobInput input) {
        return Result.ok(jobs.publish(user.id(), input));
    }

    @Operation(summary = "修改本人开放职位")
    @PutMapping(value = "/{id}", consumes = "application/json")
    Result<JobView> update(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user,
                          @PathVariable @Positive long id, @Valid @RequestBody JobInput input) {
        return Result.ok(jobs.update(user.id(), id, input));
    }

    @Operation(summary = "下架本人职位")
    @PatchMapping("/{id}/close")
    Result<JobView> close(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user,
                         @PathVariable @Positive long id) {
        return Result.ok(jobs.close(user.id(), id));
    }
}
