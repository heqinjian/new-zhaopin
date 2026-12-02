package cn.campusjob.model;


import lombok.Data;
import cn.campusjob.common.JobTypes.Role;


@Data
public class CampusUser {
    private Long id;
    private String username;
    private String passwordHash;
    private Role role;
}
