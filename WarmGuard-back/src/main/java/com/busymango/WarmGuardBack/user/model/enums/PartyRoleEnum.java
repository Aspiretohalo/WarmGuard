package com.busymango.WarmGuardBack.user.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PartyRoleEnum {

    SUPER_ADMIN("admin", "超级管理员"),
    ORGANIZER   ("organizer",   "党务工作者"),
    PARTICIPANT ("participant", "党员");

    private final String code;
    private final String desc;
}