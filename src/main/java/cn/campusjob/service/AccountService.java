package cn.campusjob.service;

import cn.campusjob.common.Dto.*;

public interface AccountService {
    Account register(Registration input);
    Session login(Login input);
}
