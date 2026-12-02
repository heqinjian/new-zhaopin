package cn.campusjob.model;


import lombok.Data;



@Data
public class Favorite {
    private Long id;
    private Long userId;
    private Long jobId;
}
