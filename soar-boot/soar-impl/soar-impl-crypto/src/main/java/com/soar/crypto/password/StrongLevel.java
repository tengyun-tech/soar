package com.soar.crypto.password;

public enum StrongLevel {
    ZERO("密码长度小于8位", 0),
    ONE("密码长度大于等于8位的纯字母或数字或特殊字符", 1),
    TWO("密码长度大于等于8位，并且包含数字和字母", 2),
    THREE("密码长度大于等于8位，并且包含数字、字母和特殊字符", 3),
    FOUR("密码长度大于等于8位，并且包含数字、字母、特殊字符和大写字母", 4),
    FIVE("密码长度大于等于8位，并且包含数字、字母、特殊字符、大写字母和小写字母", 5);

    private String name;
    private int level;

    StrongLevel(String name, int level) {
        this.name = name;
        this.level = level;
    }

    public static StrongLevel from(int level) {
        if (level == 0) return StrongLevel.ZERO;
        if (level == 1) return StrongLevel.ONE;
        if (level == 2) return StrongLevel.TWO;
        if (level == 3) return StrongLevel.THREE;
        if (level == 4) return StrongLevel.FOUR;
        if (level == 5) return StrongLevel.FIVE;
        return null;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }
}
