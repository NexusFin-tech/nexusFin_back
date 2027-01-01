package com.loanproject.member.domain;

import java.security.SecureRandom;

/** 비밀번호 규칙과 임시 비밀번호 생성. */
public final class PasswordPolicy {

    // BCrypt 는 72바이트까지만 처리하므로 ASCII 64자로 제한한다.
    public static final String REGEX = "^(?=.*[A-Za-z])(?=.*[0-9])[\\x21-\\x7E]{8,64}$";
    public static final String MESSAGE = "비밀번호는 영문과 숫자를 포함한 8~64자여야 하며 공백과 한글은 사용할 수 없습니다.";

    /** 옮겨 적을 때 헷갈리는 글자(0/O, 1/l/I)는 뺀다. */
    private static final String TEMPORARY_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private static final int TEMPORARY_LENGTH = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordPolicy() {
    }

    public static String generateTemporary() {
        String password;
        do {
            StringBuilder builder = new StringBuilder(TEMPORARY_LENGTH);
            for (int i = 0; i < TEMPORARY_LENGTH; i++) {
                builder.append(TEMPORARY_CHARS.charAt(RANDOM.nextInt(TEMPORARY_CHARS.length())));
            }
            password = builder.toString();
        } while (!password.matches(REGEX)); // 숫자가 하나도 없이 뽑힌 경우 다시 만든다
        return password;
    }
}
