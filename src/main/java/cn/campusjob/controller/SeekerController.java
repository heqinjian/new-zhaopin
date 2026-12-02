package cn.campusjob.controller;

import cn.campusjob.common.Dto.*;
import cn.campusjob.common.Result;
import cn.campusjob.service.SeekerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import static cn.campusjob.interceptor.AuthInterceptor.PRINCIPAL;

@RestController
@RequestMapping("/api/seeker")
@SecurityRequirement(name = "bearerAuth")
public class SeekerController {
    private final SeekerService seeker;

    public SeekerController(SeekerService seeker) {
        this.seeker = seeker;
    }

    @Operation(summary = "读取个人简历")
    @GetMapping("/resume")
    Result<ResumeView> resume(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user) {
        return Result.ok(seeker.resume(user.id()));
    }

    @Operation(summary = "保存个人简历")
    @PutMapping(value = "/resume", consumes = "application/json")
    Result<ResumeView> saveResume(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user,
                                 @Valid @RequestBody ResumeView input) {
        return Result.ok(seeker.saveResume(user.id(), input));
    }

    @Operation(summary = "上传个人头像")
    @PostMapping(value = "/avatar", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    Result<AvatarView> uploadAvatar(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user,
                                   @RequestPart("file") MultipartFile file) {
        return Result.ok(seeker.uploadAvatar(user.id(), file));
    }

    @Operation(summary = "查看个人收藏")
    @GetMapping("/favorites")
    Result<List<JobView>> favorites(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user) {
        return Result.ok(seeker.favorites(user.id()));
    }

    @Operation(summary = "收藏开放职位")
    @PutMapping("/favorites/{id}")
    Result<Void> favorite(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user,
                          @PathVariable @Positive long id) {
        seeker.favorite(user.id(), id);
        return Result.ok(null);
    }

    @Operation(summary = "取消个人收藏")
    @DeleteMapping("/favorites/{id}")
    Result<Void> unfavorite(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user,
                            @PathVariable @Positive long id) {
        seeker.unfavorite(user.id(), id);
        return Result.ok(null);
    }

    @Operation(summary = "查看个人投递")
    @GetMapping("/applications")
    Result<List<ApplicationView>> applications(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user) {
        return Result.ok(seeker.applications(user.id()));
    }

    @Operation(summary = "投递开放职位")
    @PostMapping("/applications/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    Result<ApplicationView> apply(@Parameter(hidden = true) @RequestAttribute(PRINCIPAL) Principal user,
                                  @PathVariable @Positive long id) {
        return Result.ok(seeker.apply(user.id(), id));
    }
}
