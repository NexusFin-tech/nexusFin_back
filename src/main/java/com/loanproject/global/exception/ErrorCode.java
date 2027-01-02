package com.loanproject.global.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    INVALID_INPUT(HttpStatus.BAD_REQUEST, "요청 값이 올바르지 않습니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증이 필요합니다."),
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다."),
    PASSWORD_MISMATCH(HttpStatus.BAD_REQUEST, "현재 비밀번호가 올바르지 않습니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다."),
    DUPLICATE_LOGIN_ID(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다."),
    LOAN_NOT_FOUND(HttpStatus.NOT_FOUND, "채권을 찾을 수 없습니다."),
    CUSTOMER_NOT_FOUND(HttpStatus.NOT_FOUND, "고객을 찾을 수 없습니다."),
    MENU_NOT_FOUND(HttpStatus.NOT_FOUND, "메뉴를 찾을 수 없습니다."),
    DUPLICATE_MENU_PATH(HttpStatus.CONFLICT, "이미 다른 메뉴가 쓰는 주소입니다."),
    MENU_HAS_CHILDREN(HttpStatus.CONFLICT, "하위 메뉴가 있어 삭제할 수 없습니다."),
    MENU_CHANGED(HttpStatus.CONFLICT, "다른 사용자가 메뉴를 변경했습니다. 다시 시도해 주세요."),
    MENU_ADMIN_REQUIRED(HttpStatus.CONFLICT, "메뉴관리는 숨기거나 삭제하거나 주소를 바꿀 수 없습니다."),
    MENU_PERMISSION_SELF_LOCK(HttpStatus.CONFLICT, "본인이 권한관리를 쓸 수 없게 됩니다. 본인이나 소속 조직을 포함해 주세요."),
    ORG_NOT_FOUND(HttpStatus.NOT_FOUND, "조직을 찾을 수 없습니다."),
    ORG_CYCLE(HttpStatus.CONFLICT, "자기 자신이나 하위 조직 밑으로 옮길 수 없습니다."),
    ORG_NOT_EMPTY(HttpStatus.CONFLICT, "하위 조직이나 소속 직원이 있어 삭제할 수 없습니다."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
