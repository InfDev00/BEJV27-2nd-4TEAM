package com.example.backend.model.enums;

public enum TermsType {
    SERVICE("1.0"), // 이용 약관 동의
    PRIVACY("1.0"); // 개인정보 수집 동의

    private final String version;

    TermsType(String version) {
        this.version = version;
    }

    public String getVersion() {
        return version;
    }
}
