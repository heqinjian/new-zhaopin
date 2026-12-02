package cn.campusjob.model;


import lombok.Data;
import cn.campusjob.common.JobTypes.Type;
import cn.campusjob.common.JobTypes.Status;
import java.time.LocalDateTime;

@Data
public class Job {
    private Long id;
    private Long employerId;
    private String title;
    private String company;
    private String city;
    private Type type;
    private Integer salaryMin;
    private Integer salaryMax;
    private String description;
    private Status status;
    private LocalDateTime createdAt;
}
