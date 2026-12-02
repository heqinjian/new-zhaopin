package cn.campusjob.model;


import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Application {
    private Long id;
    private Long userId;
    private Long jobId;
    private LocalDateTime appliedAt;
}
